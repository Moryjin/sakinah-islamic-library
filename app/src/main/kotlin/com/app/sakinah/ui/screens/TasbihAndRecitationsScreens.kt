package com.app.sakinah.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.model.DownloadStatus
import com.app.sakinah.core.model.QuranReciter
import com.app.sakinah.core.model.VERIFIED_TASBIH_PRESETS
import com.app.sakinah.core.ui.components.PhysicalBeadedTasbihCanvas
import com.app.sakinah.core.ui.components.SakinahCard
import com.app.sakinah.core.ui.components.SakinahRollingNumber
import com.app.sakinah.core.ui.components.SakinahStatusChip
import com.app.sakinah.core.ui.components.SakinahTopBar
import com.app.sakinah.core.ui.components.openTrustedExternalUrl
import com.app.sakinah.core.ui.theme.LocalSakinahBottomInset
import com.app.sakinah.core.ui.theme.SakinahTheme

@Composable
fun TasbihScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings by vm.settings.collectAsState()
    val todayKey = remember { vm.todayKey() }
    val todayTotal = if (settings.tasbihDateKey == todayKey) settings.tasbihTotalToday else 0

    var selectedPreset by remember { mutableStateOf(VERIFIED_TASBIH_PRESETS.first()) }
    var currentCount by remember { mutableIntStateOf(0) }
    var roundsCompleted by remember { mutableIntStateOf(0) }

    val progressTarget = (currentCount.toFloat() / selectedPreset.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(targetValue = progressTarget * 360f, label = "tasbihSweep")

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "المسبحة الهادئة",
            subtitle = "مجموع ذكرك اليوم: $todayTotal تسبيحة",
            onBack = onBack,
            actions = {
                IconButton(onClick = { currentCount = 0; roundsCompleted = 0 }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", tint = c.primary)
                }
            },
        )

        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Verified Presets Selector
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(VERIFIED_TASBIH_PRESETS, key = { it.id }) { preset ->
                        val active = preset.id == selectedPreset.id
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) c.primary else c.surface,
                            border = BorderStroke(1.dp, if (active) c.primary else c.borderInteractive),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    selectedPreset = preset
                                    currentCount = 0
                                },
                        ) {
                            Text(
                                text = "${preset.phrase.take(24)}${if (preset.phrase.length > 24) "…" else ""} (${preset.target})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) c.onPrimary else c.foreground,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            // Phrase & Verified Source Card
            item {
                SakinahCard(
                    containerColor = c.surfaceTint.copy(alpha = 0.55f),
                    borderColor = c.primary.copy(alpha = 0.35f),
                ) {
                    Text(
                        text = selectedPreset.phrase,
                        style = MaterialTheme.typography.headlineSmall,
                        color = c.foreground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = selectedPreset.virtue,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openTrustedExternalUrl(context, selectedPreset.sourceUrl) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = c.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(selectedPreset.sourceLabel, style = MaterialTheme.typography.labelSmall, color = c.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = c.primary, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Physical 3D-feel Gliding Prayer Beads Strip
            item {
                SakinahCard(
                    containerColor = c.surface,
                    borderColor = c.gold.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    PhysicalBeadedTasbihCanvas(
                        count = currentCount + (roundsCompleted * selectedPreset.target),
                        target = selectedPreset.target,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Interactive Circular Haptic Counter Ring
            item {
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .clip(CircleShape)
                        .clickable {
                            val next = currentCount + 1
                            if (next >= selectedPreset.target) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                currentCount = 0
                                roundsCompleted += 1
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentCount = next
                            }
                            vm.incrementTasbihToday(1)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        drawArc(
                            color = c.border,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = c.primary,
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = c.surface,
                        border = BorderStroke(1.dp, c.gold.copy(alpha = 0.45f)),
                        modifier = Modifier.size(172.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            SakinahRollingNumber(
                                value = "$currentCount",
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 46.sp),
                                color = c.primary,
                            )
                            Text(
                                text = "من ${selectedPreset.target}",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.muted,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "اضغط للتسبيح",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.gold,
                            )
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SakinahCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Text("الجولات المكتملة", style = MaterialTheme.typography.labelSmall, color = c.muted)
                        Text("$roundsCompleted", style = MaterialTheme.typography.titleLarge, color = c.primary)
                    }
                    SakinahCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Text("إجمالي اليوم", style = MaterialTheme.typography.labelSmall, color = c.muted)
                        Text("$todayTotal", style = MaterialTheme.typography.titleLarge, color = c.gold)
                    }
                }
            }
        }
    }
}

private data class QuickSurahAudio(val number: Int, val name: String, val ayahs: Int)

private val FEATURED_AUDIO_SURAHS = listOf(
    QuickSurahAudio(1, "سُورَةُ ٱلْفَاتِحَةِ", 7),
    QuickSurahAudio(2, "سُورَةُ ٱلْبَقَرَةِ", 286),
    QuickSurahAudio(18, "سُورَةُ ٱلْكَهْفِ", 110),
    QuickSurahAudio(19, "سُورَةُ مَرْيَمَ", 98),
    QuickSurahAudio(36, "سُورَةُ يسٓ", 83),
    QuickSurahAudio(55, "سُورَةُ ٱلرَّحْمَٰنِ", 78),
    QuickSurahAudio(56, "سُورَةُ ٱلْوَاقِعَةِ", 96),
    QuickSurahAudio(67, "سُورَةُ ٱلْمُلْكِ", 30),
    QuickSurahAudio(87, "سُورَةُ ٱلْأَعْلَىٰ", 19),
    QuickSurahAudio(112, "سُورَةُ ٱلْإِخْلَاصِ", 4),
)

@Composable
fun RecitationsHubScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
    onOpenQuranIndex: () -> Unit,
) {
    val c = SakinahTheme.colors
    val settings by vm.settings.collectAsState()
    val savedDownloads by vm.savedDownloads.collectAsState()
    val downloadTasks by vm.downloadTasks.collectAsState()
    val selectedReciter = QuranReciter.fromId(settings.preferredReciterId)
    val wikimediaRecitations = remember(vm.bundle.items) {
        vm.bundle.items.flatMap { it.recitations.orEmpty() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "تلاوات الخلفية",
            subtitle = "استمع مع إغلاق الشاشة والتحكم من شاشة القفل",
            onBack = onBack,
        )

        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Reciter Picker Card
            item {
                SakinahCard(
                    containerColor = c.surfaceTint.copy(alpha = 0.55f),
                    borderColor = c.primary.copy(alpha = 0.35f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = c.primary)
                        Text("اختر القارئ المفضّل (١١٤ سورة كاملة)", style = MaterialTheme.typography.titleSmall, color = c.primary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "تُبث تلاوات الـ ١١٤ سورة مباشرة من خادم Islamic Network للاستماع الشخصي (ليست برخصة CC0).",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(QuranReciter.entries, key = { it.editionId }) { reciter ->
                            val active = reciter == selectedReciter
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) c.primary else c.surface,
                                border = BorderStroke(1.dp, if (active) c.primary else c.borderInteractive),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { vm.setPreferredReciter(reciter) },
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = reciter.arabicName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (active) c.onPrimary else c.foreground,
                                    )
                                    Text(
                                        text = reciter.styleLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) c.onPrimary.copy(alpha = 0.85f) else c.muted,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("سور مختارة للتشغيل الفوري", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                    OutlinedButton(
                        onClick = onOpenQuranIndex,
                        border = BorderStroke(1.dp, c.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text("كل الـ ١١٤ سورة", style = MaterialTheme.typography.labelMedium, color = c.primary)
                    }
                }
            }

            items(FEATURED_AUDIO_SURAHS, key = { it.number }) { s ->
                val audioUrl = selectedReciter.surahAudioUrl(s.number)
                val audioKey = "audio:$audioUrl"
                val isOffline = savedDownloads.any { it.key == audioKey }
                val task = downloadTasks[audioKey]

                SakinahCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium, color = c.foreground)
                            Text(
                                text = "${selectedReciter.arabicName} · ${s.ayahs} آية${if (isOffline) " · محفوظة" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.muted,
                            )
                        }
                        IconButton(
                            onClick = {
                                if (isOffline) vm.deleteDownload(audioKey)
                                else vm.downloadSurahRecitation(s.number, s.name, selectedReciter)
                            },
                        ) {
                            Icon(
                                imageVector = if (isOffline) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                                contentDescription = "تنزيل السورة",
                                tint = if (task?.status == DownloadStatus.DOWNLOADING) c.gold else c.primary,
                            )
                        }
                        Button(
                            onClick = { vm.playSurahRecitation(s.number, s.name, selectedReciter) },
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تشغيل")
                        }
                    }
                }
            }

            if (wikimediaRecitations.isNotEmpty()) {
                item {
                    Text("مختارات ويكيميديا كومنز (رخص CC0 / CC BY / CC BY-SA)", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                }
                items(wikimediaRecitations, key = { it.audioUrl }) { rec ->
                    SakinahCard(borderColor = c.gold.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.title, style = MaterialTheme.typography.titleSmall, color = c.foreground)
                                Text("${rec.reciter} · ${rec.publisher}", style = MaterialTheme.typography.bodySmall, color = c.primary)
                                SakinahStatusChip(label = rec.license, containerColor = c.goldSoft, contentColor = c.gold)
                            }
                            Button(
                                onClick = { vm.playRecitation(rec) },
                                colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تشغيل")
                            }
                        }
                    }
                }
            }
        }
    }
}
