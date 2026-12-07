package com.app.sakinah.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sakinah.SakinahDomainLogic
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.model.DownloadStatus
import com.app.sakinah.core.model.LibraryItem
import com.app.sakinah.core.ui.components.CitationProofCard
import com.app.sakinah.core.ui.components.SakinahCard
import com.app.sakinah.core.ui.components.SakinahEmptyState
import com.app.sakinah.core.ui.components.SakinahStatusChip
import com.app.sakinah.core.ui.components.SakinahTopBar
import com.app.sakinah.core.ui.components.openTrustedExternalUrl
import com.app.sakinah.core.ui.theme.SakinahTheme
import com.app.sakinah.core.ui.theme.parseSectionColor
import com.app.sakinah.core.ui.R as UiR

@Composable
fun HomeScreen(
    vm: SakinahViewModel,
    onOpenSearch: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenHadith: (String) -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenMethodology: () -> Unit,
    onOpenItem: (String) -> Unit,
) {
    val c = SakinahTheme.colors
    val settings by vm.settings.collectAsState()
    val savedDownloads by vm.savedDownloads.collectAsState()
    val todayKey = remember { vm.todayKey() }
    val wardDoneToday = settings.dailyWardDateKey == todayKey && settings.dailyWardCompletedToday
    val featuredItems = remember(vm.bundle.items) { vm.bundle.items.take(6) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Brand Hero Header
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, c.primary.copy(alpha = 0.25f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = if (c.isDark) {
                                    listOf(Color(0xFF0E342A), Color(0xFF154236))
                                } else {
                                    listOf(Color(0xFF0F5B4C), Color(0xFF156E5C))
                                },
                            ),
                        )
                        .padding(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(
                                painter = painterResource(id = UiR.drawable.sakinah_brand_icon),
                                contentDescription = "شعار سَكينة",
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "سَكينة · المكتبة الإسلامية الرقمية",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = "الإصدار الثاني الأصيل · لا سند، لا نص · بلا إعلانات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD9F3E7),
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(42.dp),
                            ) {
                                IconButton(onClick = onOpenSearch) {
                                    Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = Color.White)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SakinahStatusChip(
                                label = "${vm.bundle.items.size} مادة موثّقة",
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White,
                            )
                            SakinahStatusChip(
                                label = "${vm.bundle.sourceDirectory.size} مصادر معتمدة",
                                containerColor = Color(0xFFC3944B).copy(alpha = 0.30f),
                                contentColor = Color(0xFFFFEBC2),
                            )
                            if (savedDownloads.isNotEmpty()) {
                                SakinahStatusChip(
                                    label = "${savedDownloads.size} دون إنترنت",
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Ward Card + Resume Reading
        item {
            SakinahCard(
                containerColor = c.surface,
                borderColor = if (wardDoneToday) c.success.copy(alpha = 0.5f) else c.border,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("الورد اليومي الهادئ", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                        Text(
                            text = if (wardDoneToday) {
                                "أتممت ورد اليوم بفضل الله · سلسلة ${settings.dailyWardStreak} يوم"
                            } else {
                                "آخر قراءة: ${settings.lastSurahName} · السلسلة: ${settings.dailyWardStreak} يوم"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = c.muted,
                        )
                    }
                    IconButton(onClick = { vm.toggleDailyWard() }) {
                        Icon(
                            imageVector = if (wardDoneToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "إتمام الورد اليومي",
                            tint = if (wardDoneToday) c.success else c.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onOpenSurah(settings.lastSurahNumber) },
                        colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("متابعة ${settings.lastSurahName}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenDownloads,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, c.border),
                    ) {
                        Icon(Icons.Rounded.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp), tint = c.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("التنزيلات", color = c.foreground)
                    }
                }
            }
        }

        // Quick 4 Core Pillars Grid
        item {
            Text("الأصول العلمية الكاملة", style = MaterialTheme.typography.titleMedium, color = c.foreground)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickPillarCard(
                        title = "المصحف الشريف",
                        subtitle = "١١٤ سورة بالرسم العثماني",
                        accent = c.primary,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenQuran,
                    )
                    QuickPillarCard(
                        title = "صحيح البخاري",
                        subtitle = "٩٧ كتاباً موثّقاً",
                        accent = Color(0xFF6B4F2C),
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenHadith("bukhari") },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickPillarCard(
                        title = "صحيح مسلم",
                        subtitle = "٥٧ قسماً مع المقدمة",
                        accent = Color(0xFF475569),
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenHadith("muslim") },
                    )
                    QuickPillarCard(
                        title = "حصن المسلم",
                        subtitle = "الأذكار والتسبيح والتذكير",
                        accent = c.gold,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenAdhkar,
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
                Text("مختارات موثّقة بالسند والمصدر", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                OutlinedButton(
                    onClick = onOpenMethodology,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, c.border),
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

        item { Spacer(modifier = Modifier.height(84.dp)) }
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
    onOpenSearch: () -> Unit,
) {
    val c = SakinahTheme.colors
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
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
                item { Spacer(modifier = Modifier.height(84.dp)) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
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
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(entry.description, style = MaterialTheme.typography.bodySmall, color = c.muted)
                        Spacer(modifier = Modifier.height(6.dp))
                        SakinahStatusChip(label = entry.catalogLabel)
                    }
                }
                item { Spacer(modifier = Modifier.height(84.dp)) }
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
            contentPadding = PaddingValues(16.dp),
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
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.primary)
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
            item { Spacer(modifier = Modifier.height(84.dp)) }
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
    val context = LocalContext.current
    val item = remember(itemId) { vm.findItemById(itemId) }
    val settings by vm.settings.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val downloadTasks by vm.downloadTasks.collectAsState()
    val savedDownloads by vm.savedDownloads.collectAsState()
    val isBookmarked = bookmarks.any { it.id == itemId }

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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Main Verified Text Body
            item {
                SakinahCard(contentPadding = PaddingValues(20.dp)) {
                    if (item.subtitle.isNotBlank()) {
                        Text(item.subtitle, style = MaterialTheme.typography.titleSmall, color = c.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Text(
                        text = item.body,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = settings.fontSizeSp.sp,
                            lineHeight = (settings.fontSizeSp * settings.lineHeightMultiplier).sp,
                        ),
                        color = c.foreground,
                    )
                }
            }

            // Licensed Recitations with ExoPlayer + Offline Download
            if (recitations.isNotEmpty()) {
                item {
                    Text("التلاوات الصوتية المرخّصة", style = MaterialTheme.typography.titleMedium, color = c.foreground)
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
                                Text(if (isSavedOffline) "تشغيل دون إنترنت" else "استماع مباشر")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (isSavedOffline) vm.deleteDownload(audioKey) else vm.startRecitationDownload(rec)
                                },
                                border = BorderStroke(1.dp, c.border),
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

            // Mandatory Source Proof Card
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

            item { Spacer(modifier = Modifier.height(92.dp)) }
        }
    }
}
