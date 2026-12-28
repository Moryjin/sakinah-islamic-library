package com.app.sakinah.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.app.sakinah.core.security.SakinahSecurityPolicy
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class AudioPlaybackState(
    val activeUrl: String? = null,
    val title: String = "",
    val reciter: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isLocalOffline: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatOne: Boolean = false,
    val sleepRemainingSec: Int? = null,
    val error: String? = null,
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

private data class PendingPlayRequest(
    val title: String,
    val reciter: String,
    val remoteUrl: String,
    val localFile: File?,
)

/**
 * Background-capable Media3 controller bound to [SakinahMediaService].
 * Provides uninterrupted background playback, lock-screen controls, seek ±10s,
 * repeat mode (for memorization), speed control, and a gentle sleep timer.
 */
class SakinahAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null
    private var sleepJob: Job? = null
    private var pendingRequest: PendingPlayRequest? = null
    @Volatile private var isReleased = false

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private val controllerFuture: ListenableFuture<MediaController>

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startProgressPolling() else progressJob?.cancel()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val c = controller ?: return
            _state.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMs = c.duration.coerceAtLeast(0L),
                )
            }
            if (playbackState == Player.STATE_ENDED) {
                _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
            }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _state.update { it.copy(repeatOne = repeatMode == Player.REPEAT_MODE_ONE) }
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _state.update { it.copy(playbackSpeed = playbackParameters.speed) }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    error = "تعذر تشغيل التلاوة الصوتية حالياً (${error.errorCodeName})",
                )
            }
        }
    }

    init {
        val token = SessionToken(appContext, ComponentName(appContext, SakinahMediaService::class.java))
        controllerFuture = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture.addListener(
            {
                runCatching { controllerFuture.get() }
                    .onSuccess { mc ->
                        if (isReleased) {
                            MediaController.releaseFuture(controllerFuture)
                            return@onSuccess
                        }
                        controller = mc
                        mc.addListener(playerListener)
                        syncFromController(mc)
                        val queued = pendingRequest
                        if (queued != null) {
                            pendingRequest = null
                            executePlay(mc, queued)
                        }
                    }
                    .onFailure { err ->
                        _state.update {
                            it.copy(
                                isBuffering = false,
                                error = "تعذر الاتصال بخدمة التشغيل بالخلفية: ${err.message.orEmpty()}",
                            )
                        }
                    }
            },
            ContextCompat.getMainExecutor(appContext),
        )
    }

    private fun syncFromController(mc: MediaController) {
        val currentItem = mc.currentMediaItem
        if (currentItem != null && mc.mediaItemCount > 0) {
            val meta = currentItem.mediaMetadata
            _state.update {
                it.copy(
                    activeUrl = currentItem.mediaId.ifBlank { it.activeUrl ?: "active" },
                    title = meta.title?.toString().orEmpty().ifBlank { it.title },
                    reciter = meta.artist?.toString().orEmpty().ifBlank { it.reciter },
                    isPlaying = mc.isPlaying,
                    isBuffering = mc.playbackState == Player.STATE_BUFFERING,
                    positionMs = mc.currentPosition.coerceAtLeast(0L),
                    durationMs = mc.duration.coerceAtLeast(0L),
                    playbackSpeed = mc.playbackParameters.speed,
                    repeatOne = mc.repeatMode == Player.REPEAT_MODE_ONE,
                )
            }
            if (mc.isPlaying) startProgressPolling()
        }
    }

    fun play(
        title: String,
        reciter: String,
        remoteUrl: String,
        localFile: File? = null,
    ) {
        val req = PendingPlayRequest(title, reciter, remoteUrl, localFile)
        val mc = controller
        if (mc == null) {
            pendingRequest = req
            _state.update {
                it.copy(
                    activeUrl = remoteUrl,
                    title = title,
                    reciter = reciter,
                    isBuffering = true,
                    error = null,
                )
            }
            return
        }
        executePlay(mc, req)
    }

    private fun executePlay(mc: MediaController, req: PendingPlayRequest) {
        val mediaUri: Uri
        val isLocal: Boolean
        if (req.localFile != null && req.localFile.exists() && req.localFile.length() > 1024L) {
            mediaUri = Uri.fromFile(req.localFile)
            isLocal = true
        } else {
            val safe = SakinahSecurityPolicy.trustedUrlOrNull(req.remoteUrl)
            if (safe == null) {
                _state.update { it.copy(isBuffering = false, error = "رابط التلاوة خارج قائمة مصادر سَكينة الموثوقة.") }
                return
            }
            mediaUri = Uri.parse(safe)
            isLocal = false
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(req.title)
            .setArtist(req.reciter)
            .setAlbumTitle("سَكينة · تلاوة موثّقة")
            .build()

        val mediaItem = MediaItem.Builder()
            .setMediaId(req.remoteUrl)
            .setUri(mediaUri)
            .setMediaMetadata(metadata)
            .build()

        _state.update {
            it.copy(
                activeUrl = req.remoteUrl,
                title = req.title,
                reciter = req.reciter,
                isPlaying = false,
                isBuffering = true,
                isLocalOffline = isLocal,
                positionMs = 0L,
                durationMs = 0L,
                error = null,
            )
        }
        mc.setMediaItem(mediaItem)
        mc.prepare()
        mc.play()
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.isPlaying) {
            mc.pause()
        } else if (mc.mediaItemCount > 0) {
            if (mc.playbackState == Player.STATE_ENDED) {
                mc.seekTo(0L)
            }
            mc.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val mc = controller ?: return
        val clamped = positionMs.coerceIn(0L, mc.duration.coerceAtLeast(0L))
        mc.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped) }
    }

    fun seekBy(deltaMs: Long) {
        val mc = controller ?: return
        seekTo(mc.currentPosition + deltaMs)
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        controller?.setPlaybackSpeed(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun toggleRepeatOne() {
        val mc = controller ?: return
        val nextMode = if (mc.repeatMode == Player.REPEAT_MODE_ONE) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
        mc.repeatMode = nextMode
        _state.update { it.copy(repeatOne = nextMode == Player.REPEAT_MODE_ONE) }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepRemainingSec = null) }
            return
        }
        var remaining = minutes * 60
        _state.update { it.copy(sleepRemainingSec = remaining) }
        sleepJob = scope.launch {
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                _state.update { it.copy(sleepRemainingSec = remaining) }
            }
            if (isActive) {
                controller?.pause()
                _state.update { it.copy(sleepRemainingSec = null) }
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        sleepJob?.cancel()
        pendingRequest = null
        controller?.stop()
        controller?.clearMediaItems()
        _state.value = AudioPlaybackState()
    }

    fun releaseControllerOnly() {
        isReleased = true
        progressJob?.cancel()
        sleepJob?.cancel()
        scope.cancel()
        pendingRequest = null
        controller?.removeListener(playerListener)
        controller = null
        MediaController.releaseFuture(controllerFuture)
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mc = controller
                if (mc == null || !mc.isPlaying) break
                _state.update {
                    it.copy(
                        positionMs = mc.currentPosition.coerceAtLeast(0L),
                        durationMs = mc.duration.coerceAtLeast(0L),
                    )
                }
                delay(400L)
            }
        }
    }
}
