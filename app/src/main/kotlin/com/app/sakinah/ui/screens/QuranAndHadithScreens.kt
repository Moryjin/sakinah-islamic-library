package com.app.sakinah.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.app.sakinah.SakinahDomainLogic
import com.app.sakinah.SakinahVerseCardGenerator
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.VerseCardStyle
import com.app.sakinah.core.data.SakinahKhatmahAndSolarEngine
import com.app.sakinah.core.model.DownloadPackId
import com.app.sakinah.core.model.DownloadStatus
import com.app.sakinah.core.model.HadithBookSummary
import com.app.sakinah.core.model.HadithSection
import com.app.sakinah.core.model.QuranReciter
import com.app.sakinah.core.model.QuranSurah
import com.app.sakinah.core.model.QuranSurahSummary
import com.app.sakinah.core.model.SourceMeta
import com.app.sakinah.core.ui.components.CitationProofCard
import com.app.sakinah.core.ui.components.SakinahCard
import com.app.sakinah.core.ui.components.SakinahEmptyState
import com.app.sakinah.core.ui.components.SakinahSearchField
import com.app.sakinah.core.ui.components.SakinahStatusChip
import com.app.sakinah.core.ui.components.SakinahTopBar
import com.app.sakinah.core.ui.components.openTrustedExternalUrl
import com.app.sakinah.core.ui.theme.LocalSakinahBottomInset
import com.app.sakinah.core.ui.theme.SakinahReadingSurface
import com.app.sakinah.core.ui.theme.SakinahTheme
import com.app.sakinah.core.ui.theme.defaultReadingSurfaceFor
import com.app.sakinah.core.ui.theme.readingPaletteFor
import com.app.sakinah.core.ui.theme.resolveSakinahTheme
import com.app.sakinah.core.ui.theme.sakinahQuranTextStyle
import com.app.sakinah.core.ui.theme.sakinahScriptureTextStyle
import com.app.sakinah.core.ui.theme.toSakinahDigits

private fun copyPlainText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

@Composable
fun QuranIndexScreen(
    vm: SakinahViewModel,
    onOpenSurah: (Int) -> Unit,
    onOpenDownloads: () -> Unit,
) {
    val c = SakinahTheme.colors
    var surahs by remember { mutableStateOf<List<QuranSurahSummary>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var revFilter by remember { mutableStateOf("ALL") }
    var reloadNonce by remember { mutableIntStateOf(0) }
    val savedDownloads by vm.savedDownloads.collectAsState()
    val settings by vm.settings.collectAsState()
    val reciter = QuranReciter.fromId(settings.preferredReciterId)
    val hasOfflineQuran = savedDownloads.any { it.key == DownloadPackId.QURAN_UTHMANI.key }

    LaunchedEffect(reloadNonce) {
        loading = true
        error = null
        vm.onlineRepo.getQuranSurahs()
            .onSuccess { surahs = it; loading = false }
            .onFailure { error = it.message ?: "تعذر تحميل فهرس السور"; loading = false }
    }

    val filtered = remember(surahs, query, revFilter) {
        val q = query.trim()
        surahs.filter { s ->
            val matchType = when (revFilter) {
                "MECCAN" -> !s.revelationType.equals("Medinan", true)
                "MEDINAN" -> s.revelationType.equals("Medinan", true)
                else -> true
            }
            val matchQuery = q.isEmpty() ||
                s.name.contains(q, ignoreCase = true) ||
                s.englishName.contains(q, ignoreCase = true) ||
                s.number.toString() == q
            matchType && matchQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "المصحف الشريف",
            subtitle = if (hasOfflineQuran) "١١٤ سورة · قراءة دون إنترنت + صوت بالخلفية" else "١١٤ سورة · الرسم العثماني + تلاوات الخلفية",
            actions = {
                IconButton(onClick = onOpenDownloads) {
                    Icon(
                        imageVector = if (hasOfflineQuran) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                        contentDescription = "حزمة القرآن دون إنترنت",
                        tint = c.primary,
                    )
                }
            },
        )
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            SakinahSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "ابحث باسم السورة أو رقمها (١ - ١١٤)...",
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("ALL" to "الكل (١١٤)", "MECCAN" to "مكية", "MEDINAN" to "مدنية").forEach { (key, label) ->
                val active = revFilter == key
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) c.primary else c.surface,
                    border = BorderStroke(1.dp, if (active) c.primary else c.borderInteractive),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { revFilter = key },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) c.onPrimary else c.foreground,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }

        when {
            loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = c.primary)
            }
            error != null -> Box(modifier = Modifier.padding(16.dp)) {
                SakinahEmptyState(
                    title = "تعذر تحميل فهرس المصحف",
                    subtitle = error ?: "تحقق من اتصال الإنترنت أو نزّل حزمة القرآن للعمل دون اتصال.",
                    actionLabel = "إعادة المحاولة",
                    onAction = { reloadNonce++ },
                )
            }
            else -> {
                val bottomInset = LocalSakinahBottomInset.current
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Smart Khatmah Planner Card
                if (query.isBlank() && revFilter == "ALL") {
                    item(key = "khatmah_planner") {
                        val khatmah = remember(settings.khatmahCurrentPage, settings.khatmahTargetDays) {
                            SakinahKhatmahAndSolarEngine.computeKhatmahProgress(
                                currentPage = settings.khatmahCurrentPage,
                                targetDays = settings.khatmahTargetDays,
                            )
                        }
                        SakinahCard(
                            containerColor = c.surfaceTint,
                            borderColor = c.gold.copy(alpha = 0.45f),
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("مخطط الختمة الذكي", style = MaterialTheme.typography.titleMedium, color = c.primary)
                                    Text(
                                        "الجزء ${khatmah.currentJuz} · صفحة ${khatmah.currentPage} من ٦٠٤",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.muted,
                                    )
                                }
                                SakinahStatusChip(
                                    label = "${khatmah.dailyPagesGoal} صفحة/يوم",
                                    containerColor = c.goldSoft,
                                    contentColor = c.gold,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { khatmah.percent },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = c.primary,
                                trackColor = c.border,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(15, 30, 60).forEach { days ->
                                        val active = khatmah.targetDays == days
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (active) c.primary else c.surface,
                                            border = BorderStroke(1.dp, if (active) c.primary else c.borderInteractive),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { vm.setKhatmahPlan(days, khatmah.currentPage) },
                                        ) {
                                            Text(
                                                text = "$days يوم",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) c.onPrimary else c.foreground,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { vm.setKhatmahPlan(khatmah.targetDays, (khatmah.currentPage - 1).coerceAtLeast(1)) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "صفحة سابقة", tint = c.primary, modifier = Modifier.size(18.dp))
                                    }
                                    Text("ص ${khatmah.currentPage}", style = MaterialTheme.typography.labelMedium, color = c.foreground)
                                    IconButton(
                                        onClick = { vm.setKhatmahPlan(khatmah.targetDays, (khatmah.currentPage + 1).coerceAtMost(604)) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "صفحة تالية", tint = c.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                items(filtered, key = { it.number }) { s ->
                    SakinahCard(
                        contentPadding = PaddingValues(14.dp),
                        onClick = { onOpenSurah(s.number) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = c.surfaceTint,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${s.number}", style = MaterialTheme.typography.titleSmall, color = c.primary)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, style = MaterialTheme.typography.titleMedium, color = c.foreground)
                                Text(
                                    text = "${if (s.revelationType.equals("Medinan", true)) "مدنية" else "مكية"} · ${s.numberOfAyahs} آية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.muted,
                                )
                            }
                            IconButton(
                                onClick = { vm.playSurahRecitation(s.number, s.name, reciter) },
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل السورة بالخلفية", tint = c.primary)
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranSurahScreen(
    surahNumber: Int,
    vm: SakinahViewModel,
    onBack: () -> Unit,
    onOpenSurah: (Int) -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    val uiExtras by vm.uiExtras.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val savedDownloads by vm.savedDownloads.collectAsState()
    val downloadTasks by vm.downloadTasks.collectAsState()
    val resolvedTheme = resolveSakinahTheme(settings.themeMode, uiExtras.amoledGlassEffects)
    val activeReadingSurface = uiExtras.readingSurfaceOverride ?: defaultReadingSurfaceFor(resolvedTheme.baseTheme)
    val readPalette = readingPaletteFor(activeReadingSurface)
    var surah by remember { mutableStateOf<QuranSurah?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    val revealedAyahs = remember(surahNumber) { mutableStateMapOf<Int, Boolean>() }
    var pendingArtCard by remember { mutableStateOf<Pair<String, String>?>(null) }
    val isBookmarked = bookmarks.any { it.id == "surah-$surahNumber" }
    val selectedReciter = QuranReciter.fromId(settings.preferredReciterId)
    val surahAudioUrl = selectedReciter.surahAudioUrl(surahNumber)
    val surahAudioKey = "audio:$surahAudioUrl"
    val isAudioOffline = savedDownloads.any { it.key == surahAudioKey }
    val audioTask = downloadTasks[surahAudioKey]

    LaunchedEffect(surahNumber, reloadNonce) {
        loading = true
        error = null
        vm.onlineRepo.getQuranSurah(surahNumber)
            .onSuccess {
                surah = it
                loading = false
                vm.saveLastReadSurah(it.number, it.name)
            }
            .onFailure {
                error = it.message ?: "تعذر تحميل السورة"
                loading = false
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = surah?.name ?: "سورة رقم $surahNumber",
            subtitle = surah?.let { "${it.numberOfAyahs} آية · ${if (settings.mushafFlowMode) "وضع المصحف المتصل" else "وضع البطاقات"}" },
            onBack = onBack,
            actions = {
                IconButton(onClick = {
                    val next = !settings.hifzBlurMode
                    vm.setHifzBlurMode(next)
                    if (next && settings.mushafFlowMode) {
                        vm.setMushafFlowMode(false)
                    }
                    revealedAyahs.clear()
                    Toast.makeText(
                        context,
                        if (next) "تم تفعيل وضع الحفظ (عرض آية بآية) — اضغط على الآية لكشفها" else "تم إيقاف وضع الحفظ",
                        Toast.LENGTH_SHORT,
                    ).show()
                }) {
                    Icon(
                        imageVector = if (settings.hifzBlurMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "وضع الحفظ والمراجعة",
                        tint = if (settings.hifzBlurMode) c.gold else c.primary,
                    )
                }
                IconButton(onClick = { vm.setFontSize(settings.fontSizeSp - 2f) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = c.primary)
                }
                IconButton(onClick = { vm.setFontSize(settings.fontSizeSp + 2f) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = c.primary)
                }
                IconButton(onClick = { vm.toggleSurahBookmark(surahNumber, surah?.name ?: "سورة $surahNumber") }) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "حفظ السورة",
                        tint = c.primary,
                    )
                }
            },
        )

        when {
            loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = c.primary)
            }
            error != null -> Box(modifier = Modifier.padding(16.dp)) {
                SakinahEmptyState(
                    title = "تعذر عرض السورة",
                    subtitle = error ?: "تحقق من اتصال الإنترنت.",
                    actionLabel = "إعادة المحاولة",
                    onAction = { reloadNonce++ },
                )
            }
            else -> {
                val loaded = surah ?: return
                val bottomInset = LocalSakinahBottomInset.current
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Direct Background Audio & Reading Mode Card
                    item {
                        SakinahCard(
                            containerColor = c.surfaceTint.copy(alpha = 0.55f),
                            borderColor = c.primary.copy(alpha = 0.35f),
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                                    Text("استماع بالخلفية", style = MaterialTheme.typography.titleSmall, color = c.primary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (settings.mushafFlowMode) c.primary else c.surface,
                                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { vm.setMushafFlowMode(true) },
                                    ) {
                                        Text(
                                            text = "مصحف متصل",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (settings.mushafFlowMode) c.onPrimary else c.foreground,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (!settings.mushafFlowMode) c.primary else c.surface,
                                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { vm.setMushafFlowMode(false) },
                                    ) {
                                        Text(
                                            text = "آية بآية",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (!settings.mushafFlowMode) c.onPrimary else c.foreground,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(QuranReciter.entries, key = { it.editionId }) { r ->
                                    val active = r == selectedReciter
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) c.goldSoft else c.surface,
                                        border = BorderStroke(1.dp, if (active) c.gold else c.borderInteractive),
                                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { vm.setPreferredReciter(r) },
                                    ) {
                                        Text(
                                            text = r.arabicName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) c.gold else c.foreground,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.playSurahRecitation(loaded.number, loaded.name, selectedReciter) },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isAudioOffline) "تشغيل بالخلفية (محلي)" else "تشغيل السورة بالخلفية")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (isAudioOffline) vm.deleteDownload(surahAudioKey)
                                        else vm.downloadSurahRecitation(loaded.number, loaded.name, selectedReciter)
                                    },
                                    border = BorderStroke(1.dp, c.borderInteractive),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isAudioOffline) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = c.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = when {
                                            audioTask?.status == DownloadStatus.DOWNLOADING -> "${(audioTask.progress * 100).toInt()}%"
                                            isAudioOffline -> "محفوظ"
                                            else -> "MP3"
                                        },
                                        color = c.foreground,
                                    )
                                }
                            }
                        }
                    }

                    // Reading Surface Quick Switcher (ورق / سيبيا / ليل / أسود)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SakinahReadingSurface.entries.forEach { surface ->
                                val selected = activeReadingSurface == surface
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) c.primary else c.surface,
                                    border = BorderStroke(1.dp, if (selected) c.primary else c.borderInteractive),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { vm.setReadingSurface(surface) },
                                ) {
                                    Text(
                                        text = surface.arabicLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) c.onPrimary else c.foreground,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Basmala Header
                    if (loaded.number != 1 && loaded.number != 9) {
                        item {
                            SakinahCard(
                                containerColor = readPalette.goldSoft,
                                borderColor = readPalette.gold.copy(alpha = 0.4f),
                                contentPadding = PaddingValues(14.dp),
                            ) {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        style = sakinahQuranTextStyle(
                                            fontSizeSp = (settings.fontSizeSp + 2f).coerceIn(18f, 32f),
                                            lineHeightMultiplier = 2.0f,
                                        ),
                                        color = readPalette.ink,
                                    )
                                }
                            }
                        }
                    }

                    // Continuous Mushaf Page Mode vs Ayah-by-Ayah Cards Mode
                    if (settings.mushafFlowMode) {
                        item {
                            val combinedText = remember(loaded.ayahs, uiExtras.useArabicIndicNumerals) {
                                loaded.ayahs.joinToString("  ") {
                                    "${it.text} ﴿${it.numberInSurah}﴾"
                                }
                            }
                            SakinahCard(
                                containerColor = readPalette.pageSurface,
                                borderColor = readPalette.border,
                                contentPadding = PaddingValues(20.dp),
                            ) {
                                Text(
                                    text = combinedText.toSakinahDigits(),
                                    style = sakinahQuranTextStyle(
                                        fontSizeSp = settings.fontSizeSp + 3f,
                                        lineHeightMultiplier = (settings.lineHeightMultiplier + 0.30f).coerceIn(1.95f, 2.35f),
                                    ),
                                    color = readPalette.ink,
                                    textAlign = TextAlign.Justify,
                                )
                            }
                        }
                    } else {
                        items(loaded.ayahs, key = { it.numberInSurah }) { ayah ->
                            val isHiddenForHifz = settings.hifzBlurMode && revealedAyahs[ayah.numberInSurah] != true
                            SakinahCard(
                                containerColor = readPalette.pageSurface,
                                borderColor = readPalette.border,
                                contentPadding = PaddingValues(16.dp),
                                onClick = if (settings.hifzBlurMode) {
                                    { revealedAyahs[ayah.numberInSurah] = !(revealedAyahs[ayah.numberInSurah] ?: false) }
                                } else null,
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "${ayah.text} ﴿${ayah.numberInSurah.toSakinahDigits()}﴾",
                                        style = sakinahQuranTextStyle(
                                            fontSizeSp = settings.fontSizeSp + 2f,
                                            lineHeightMultiplier = (settings.lineHeightMultiplier + 0.25f).coerceIn(1.95f, 2.35f),
                                        ),
                                        color = readPalette.ink,
                                        modifier = Modifier.alpha(if (isHiddenForHifz) 0.08f else 1f),
                                    )
                                    if (isHiddenForHifz) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = readPalette.goldSoft,
                                            border = BorderStroke(1.dp, readPalette.gold.copy(alpha = 0.45f)),
                                            modifier = Modifier.align(Alignment.Center),
                                        ) {
                                            Text(
                                                text = "اضغط لكشف الآية ﴿${ayah.numberInSurah.toSakinahDigits()}﴾",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = readPalette.gold,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "الجزء ${ayah.juz.toSakinahDigits()} · الصفحة ${ayah.page.toSakinahDigits()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readPalette.muted,
                                    )
                                    Row {
                                        IconButton(
                                            onClick = {
                                                pendingArtCard = ayah.text to "${loaded.name} — الآية ${ayah.numberInSurah}"
                                            },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "بطاقة آية فنية", tint = readPalette.gold, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                val formatted = SakinahDomainLogic.formatAyahShare(loaded.name, loaded.number, ayah.numberInSurah, ayah.text)
                                                copyPlainText(context, "آية قرآنية", formatted)
                                                Toast.makeText(context, "تم نسخ الآية مع المرجع", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الآية", tint = readPalette.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                val formatted = SakinahDomainLogic.formatAyahShare(loaded.name, loaded.number, ayah.numberInSurah, ayah.text)
                                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, formatted)
                                                }
                                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة الآية"))
                                            },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = "مشاركة الآية", tint = readPalette.primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Next / Previous Surah Navigation
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (loaded.number > 1) {
                                OutlinedButton(
                                    onClick = { onOpenSurah(loaded.number - 1) },
                                    border = BorderStroke(1.dp, c.borderInteractive),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("السورة السابقة (${loaded.number - 1})", color = c.foreground)
                                }
                            }
                            if (loaded.number < 114) {
                                Button(
                                    onClick = { onOpenSurah(loaded.number + 1) },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("السورة التالية (${loaded.number + 1})")
                                }
                            }
                        }
                    }

                    item {
                        CitationProofCard(
                            source = SourceMeta(
                                label = "القرآن الكريم — الرسم العثماني (مصحف المدينة)",
                                reference = "${loaded.name} (${loaded.numberOfAyahs} آية)",
                                url = "https://quran.ksu.edu.sa/index.php?l=ar#aya=${loaded.number}_1",
                                site = "جامعة الملك سعود / AlQuran Cloud",
                                note = "النص القرآني محفوظ كما ورد من المصدر دون أي تعديل، والتلاوات الصوتية عبر AlQuran Cloud CDN المعتمد.",
                            ),
                        )
                    }

                    item {
                        OutlinedButton(
                            onClick = { openTrustedExternalUrl(context, "https://quran.ksu.edu.sa/index.php?l=ar#aya=${loaded.number}_1") },
                            border = BorderStroke(1.dp, c.primary),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح التفسير المعتمد (ابن كثير والطبري والسعدي)", color = c.primary)
                        }
                    }
                }
            }
        }
    }

    pendingArtCard?.let { (verseText, refLabel) ->
        VerseArtCardPickerSheet(
            verseText = verseText,
            referenceLabel = refLabel,
            onDismiss = { pendingArtCard = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerseArtCardPickerSheet(
    verseText: String,
    referenceLabel: String,
    onDismiss: () -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("مشاركة كبطاقة فنية (PNG)", style = MaterialTheme.typography.titleLarge, color = c.foreground)
            Text(referenceLabel, style = MaterialTheme.typography.labelMedium, color = c.gold)
            VerseCardStyle.entries.forEach { style ->
                SakinahCard(
                    containerColor = Color(style.bgTop),
                    borderColor = Color(style.accentColor).copy(alpha = 0.65f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = {
                        scope.launch {
                            SakinahVerseCardGenerator.shareVerseCardAsync(context, verseText, referenceLabel, style)
                                .onFailure { Toast.makeText(context, "تعذر إنشاء البطاقة: ${it.message}", Toast.LENGTH_SHORT).show() }
                            onDismiss()
                        }
                    },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(style.labelAr, style = MaterialTheme.typography.titleMedium, color = Color(style.textColor))
                            Text(
                                text = verseText.take(64) + if (verseText.length > 64) "…" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(style.mutedColor),
                            )
                        }
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = Color(style.accentColor))
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun HadithHubScreen(
    collection: String,
    vm: SakinahViewModel,
    onBack: () -> Unit,
    onOpenBook: (String, Int) -> Unit,
) {
    val c = SakinahTheme.colors
    val isBukhari = collection == "bukhari"
    val title = if (isBukhari) "صحيح البخاري كاملاً" else "صحيح مسلم كاملاً"
    var books by remember { mutableStateOf<List<HadithBookSummary>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var reloadNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(collection, reloadNonce) {
        loading = true
        error = null
        vm.onlineRepo.getHadithBooks(isBukhari)
            .onSuccess { books = it; loading = false }
            .onFailure { error = it.message ?: "تعذر تحميل فهرس الكتب"; loading = false }
    }

    val filtered = remember(books, query) {
        val q = query.trim()
        if (q.isEmpty()) books else books.filter { it.title.contains(q, ignoreCase = true) || it.id.toString() == q }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = title,
            subtitle = if (isBukhari) "٩٧ كتاباً · الإمام محمد بن إسماعيل البخاري" else "٥٧ قسماً · الإمام مسلم بن الحجاج",
            onBack = onBack,
            actions = {
                IconButton(onClick = { reloadNonce++ }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تحديث", tint = c.primary)
                }
            },
        )
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            SakinahSearchField(value = query, onValueChange = { query = it }, placeholder = "ابحث في أسماء الكتب...")
        }

        when {
            loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = c.primary)
            }
            error != null -> Box(modifier = Modifier.padding(16.dp)) {
                SakinahEmptyState(
                    title = "تعذر تحميل فهرس $title",
                    subtitle = error ?: "تحقق من الإنترنت أو نزّل الحزمة من صفحة التنزيلات.",
                    actionLabel = "إعادة المحاولة",
                    onAction = { reloadNonce++ },
                )
            }
            else -> {
                val bottomInset = LocalSakinahBottomInset.current
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { book ->
                        SakinahCard(
                            contentPadding = PaddingValues(14.dp),
                            onClick = { onOpenBook(collection, book.id) },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(shape = CircleShape, color = c.surfaceTint, modifier = Modifier.size(38.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${book.id}", style = MaterialTheme.typography.titleSmall, color = c.primary)
                                    }
                                }
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.foreground,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HadithSectionScreen(
    collection: String,
    bookId: Int,
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val isBukhari = collection == "bukhari"
    val settings by vm.settings.collectAsState()
    val uiExtras by vm.uiExtras.collectAsState()
    val hadithScope = rememberCoroutineScope()
    val resolvedTheme = resolveSakinahTheme(settings.themeMode, uiExtras.amoledGlassEffects)
    val activeReadingSurface = uiExtras.readingSurfaceOverride ?: defaultReadingSurfaceFor(resolvedTheme.baseTheme)
    val readPalette = readingPaletteFor(activeReadingSurface)
    var section by remember { mutableStateOf<HadithSection?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(collection, bookId, reloadNonce) {
        loading = true
        error = null
        vm.onlineRepo.getHadithSection(isBukhari, bookId)
            .onSuccess { section = it; loading = false }
            .onFailure { error = it.message ?: "تعذر تحميل الأحاديث"; loading = false }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = section?.title ?: "الكتاب $bookId",
            subtitle = if (isBukhari) "صحيح البخاري" else "صحيح مسلم",
            onBack = onBack,
        )
        when {
            loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = c.primary)
            }
            error != null -> Box(modifier = Modifier.padding(16.dp)) {
                SakinahEmptyState(
                    title = "تعذر تحميل أحاديث هذا الكتاب",
                    subtitle = error ?: "تحقق من اتصال الإنترنت.",
                    actionLabel = "إعادة المحاولة",
                    onAction = { reloadNonce++ },
                )
            }
            else -> {
                val loaded = section ?: return
                val bottomInset = LocalSakinahBottomInset.current
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(loaded.hadiths, key = { "${it.number}_${it.chapterNumber}" }) { h ->
                        val hadithContext = LocalContext.current
                        SakinahCard(
                            containerColor = readPalette.pageSurface,
                            borderColor = readPalette.border,
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SakinahStatusChip(label = "حديث رقم ${h.number.toSakinahDigits()}")
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    SakinahStatusChip(
                                        label = if (isBukhari) "صحيح البخاري" else "صحيح مسلم",
                                        containerColor = readPalette.goldSoft,
                                        contentColor = readPalette.gold,
                                    )
                                    IconButton(
                                        onClick = {
                                            val ref = "${if (isBukhari) "صحيح البخاري" else "صحيح مسلم"} — حديث ${h.number}"
                                            hadithScope.launch {
                                                SakinahVerseCardGenerator.shareVerseCardAsync(hadithContext, h.text, ref, VerseCardStyle.EMERALD_NIGHT)
                                                    .onFailure { Toast.makeText(hadithContext, "تعذر إنشاء البطاقة", Toast.LENGTH_SHORT).show() }
                                            }
                                        },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "مشاركة كبطاقة فنية", tint = readPalette.gold, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = h.text,
                                style = sakinahScriptureTextStyle(
                                    fontSizeSp = settings.fontSizeSp,
                                    lineHeightMultiplier = (settings.lineHeightMultiplier + 0.10f).coerceIn(1.65f, 2.25f),
                                ),
                                color = readPalette.ink,
                            )
                        }
                    }

                    item {
                        val sunnahUrl = if (isBukhari) "https://sunnah.com/bukhari/$bookId" else "https://sunnah.com/muslim/$bookId"
                        CitationProofCard(
                            source = SourceMeta(
                                label = if (isBukhari) "صحيح البخاري — ${loaded.title}" else "صحيح مسلم — ${loaded.title}",
                                reference = "الأحاديث من ${loaded.firstHadith} إلى ${loaded.lastHadith}",
                                url = sunnahUrl,
                                site = "Sunnah.com / Fawaz Hadith API",
                                note = "منقول بنصّه من طبعة الحديث المعتمدة مع رابط مباشر للتحقق على Sunnah.com.",
                            ),
                        )
                    }
                }
            }
        }
    }
}
