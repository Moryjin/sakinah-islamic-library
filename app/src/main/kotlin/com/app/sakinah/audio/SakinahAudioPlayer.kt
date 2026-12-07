package com.app.sakinah.audio

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.app.sakinah.core.security.SakinahSecurityPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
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
    val error: String? = null,
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Native Media3 ExoPlayer engine for licensed Quran recitations (streaming trusted HTTPS OGG/MP3 or playing offline files).
 */
class SakinahAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val player: ExoPlayer = ExoPlayer.Builder(appContext)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build(),
            true,
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    init {
        player.addListener(
            object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _state.update { it.copy(isPlaying = isPlaying) }
                    if (isPlaying) startProgressPolling() else progressJob?.cancel()
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    _state.update {
                        it.copy(
                            isBuffering = playbackState == Player.STATE_BUFFERING,
                            durationMs = player.duration.coerceAtLeast(0L),
                        )
                    }
                    if (playbackState == Player.STATE_ENDED) {
                        _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                    }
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
            },
        )
    }

    fun play(
        title: String,
        reciter: String,
        remoteUrl: String,
        localFile: File? = null,
    ) {
        val mediaUri: Uri
        val isLocal: Boolean
        if (localFile != null && localFile.exists() && localFile.length() > 1024L) {
            mediaUri = Uri.fromFile(localFile)
            isLocal = true
        } else {
            val safe = SakinahSecurityPolicy.trustedUrlOrNull(remoteUrl)
            if (safe == null) {
                _state.update { it.copy(error = "رابط التلاوة خارج قائمة مصادر سَكينة الموثوقة.") }
                return
            }
            mediaUri = Uri.parse(safe)
            isLocal = false
        }

        _state.value = AudioPlaybackState(
            activeUrl = remoteUrl,
            title = title,
            reciter = reciter,
            isPlaying = false,
            isBuffering = true,
            isLocalOffline = isLocal,
        )
        player.stop()
        player.setMediaItem(MediaItem.fromUri(mediaUri))
        player.prepare()
        player.playWhenReady = true
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else if (player.mediaItemCount > 0) {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            player.play()
        }
    }

    fun stop() {
        progressJob?.cancel()
        player.stop()
        player.clearMediaItems()
        _state.value = AudioPlaybackState()
    }

    fun release() {
        progressJob?.cancel()
        player.release()
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && player.isPlaying) {
                _state.update {
                    it.copy(
                        positionMs = player.currentPosition.coerceAtLeast(0L),
                        durationMs = player.duration.coerceAtLeast(0L),
                    )
                }
                delay(400L)
            }
        }
    }
}
