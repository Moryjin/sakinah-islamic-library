package com.app.sakinah.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sakinah.SakinahDomainLogic
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.data.PrayerAndQiblaEngine
import com.app.sakinah.core.model.DownloadStatus
import com.app.sakinah.core.model.LibraryItem
import com.app.sakinah.core.model.PrayerCalculationMethod
import com.app.sakinah.core.model.QuranReciter
import com.app.sakinah.core.model.SAKINAH_CITIES
import com.app.sakinah.core.model.VERIFIED_MADHAB_BOOKS
import com.app.sakinah.core.model.formatClockMinutes
import com.app.sakinah.core.ui.components.CitationProofCard
import com.app.sakinah.core.ui.components.IslamicGeometricBackdrop
import com.app.sakinah.core.ui.components.SakinahCard
import com.app.sakinah.core.ui.components.SakinahEmptyState
import com.app.sakinah.core.ui.components.SakinahStatusChip
import com.app.sakinah.core.ui.components.SakinahTopBar
import com.app.sakinah.core.ui.components.openTrustedExternalUrl
import com.app.sakinah.core.ui.theme.LocalSakinahBottomInset
import com.app.sakinah.core.ui.theme.SakinahTheme
import com.app.sakinah.core.ui.theme.defaultReadingSurfaceFor
import com.app.sakinah.core.ui.theme.parseSectionColor
import com.app.sakinah.core.ui.theme.readingPaletteFor
import com.app.sakinah.core.ui.theme.resolveSakinahTheme
import com.app.sakinah.core.ui.theme.sakinahScriptureTextStyle
import com.app.sakinah.core.ui.R as UiR

@Composable
fun HomeScreen(
    vm: SakinahViewModel,
    onOpenSearch: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenHadith: (String) -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenRecitations: () -> Unit,
    onOpenMadhabs: () -> Unit,
    onOpenPrayerQibla: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenMethodology: () -> Unit,
    onOpenItem: (String) -> Unit,
) {
    val c = SakinahTheme.colors
    val bottomInset = LocalSakinahBottomInset.current
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    val savedDownloads by vm.savedDownloads.collectAsState()
    val todayKey = remember { vm.todayKey() }
    val wardDoneToday = settings.dailyWardDateKey == todayKey && settings.dailyWardCompletedToday
    val tasbihToday = if (settings.tasbihDateKey == todayKey) settings.tasbihTotalToday else 0
    val (greetingTitle, greetingSub) = remember { vm.currentGreeting() }
    val dailyItem = remember(vm.bundle.items) { vm.dailyVerifiedItem() }
    val featuredItems = remember(vm.bundle.items) { vm.bundle.items.take(6) }
    val preferredReciter = QuranReciter.fromId(settings.preferredReciterId)

    // Live Offline Next-Prayer & Qibla calculation for Home Bento tile
    val activeCity = remember(settings.selectedCityId) {
        SAKINAH_CITIES.firstOrNull { it.id == settings.selectedCityId } ?: SAKINAH_CITIES.first()
    }
    val customLat = settings.customLat
    val customLon = settings.customLon
    val activeLat = customLat ?: activeCity.latitude
    val activeLon = customLon ?: activeCity.longitude
    val activeTz = if (customLat != null && customLon != null) {
        java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
    } else activeCity.tzOffsetHours
    val calNow = remember { java.util.Calendar.getInstance() }
    val prayerDay = remember(activeLat, activeLon, activeTz, settings.prayerMethodId, settings.asrHanafi) {
        PrayerAndQiblaEngine.computePrayerTimes(
            year = calNow.get(java.util.Calendar.YEAR),
            month = calNow.get(java.util.Calendar.MONTH) + 1,
            day = calNow.get(java.util.Calendar.DAY_OF_MONTH),
            latDeg = activeLat,
            lonDeg = activeLon,
            tzOffsetHours = activeTz,
            method = PrayerCalculationMethod.fromId(settings.prayerMethodId),
            asrHanafi = settings.asrHanafi,
        )
    }
    val (nextPrayerName, nextRemMin) = remember(prayerDay) {
        val nowM = calNow.get(java.util.Calendar.HOUR_OF_DAY) * 60 + calNow.get(java.util.Calendar.MINUTE)
        PrayerAndQiblaEngine.findNextPrayer(prayerDay, nowM)
    }
    val nextPrayerClock = remember(prayerDay, nextPrayerName) {
        val mins = prayerDay.asOrderedList().firstOrNull { it.first == nextPrayerName }?.second ?: prayerDay.fajrMinutes
        formatClockMinutes(mins)
    }
    val qiblaDeg = remember(activeLat, activeLon) {
        PrayerAndQiblaEngine.computeQiblaBearing(activeLat, activeLon).toInt()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = bottomInset),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Andalusian Sanctuary Architectural Hero
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color(0xFFE7BD72).copy(alpha = 0.45f)),
                shadowElevation = 6.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = if (c.isDark) {
                                    listOf(Color(0xFF0E262A), Color(0xFF174447), Color(0xFF0D2024))
                                } else {
                                    listOf(Color(0xFF144345), Color(0xFF1D5D5E), Color(0xFF123A3C))
                                },
                            ),
                        ),
                ) {
                    IslamicGeometricBackdrop(
                        modifier = Modifier.matchParentSize(),
                        lineColor = Color(0xFFE7BD72).copy(alpha = 0.14f),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, Color(0xFFE7BD72).copy(alpha = 0.6f)),
                                color = Color.Transparent,
                            ) {
                                Image(
                                    painter = painterResource(id = UiR.drawable.sakinah_brand_icon),
                                    contentDescription = "شعار سَكينة",
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(15.dp)),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = greetingTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFFCF9F2),
                                )
                                Text(
                                    text = greetingSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD5EDE8),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(44.dp),
                            ) {
                                IconButton(onClick = onOpenSearch) {
                                    Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = Color.White)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SakinahStatusChip(
                                label = "سَكينة · لا سند، لا نص",
                                containerColor = Color(0xFFE7BD72).copy(alpha = 0.28f),
                                contentColor = Color(0xFFFFF2D1),
                            )
                            SakinahStatusChip(
                                label = "$nextPrayerName $nextPrayerClock",
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White,
                                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onOpenPrayerQibla),
                            )
                            if (savedDownloads.isNotEmpty()) {
                                SakinahStatusChip(
                                    label = "${savedDownloads.size} محلي",
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Asymmetric Bento Row 1: Wide Mushaf & Ward (1.45f) + Compact Prayer & Qibla Sanctuary (1f)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SakinahCard(
                    modifier = Modifier.weight(1.42f),
                    containerColor = c.surface,
                    borderColor = if (wardDoneToday) c.success.copy(alpha = 0.55f) else c.primary.copy(alpha = 0.28f),
                    contentPadding = PaddingValues(15.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("المصحف والورد", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                            Text(
                                text = "${settings.lastSurahName} · ${settings.dailyWardStreak} يوم",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { vm.toggleDailyWard() }, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = if (wardDoneToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "إتمام الورد",
                                tint = if (wardDoneToday) c.success else c.primary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (settings.lastSurahNumber.toFloat() / 114f).coerceIn(0.03f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = c.primary,
                        trackColor = c.surfaceTint,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { onOpenSurah(settings.lastSurahNumber) },
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("متابعة", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { vm.playSurahRecitation(settings.lastSurahNumber, settings.lastSurahName, preferredReciter) },
                            border = BorderStroke(1.dp, c.gold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "استماع", tint = c.gold, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                SakinahCard(
                    modifier = Modifier.weight(1f),
                    containerColor = c.goldSoft.copy(alpha = if (c.isDark) 0.78f else 0.92f),
                    borderColor = c.gold.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(15.dp),
                    onClick = onOpenPrayerQibla,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                        Text("الصلاة والقبلة", style = MaterialTheme.typography.titleSmall, color = c.gold, maxLines = 1)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(nextPrayerName, style = MaterialTheme.typography.titleLarge, color = c.foreground)
                    Text(nextPrayerClock, style = MaterialTheme.typography.labelLarge, color = c.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "بعد ${nextRemMin / 60}س ${nextRemMin % 60}د · القبلة ${qiblaDeg}°",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.muted,
                        maxLines = 2,
                    )
                }
            }
        }

        // Asymmetric Bento Row 2: Wide Four Madhabs & Shamela In-App Reader (1.5f) + Compact Tasbih Counter (0.95f)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SakinahCard(
                    modifier = Modifier.weight(1.5f),
                    containerColor = c.surfaceTint.copy(alpha = 0.65f),
                    borderColor = c.primary.copy(alpha = 0.36f),
                    contentPadding = PaddingValues(15.dp),
                    onClick = onOpenMadhabs,
                ) {
                    SakinahStatusChip(label = "٤٨ كتاباً بالشاملة + ١ ابن باز")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("المذاهب الأربعة والعقيدة الأثرية", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                    Text(
                        text = "الحنفية · المالكية · الشافعية · الحنبلية · الأثرية والسلف",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted,
                    )
                }

                SakinahCard(
                    modifier = Modifier.weight(0.95f),
                    containerColor = c.surface,
                    borderColor = c.border,
                    contentPadding = PaddingValues(15.dp),
                    onClick = onOpenTasbih,
                ) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = c.primary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("المسبحة", style = MaterialTheme.typography.titleSmall, color = c.foreground)
                    Text(
                        text = if (tasbihToday > 0) "$tasbihToday اليوم" else "٧ أذكار مسندة",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.gold,
                    )
                }
            }
        }

        // Quick Action Ribbon
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    QuickActionPill("تلاوات الخلفية", Icons.Rounded.GraphicEq, c.primary, onOpenRecitations)
                }
                item {
                    QuickActionPill("مواقيت الصلاة", Icons.Rounded.Schedule, c.gold, onOpenPrayerQibla)
                }
                item {
                    QuickActionPill("المصحف (١١٤)", Icons.AutoMirrored.Rounded.MenuBook, c.primary, onOpenQuran)
                }
                item {
                    QuickActionPill("التنزيلات", Icons.Rounded.CloudDone, c.success, onOpenDownloads)
                }
            }
        }

        // Core Pillars Strip: Bukhari, Muslim, Hisn Al-Muslim
        item {
            Text("الكتب الستة والأذكار", style = MaterialTheme.typography.titleMedium, color = c.foreground)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickPillarCard(
                    title = "البخاري",
                    subtitle = "٩٧ كتاباً",
                    accent = Color(0xFF8C5D2A),
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenHadith("bukhari") },
                )
                QuickPillarCard(
                    title = "مسلم",
                    subtitle = "٥٧ قسماً",
                    accent = Color(0xFF174E4F),
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenHadith("muslim") },
                )
                QuickPillarCard(
                    title = "حصن المسلم",
                    subtitle = "أذكار مأثورة",
                    accent = c.gold,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenAdhkar,
                )
            }
        }

        // Daily Verified Reflection Card
        if (dailyItem != null) {
            item {
                SakinahCard(
                    containerColor = c.surface,
                    borderColor = c.gold.copy(alpha = 0.4f),
                    onClick = { onOpenItem(dailyItem.id) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                            Text("إشراقة اليوم الموثّقة", style = MaterialTheme.typography.titleSmall, color = c.gold)
                        }
                        IconButton(
                            onClick = {
                                val text = SakinahDomainLogic.formatShareCitation(dailyItem)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة إشراقة اليوم بالسند"))
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "مشاركة بالسند", tint = c.gold, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(dailyItem.title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dailyItem.excerpt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.muted,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "المصدر: ${dailyItem.source.label} · اضغط لقراءة بطاقة السند الكاملة",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.primary,
                    )
                }
            }
        }

        // Featured Verified Materials
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("مختارات موثّقة بالسند", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                OutlinedButton(
                    onClick = onOpenMethodology,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, c.borderInteractive),
                ) {
                    Text("المنهج والمصادر", style = MaterialTheme.typography.labelMedium, color = c.primary)
                }
            }
        }

        items(featuredItems, key = { it.id }) { item ->
            LibraryItemRowCard(
                item = item,
                sectionTitle = vm.bundle.sectionMeta[item.kind]?.shortTitle ?: item.kind,
                onClick = { onOpenItem(item.id) },
            )
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    val c = SakinahTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = c.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = c.foreground)
        }
    }
}

@Composable
private fun QuickPillarCard(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = SakinahTheme.colors
    SakinahCard(
        modifier = modifier,
        containerColor = c.surface,
        borderColor = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = c.foreground, maxLines = 1)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun LibraryItemRowCard(
    item: LibraryItem,
    sectionTitle: String,
    onClick: () -> Unit,
) {
    val c = SakinahTheme.colors
    SakinahCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SakinahStatusChip(label = sectionTitle)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = c.primary, modifier = Modifier.size(15.dp))
                Text(item.source.site, style = MaterialTheme.typography.labelSmall, color = c.muted)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(item.title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
        if (item.subtitle.isNotBlank()) {
            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = c.primary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.excerpt,
            style = MaterialTheme.typography.bodyMedium,
            color = c.muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun LibraryScreen(
    vm: SakinahViewModel,
    onOpenSection: (String) -> Unit,
    onOpenMadhabs: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val c = SakinahTheme.colors
    val bottomInset = LocalSakinahBottomInset.current
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) }
    val sections = remember(vm.bundle.sectionMeta) { vm.bundle.sectionMeta.entries.toList() }
    val catalogEntries = remember(vm.bundle.bookCatalog) { vm.bundle.bookCatalog.values.toList() }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "المكتبة العلمية",
            subtitle = "${sections.size} قسماً موثّقاً · وفهرس الكتب والمصادر",
            actions = {
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = c.primary)
                }
            },
        )
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = c.background,
            contentColor = c.primary,
        ) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("أقسام المكتبة (${sections.size})") })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("فهرس الكتب (${catalogEntries.size})") })
        }

        if (tabIndex == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    SakinahCard(
                        containerColor = c.goldSoft.copy(alpha = if (c.isDark) 0.7f else 0.85f),
                        borderColor = c.gold.copy(alpha = 0.45f),
                        onClick = onOpenMadhabs,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("المذاهب الأربعة والعقيدة الأثرية ومنهج السلف", style = MaterialTheme.typography.titleMedium, color = c.foreground, modifier = Modifier.weight(1f))
                            SakinahStatusChip(label = "${VERIFIED_MADHAB_BOOKS.size} مرجعاً", containerColor = c.primary, contentColor = c.onPrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("٤٨ كتاباً من shamela.ws تُقرأ داخل التطبيق + مرجع واحد من binbaz.org.sa", style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                }
                items(sections, key = { it.key }) { (kind, meta) ->
                    val count = remember(kind) { vm.itemsInSection(kind).size }
                    val accent = parseSectionColor(meta.color, c.primary)
                    SakinahCard(
                        borderColor = accent.copy(alpha = 0.35f),
                        onClick = { onOpenSection(kind) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(meta.title, style = MaterialTheme.typography.titleMedium, color = c.foreground, modifier = Modifier.weight(1f))
                            SakinahStatusChip(
                                label = if (count > 0) "$count مادة محلية" else "مرتبط بالمصدر",
                                containerColor = accent.copy(alpha = 0.14f),
                                contentColor = if (c.isDark) c.primary else accent,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(meta.description, style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(catalogEntries, key = { it.kind }) { entry ->
                    SakinahCard(onClick = { openTrustedExternalUrl(context, entry.catalogUrl) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, color = c.foreground, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(entry.description, style = MaterialTheme.typography.bodySmall, color = c.muted)
                        Spacer(modifier = Modifier.height(6.dp))
                        SakinahStatusChip(label = entry.catalogLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionDetailScreen(
    kind: String,
    vm: SakinahViewModel,
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
) {
    val c = SakinahTheme.colors
    val bottomInset = LocalSakinahBottomInset.current
    val context = LocalContext.current
    val meta = vm.bundle.sectionMeta[kind]
    val catalog = vm.bundle.bookCatalog[kind]
    val items = remember(kind, vm.bundle.items) { vm.itemsInSection(kind) }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = meta?.title ?: kind,
            subtitle = "${items.size} مادة موثّقة",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (meta != null) {
                item {
                    SakinahCard(containerColor = c.surfaceTint.copy(alpha = 0.5f)) {
                        Text(meta.description, style = MaterialTheme.typography.bodyMedium, color = c.foreground)
                        if (catalog != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { openTrustedExternalUrl(context, catalog.catalogUrl) },
                                border = BorderStroke(1.dp, c.primary),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(catalog.catalogLabel, color = c.primary)
                            }
                        }
                    }
                }
            }
            if (items.isEmpty()) {
                item {
                    SakinahEmptyState(
                        title = "المحتوى مرتبط بالمصدر الرسمي مباشرة",
                        subtitle = "عملاً بمنهج «لا سند، لا نص» نفتح هذا القسم عبر فهرسه العلمي الموثّق دون اختلاق نصوص.",
                        actionLabel = catalog?.catalogLabel,
                        onAction = catalog?.let { cat -> { openTrustedExternalUrl(context, cat.catalogUrl) } },
                    )
                }
            } else {
                items(items, key = { it.id }) { item ->
                    LibraryItemRowCard(
                        item = item,
                        sectionTitle = meta?.shortTitle ?: kind,
                        onClick = { onOpenItem(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
fun ReaderScreen(
    itemId: String,
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val bottomInset = LocalSakinahBottomInset.current
    val context = LocalContext.current
    val item = remember(itemId) { vm.findItemById(itemId) }
    val settings by vm.settings.collectAsState()
    val uiExtras by vm.uiExtras.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val downloadTasks by vm.downloadTasks.collectAsState()
    val savedDownloads by vm.savedDownloads.collectAsState()
    val isBookmarked = bookmarks.any { it.id == itemId }
    val resolvedTheme = resolveSakinahTheme(settings.themeMode, uiExtras.amoledGlassEffects)
    val activeReadingSurface = uiExtras.readingSurfaceOverride ?: defaultReadingSurfaceFor(resolvedTheme.baseTheme)
    val readPalette = readingPaletteFor(activeReadingSurface)

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = item?.title ?: "القارئ الموثّق",
            subtitle = item?.source?.site,
            onBack = onBack,
            actions = {
                if (item != null) {
                    IconButton(onClick = { vm.toggleBookmark(item) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "حفظ",
                            tint = c.primary,
                        )
                    }
                    IconButton(
                        onClick = {
                            val shareText = SakinahDomainLogic.formatShareCitation(item)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "مشاركة المادة مع السند"))
                        },
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة بالسند", tint = c.primary)
                    }
                }
            },
        )

        if (item == null) {
            Box(modifier = Modifier.padding(16.dp)) {
                SakinahEmptyState(
                    title = "المادة غير متوفرة",
                    subtitle = "تعذر العثور على هذه المادة في الحزمة الموثّقة.",
                    actionLabel = "العودة",
                    onAction = onBack,
                )
            }
            return
        }

        val recitations = item.recitations.orEmpty()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SakinahCard(
                    containerColor = readPalette.pageSurface,
                    borderColor = readPalette.border,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    if (item.subtitle.isNotBlank()) {
                        Text(item.subtitle, style = MaterialTheme.typography.titleSmall, color = readPalette.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Text(
                        text = item.body,
                        style = sakinahScriptureTextStyle(
                            fontSizeSp = settings.fontSizeSp,
                            lineHeightMultiplier = (settings.lineHeightMultiplier + 0.10f).coerceIn(1.65f, 2.25f),
                        ),
                        color = readPalette.ink,
                    )
                }
            }

            if (recitations.isNotEmpty()) {
                item {
                    Text("التلاوات الصوتية بالخلفية (مرخّصة)", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                }
                items(recitations, key = { it.audioUrl }) { rec ->
                    val audioKey = "audio:${rec.audioUrl}"
                    val task = downloadTasks[audioKey]
                    val isSavedOffline = savedDownloads.any { it.key == audioKey }
                    SakinahCard(borderColor = c.gold.copy(alpha = 0.4f)) {
                        Text(rec.title, style = MaterialTheme.typography.titleSmall, color = c.foreground)
                        Text("${rec.reciter} · ${rec.riwayah}", style = MaterialTheme.typography.bodySmall, color = c.primary)
                        Text("الترخيص: ${rec.license} · ${rec.publisher}", style = MaterialTheme.typography.labelSmall, color = c.muted)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.playRecitation(rec) },
                                colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSavedOffline) "تشغيل بالخلفية (محلي)" else "استماع بالخلفية")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (isSavedOffline) vm.deleteDownload(audioKey) else vm.startRecitationDownload(rec)
                                },
                                border = BorderStroke(1.dp, c.borderInteractive),
                            ) {
                                Icon(
                                    imageVector = if (isSavedOffline) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = c.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when {
                                        task?.status == DownloadStatus.DOWNLOADING -> "${(task.progress * 100).toInt()}%"
                                        isSavedOffline -> "محفوظ"
                                        else -> "تنزيل"
                                    },
                                    color = c.foreground,
                                )
                            }
                        }
                    }
                }
            }

            item {
                CitationProofCard(
                    source = item.source,
                    hadith = item.hadith,
                    tafsir = item.tafsir,
                    book = item.book,
                    qiraat = item.qiraat,
                    reminder = item.reminder,
                )
            }
        }
    }
}
