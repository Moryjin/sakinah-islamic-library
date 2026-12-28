package com.app.sakinah.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.model.AdhkarCategory
import com.app.sakinah.core.model.DownloadPackId
import com.app.sakinah.core.model.DownloadStatus
import com.app.sakinah.core.model.OnlineDhikr
import com.app.sakinah.core.model.formatByteSize
import com.app.sakinah.core.ui.components.SakinahCard
import com.app.sakinah.core.ui.components.SakinahEmptyState
import com.app.sakinah.core.ui.components.SakinahSearchField
import com.app.sakinah.core.ui.components.SakinahStatusChip
import com.app.sakinah.core.ui.components.SakinahTopBar
import com.app.sakinah.core.ui.components.openTrustedExternalUrl
import com.app.sakinah.core.ui.theme.LocalSakinahBottomInset
import com.app.sakinah.core.ui.theme.SakinahBaseTheme
import com.app.sakinah.core.ui.theme.SakinahReadingSurface
import com.app.sakinah.core.ui.theme.SakinahTheme
import com.app.sakinah.core.ui.theme.defaultReadingSurfaceFor
import com.app.sakinah.core.ui.theme.readingPaletteFor
import com.app.sakinah.core.ui.theme.resolveSakinahTheme
import com.app.sakinah.core.ui.theme.sakinahQuranTextStyle
import com.app.sakinah.core.ui.theme.toSakinahDigits

@Composable
fun AdhkarScreen(
    vm: SakinahViewModel,
    onOpenItem: (String) -> Unit,
) {
    val c = SakinahTheme.colors
    var tabIndex by remember { mutableIntStateOf(0) }
    val localAdhkar = remember(vm.bundle.items) {
        vm.bundle.items.filter { it.kind == "adhkar" || it.kind == "dua" || it.reminder != null }
    }
    var categories by remember { mutableStateOf<List<AdhkarCategory>>(emptyList()) }
    var selectedCatId by remember { mutableStateOf<Int?>(null) }
    var selectedCatTitle by remember { mutableStateOf("") }
    var catDhikrs by remember { mutableStateOf<List<OnlineDhikr>>(emptyList()) }
    var loadingOnline by remember { mutableStateOf(false) }
    var errorOnline by remember { mutableStateOf<String?>(null) }
    val tapCounts = remember { mutableStateMapOf<Int, Int>() }
    var deckMode by remember { mutableStateOf(true) }
    var deckIndex by remember(selectedCatId) { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(tabIndex) {
        if (tabIndex == 1 && categories.isEmpty()) {
            loadingOnline = true
            errorOnline = null
            vm.onlineRepo.getAdhkarCategories()
                .onSuccess { categories = it; loadingOnline = false }
                .onFailure { errorOnline = it.message ?: "تعذر تحميل أبواب حصن المسلم"; loadingOnline = false }
        }
    }

    LaunchedEffect(selectedCatId) {
        val id = selectedCatId ?: return@LaunchedEffect
        loadingOnline = true
        errorOnline = null
        vm.onlineRepo.getAdhkarCategory(id)
            .onSuccess { (title, list) ->
                selectedCatTitle = title
                catDhikrs = list
                loadingOnline = false
            }
            .onFailure {
                errorOnline = it.message ?: "تعذر تحميل أذكار الباب"
                loadingOnline = false
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = if (selectedCatId != null) selectedCatTitle else "الأذكار وحصن المسلم",
            subtitle = "أذكار مأثورة موثّقة · عدّاد تسبيح هادئ",
            onBack = if (selectedCatId != null) { { selectedCatId = null; catDhikrs = emptyList() } } else null,
        )
        if (selectedCatId == null) {
            TabRow(selectedTabIndex = tabIndex, containerColor = c.background, contentColor = c.primary) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("الأذكار المحلية (${localAdhkar.size})") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("حصن المسلم الكامل") })
            }
        }

        if (selectedCatId != null) {
            when {
                loadingOnline -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = c.primary)
                }
                errorOnline != null -> Box(modifier = Modifier.padding(16.dp)) {
                    SakinahEmptyState(title = "تعذر التحميل", subtitle = errorOnline.orEmpty())
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { deckMode = true },
                                border = BorderStroke(1.dp, if (deckMode) c.primary else c.borderInteractive),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("وضع البطاقة الهادئة", color = if (deckMode) c.primary else c.muted)
                            }
                            OutlinedButton(
                                onClick = { deckMode = false },
                                border = BorderStroke(1.dp, if (!deckMode) c.primary else c.borderInteractive),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("قائمة الأذكار (${catDhikrs.size})", color = if (!deckMode) c.primary else c.muted)
                            }
                        }

                        if (deckMode && catDhikrs.isNotEmpty()) {
                            val safeIdx = deckIndex.coerceIn(0, catDhikrs.lastIndex)
                            val activeDhikr = catDhikrs[safeIdx]
                            val targetCount = activeDhikr.repeat.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1
                            val doneCount = tapCounts[activeDhikr.id] ?: 0
                            val remaining = (targetCount - doneCount).coerceAtLeast(0)
                            val progress = (doneCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)

                            val bottomInset = LocalSakinahBottomInset.current
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    LinearProgressIndicator(
                                        progress = { (safeIdx + 1).toFloat() / catDhikrs.size.toFloat() },
                                        modifier = Modifier.fillMaxWidth().height(6.dp),
                                        color = c.gold,
                                        trackColor = c.border,
                                    )
                                }
                                item {
                                    SakinahCard(
                                        containerColor = c.surfaceTint,
                                        borderColor = if (remaining == 0) c.success else c.primary.copy(alpha = 0.45f),
                                        contentPadding = PaddingValues(20.dp),
                                        onClick = {
                                            val next = doneCount + 1
                                            tapCounts[activeDhikr.id] = next
                                            if (next >= targetCount) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (safeIdx < catDhikrs.lastIndex) {
                                                    deckIndex = safeIdx + 1
                                                }
                                            } else {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        },
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            SakinahStatusChip(label = "ذكر ${safeIdx + 1} من ${catDhikrs.size}")
                                            SakinahStatusChip(
                                                label = if (remaining == 0) "اكتمل ✓" else "متبقي $remaining من $targetCount",
                                                containerColor = if (remaining == 0) c.success.copy(alpha = 0.2f) else c.goldSoft,
                                                contentColor = if (remaining == 0) c.success else c.gold,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = activeDhikr.text,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = c.foreground,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth().height(8.dp),
                                            color = if (remaining == 0) c.success else c.primary,
                                            trackColor = c.border,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "اضغط على البطاقة للتسبيح والانتقال التلقائي",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.muted,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { if (safeIdx > 0) deckIndex = safeIdx - 1 },
                                            enabled = safeIdx > 0,
                                            border = BorderStroke(1.dp, c.borderInteractive),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("الذكر السابق", color = c.foreground)
                                        }
                                        Button(
                                            onClick = { if (safeIdx < catDhikrs.lastIndex) deckIndex = safeIdx + 1 },
                                            enabled = safeIdx < catDhikrs.lastIndex,
                                            colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("الذكر التالي")
                                        }
                                    }
                                }
                            }
                        } else {
                            val bottomInset = LocalSakinahBottomInset.current
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(catDhikrs, key = { it.id }) { d ->
                                    val count = tapCounts[d.id] ?: 0
                                    SakinahCard(
                                        onClick = {
                                            tapCounts[d.id] = count + 1
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                    ) {
                                        Text(d.text, style = MaterialTheme.typography.bodyLarge, color = c.foreground)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            SakinahStatusChip(label = "المطلوب: ${d.repeat} · عدّك: $count")
                                            if (count > 0) {
                                                OutlinedButton(
                                                    onClick = { tapCounts[d.id] = 0 },
                                                    border = BorderStroke(1.dp, c.borderInteractive),
                                                ) {
                                                    Text("تصفير", color = c.primary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (tabIndex == 0) {
            val bottomInset = LocalSakinahBottomInset.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(localAdhkar, key = { it.id }) { item ->
                    LibraryItemRowCard(
                        item = item,
                        sectionTitle = item.reminder?.suggestedTime ?: "أذكار مأثورة",
                        onClick = { onOpenItem(item.id) },
                    )
                }
            }
        } else {
            when {
                loadingOnline -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = c.primary)
                }
                errorOnline != null -> Box(modifier = Modifier.padding(16.dp)) {
                    SakinahEmptyState(title = "تعذر تحميل حصن المسلم", subtitle = errorOnline.orEmpty())
                }
                else -> {
                    val bottomInset = LocalSakinahBottomInset.current
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(categories, key = { it.id }) { cat ->
                            SakinahCard(
                                contentPadding = PaddingValues(14.dp),
                                onClick = { selectedCatId = cat.id },
                            ) {
                                Text(cat.title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
                                Text("المصدر: حصن المسلم (hisnmuslim.com)", style = MaterialTheme.typography.labelSmall, color = c.muted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoreHubScreen(
    vm: SakinahViewModel,
    onOpenSearch: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenRecitations: () -> Unit,
    onOpenMadhabs: () -> Unit,
    onOpenPrayerQibla: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMethodology: () -> Unit,
) {
    val c = SakinahTheme.colors
    val bookmarks by vm.bookmarks.collectAsState()
    val savedDownloads by vm.savedDownloads.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(title = "المزيد والإعدادات", subtitle = "مكتبتك الإسلامية الموثّقة وقارئ هادئ")
        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                MoreRowItem("مواقيت الصلاة وبوصلة القبلة", "مواقيت دقيقة دون إنترنت لـ ٢٧ مدينة مع تحديد الموقع وبوصلة القبلة", Icons.Rounded.Explore, onOpenPrayerQibla)
            }
            item {
                MoreRowItem("المذاهب الأربعة والعقيدة الأثرية", "٤٨ كتاباً من الشاملة داخل التطبيق + مرجع ابن باز", Icons.Rounded.VerifiedUser, onOpenMadhabs)
            }
            item {
                MoreRowItem("تلاوات الخلفية ومؤقت النوم", "استمع لـ ١١٤ سورة والتلاوات المرخّصة مع إغلاق الشاشة", Icons.Rounded.GraphicEq, onOpenRecitations)
            }
            item {
                MoreRowItem("المسبحة التفاعلية الهادئة", "أذكار نبوية موثّقة بحلقة تقدم واهتزاز لطيف وعدّاد يومي", Icons.Rounded.TouchApp, onOpenTasbih)
            }
            item {
                MoreRowItem("البحث الشامل في المكتبة", "ابحث في جميع المواد الموثّقة بالسند والمصدر", Icons.Rounded.Search, onOpenSearch)
            }
            item {
                MoreRowItem("المحفوظات والمفضلة", "${bookmarks.size} عنصر محفوظ على جهازك", Icons.Rounded.Bookmark, onOpenSaved)
            }
            item {
                MoreRowItem("مدير التنزيلات والعمل دون إنترنت", "${savedDownloads.size} حزمة/تلاوة محملة", Icons.Rounded.CloudDone, onOpenDownloads)
            }
            item {
                MoreRowItem("إعدادات القراءة والمظهر والتذكيرات", "الوضع الفاتح / الداكن / AMOLED وحجم الخط والإشعارات", Icons.Rounded.Settings, onOpenSettings)
            }
            item {
                MoreRowItem("منهج التوثيق والمصادر المعتمدة", "قاعدة «لا سند، لا نص» وجميع المنصات الموثّقة المعتمدة", Icons.Rounded.VerifiedUser, onOpenMethodology)
            }
            item {
                SakinahCard(containerColor = c.surfaceTint.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = c.primary)
                        Text("عهد الخصوصية في سَكينة", style = MaterialTheme.typography.titleSmall, color = c.primary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "خالية تماماً من الإعلانات وأدوات التتبع والحسابات الإجبارية. جميع المحفوظات والتنزيلات والورد اليومي تبقى محلياً على جهازك فقط.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.foreground,
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreRowItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val c = SakinahTheme.colors
    SakinahCard(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, contentDescription = null, tint = c.primary, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.muted)
            }
        }
    }
}

@Composable
fun SearchScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query, vm.bundle.items) { vm.searchLibrary(query) }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(title = "البحث في المكتبة", subtitle = "${results.size} نتيجة موثّقة", onBack = onBack)
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            SakinahSearchField(value = query, onValueChange = { query = it }, placeholder = "ابحث عن حديث، آية، دعاء، كتاب، أو مصدر...")
        }
        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (results.isEmpty()) {
                item {
                    SakinahEmptyState(
                        title = "لا توجد نتائج مطابقة",
                        subtitle = "جرّب كلمة مفتاحية أقصر أو تصفح المصحف والصحيحين من الصفحة الرئيسية.",
                    )
                }
            } else {
                items(results, key = { it.id }) { item ->
                    LibraryItemRowCard(
                        item = item,
                        sectionTitle = vm.bundle.sectionMeta[item.kind]?.shortTitle ?: item.kind,
                        onClick = { onOpenItem(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadsScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val tasks by vm.downloadTasks.collectAsState()
    val saved by vm.savedDownloads.collectAsState()
    val totalBytes = remember(saved) { saved.sumOf { it.sizeBytes } }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "مدير التنزيلات",
            subtitle = "المساحة المستخدمة محلياً: ${formatByteSize(totalBytes)}",
            onBack = onBack,
        )
        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("حزم الكتب الكاملة دون إنترنت", style = MaterialTheme.typography.titleMedium, color = c.foreground)
            }
            items(DownloadPackId.entries, key = { it.key }) { pack ->
                val task = tasks[pack.key]
                val rec = saved.firstOrNull { it.key == pack.key }
                val isDownloading = task?.status == DownloadStatus.DOWNLOADING

                SakinahCard(borderColor = if (rec != null) c.success.copy(alpha = 0.45f) else c.border) {
                    Text(pack.title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
                    Text(pack.subtitle, style = MaterialTheme.typography.bodySmall, color = c.muted)
                    val taskError = task?.error
                    if (task != null && isDownloading) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { task.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = c.primary,
                            trackColor = c.border,
                        )
                        Text(
                            text = "جارٍ التنزيل... ${(task.progress * 100).toInt()}% (${formatByteSize(task.sizeBytes)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.primary,
                        )
                    } else if (taskError != null && rec == null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(taskError, style = MaterialTheme.typography.labelSmall, color = c.error)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isDownloading) {
                            OutlinedButton(onClick = { vm.cancelDownload(pack.key) }, modifier = Modifier.weight(1f)) {
                                Text("إلغاء التنزيل", color = c.error)
                            }
                        } else if (rec != null) {
                            SakinahStatusChip(
                                label = "جاهز دون إنترنت · ${formatByteSize(rec.sizeBytes)}",
                                containerColor = c.surfaceTint,
                                contentColor = c.success,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { vm.deleteDownload(pack.key) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف الحزمة", tint = c.error)
                            }
                        } else {
                            Button(
                                onClick = { vm.startPackDownload(pack) },
                                colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تنزيل للعمل دون اتصال")
                            }
                        }
                    }
                }
            }

            val audioFiles = saved.filter { it.key.startsWith("audio:") }
            if (audioFiles.isNotEmpty()) {
                item {
                    Text("التلاوات الصوتية المحفوظة (${audioFiles.size})", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                }
                items(audioFiles, key = { it.key }) { rec ->
                    SakinahCard(contentPadding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.title, style = MaterialTheme.typography.titleSmall, color = c.foreground)
                                Text(formatByteSize(rec.sizeBytes), style = MaterialTheme.typography.labelSmall, color = c.muted)
                            }
                            IconButton(onClick = { vm.deleteDownload(rec.key) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف التلاوة", tint = c.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
    onOpenRoute: (String) -> Unit,
) {
    val bookmarks by vm.bookmarks.collectAsState()
    val c = SakinahTheme.colors

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(title = "المحفوظات والمفضلة", subtitle = "${bookmarks.size} عنصر محفوظ", onBack = onBack)
        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (bookmarks.isEmpty()) {
                item {
                    SakinahEmptyState(
                        title = "لا توجد محفوظات بعد",
                        subtitle = "يمكنك حفظ أي سورة أو حديث أو مادة علمية من شريط القارئ للوصول إليها فوراً.",
                    )
                }
            } else {
                items(bookmarks, key = { it.id }) { bm ->
                    SakinahCard(onClick = { onOpenRoute(bm.route) }) {
                        Text(bm.title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
                        if (bm.subtitle.isNotBlank()) {
                            Text(bm.subtitle, style = MaterialTheme.typography.bodySmall, color = c.muted)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SakinahStatusChip(label = bm.sourceLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun ReadingSettingsScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val settings by vm.settings.collectAsState()
    val uiExtras by vm.uiExtras.collectAsState()
    val resolvedTheme = resolveSakinahTheme(settings.themeMode, uiExtras.amoledGlassEffects)
    val activeReadingSurface = uiExtras.readingSurfaceOverride ?: defaultReadingSurfaceFor(resolvedTheme.baseTheme)
    val readPalette = readingPaletteFor(activeReadingSurface)
    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun ensureNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(title = "إعدادات القراءة والتذكيرات", onBack = onBack)
        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Base Theme + Optional Glass Chrome + Reading Surface + Numerals
            item {
                SakinahCard {
                    Text("مظهر التطبيق الأساسي", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            SakinahBaseTheme.PARCHMENT to "رقّ (نهاري)",
                            SakinahBaseTheme.MIHRAB to "محراب (داكن)",
                            SakinahBaseTheme.AMOLED to "AMOLED",
                        ).forEach { (base, label) ->
                            val selected = resolvedTheme.baseTheme == base
                            if (selected) {
                                Button(
                                    onClick = { vm.setBaseTheme(base) },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { vm.setBaseTheme(base) },
                                    border = BorderStroke(1.dp, c.borderInteractive),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelMedium, color = c.foreground)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ReminderToggleRow(
                        label = "تأثير الزجاج السائل لشريط التنقل والمشغّل",
                        checked = resolvedTheme.glassEffectsEnabled,
                        onCheckedChange = { vm.setGlassEffectsEnabled(it) },
                    )
                    ReminderToggleRow(
                        label = "استخدام الأرقام العربية الهندية (٠١٢٣)",
                        checked = uiExtras.useArabicIndicNumerals,
                        onCheckedChange = { vm.setUseArabicIndicNumerals(it) },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("سطح القراءة المخصص (للمصحف والحديث والشاملة)", style = MaterialTheme.typography.titleSmall, color = c.foreground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val autoSelected = uiExtras.readingSurfaceOverride == null
                        if (autoSelected) {
                            Button(
                                onClick = { vm.setReadingSurface(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            ) {
                                Text("تلقائي", style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { vm.setReadingSurface(null) },
                                border = BorderStroke(1.dp, c.borderInteractive),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            ) {
                                Text("تلقائي", style = MaterialTheme.typography.labelSmall, color = c.foreground)
                            }
                        }
                        SakinahReadingSurface.entries.forEach { surface ->
                            val selected = uiExtras.readingSurfaceOverride == surface
                            if (selected) {
                                Button(
                                    onClick = { vm.setReadingSurface(surface) },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                ) {
                                    Text(surface.arabicLabel, style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { vm.setReadingSurface(surface) },
                                    border = BorderStroke(1.dp, c.borderInteractive),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                ) {
                                    Text(surface.arabicLabel, style = MaterialTheme.typography.labelSmall, color = c.foreground)
                                }
                            }
                        }
                    }
                }
            }

            // Font Size & Line Height Live Preview
            item {
                SakinahCard {
                    Text("حجم الخط: ${settings.fontSizeSp.toInt().toSakinahDigits()} sp", style = MaterialTheme.typography.titleSmall, color = c.foreground)
                    Slider(
                        value = settings.fontSizeSp,
                        onValueChange = { vm.setFontSize(it) },
                        valueRange = 15f..30f,
                        colors = SliderDefaults.colors(thumbColor = c.primary, activeTrackColor = c.primary),
                    )
                    Text(
                        text = "تباعد الأسطر: ${String.format(java.util.Locale.US, "%.2f", settings.lineHeightMultiplier).toSakinahDigits()}x",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.foreground,
                    )
                    Slider(
                        value = settings.lineHeightMultiplier,
                        onValueChange = { vm.setLineHeight(it) },
                        valueRange = 1.4f..2.2f,
                        colors = SliderDefaults.colors(thumbColor = c.primary, activeTrackColor = c.primary),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SakinahCard(
                        containerColor = readPalette.pageSurface,
                        borderColor = readPalette.border,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Text(
                            text = "﴿أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ﴾",
                            style = sakinahQuranTextStyle(
                                fontSizeSp = settings.fontSizeSp + 2f,
                                lineHeightMultiplier = (settings.lineHeightMultiplier + 0.25f).coerceIn(1.95f, 2.35f),
                            ),
                            color = readPalette.ink,
                        )
                    }
                }
            }

            // Local WorkManager Reminders
            item {
                SakinahCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = c.primary)
                        Text("التذكيرات المحلية (دون إنترنت)", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ReminderToggleRow("تذكير أذكار الصباح (٧:٠٠ ص)", settings.morningReminderEnabled) { enabled ->
                        if (enabled) ensureNotifPermission()
                        vm.updateReminders(morning = enabled)
                    }
                    ReminderToggleRow("تذكير أذكار المساء (٥:٠٠ م)", settings.eveningReminderEnabled) { enabled ->
                        if (enabled) ensureNotifPermission()
                        vm.updateReminders(evening = enabled)
                    }
                    ReminderToggleRow("تذكير الصلاة على النبي ﷺ (كل ٦ ساعات)", settings.salawatReminderEnabled) { enabled ->
                        if (enabled) ensureNotifPermission()
                        vm.updateReminders(salawat = enabled)
                    }
                    ReminderToggleRow("تذكير الورد اليومي (٩:٠٠ م)", settings.wardReminderEnabled) { enabled ->
                        if (enabled) ensureNotifPermission()
                        vm.updateReminders(ward = enabled)
                    }
                }
            }

            // Bookmarks & Progress Backup + Offline Cache Status
            item {
                val backupContext = LocalContext.current
                val backupScope = rememberCoroutineScope()
                var backupStatus by remember { mutableStateOf("") }
                val cachedShamelaCount = remember { vm.shamelaRepo.cachedPagesCount() }
                val exportBackupLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/json"),
                ) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    backupScope.launch {
                        runCatching {
                            val payload = vm.exportBackupJson()
                            withContext(Dispatchers.IO) {
                                backupContext.contentResolver.openOutputStream(uri)?.use { out ->
                                    out.write(payload.toByteArray(Charsets.UTF_8))
                                } ?: error("تعذر حفظ الملف")
                            }
                            backupStatus = "تم حفظ نسخة المحفوظات والتقدم بنجاح."
                        }.onFailure {
                            backupStatus = "تعذر حفظ النسخة الاحتياطية."
                        }
                    }
                }
                val importBackupLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument(),
                ) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    backupScope.launch {
                        runCatching {
                            val raw = withContext(Dispatchers.IO) {
                                backupContext.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                                    ?: error("الملف فارغ")
                            }
                            vm.importBackupJson(raw).getOrThrow()
                        }.onSuccess { count ->
                            backupStatus = "تمت استعادة المحفوظات والإعدادات بنجاح ($count عنصر موثّق)."
                        }.onFailure {
                            backupStatus = "تعذرت قراءة ملف النسخة الاحتياطية."
                        }
                    }
                }

                SakinahCard {
                    Text("النسخ الاحتياطي والحفظ دون إنترنت", style = MaterialTheme.typography.titleMedium, color = c.foreground)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (cachedShamelaCount > 0) {
                            "تم حفظ $cachedShamelaCount صفحة من كتب التراث تلقائياً للقراءة دون إنترنت، بالإضافة لحفظ أبواب حصن المسلم المفتوحة."
                        } else {
                            "كل صفحة تفتحها في كتب التراث أو حصن المسلم تُحفظ تلقائياً على جهازك للعودة إليها دون إنترنت."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted,
                    )
                    if (backupStatus.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(backupStatus, style = MaterialTheme.typography.bodySmall, color = c.primary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val stamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                                exportBackupLauncher.launch("sakinah-backup-$stamp.json")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("حفظ المحفوظات", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                            border = BorderStroke(1.dp, c.primary),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("استعادة نسخة", style = MaterialTheme.typography.labelMedium, color = c.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val c = SakinahTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.foreground, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = c.onPrimary, checkedTrackColor = c.primary),
        )
    }
}

@Composable
fun MethodologyAndSourcesScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(title = "منهج التوثيق والمصادر", subtitle = "قاعدة «لا سند، لا نص»", onBack = onBack)
        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SakinahCard(containerColor = c.surfaceTint.copy(alpha = 0.5f)) {
                    Text("ميثاق سَكينة العلمي", style = MaterialTheme.typography.titleMedium, color = c.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "١) لا يُعرض أي نص شرعي دون بطاقة مصدر مكتملة ورابط HTTPS من قائمة النطاقات المعتمدة.\n٢) بطاقة التوثيق تثبت نسبة النص إلى مصدره الرقمي المعتمد، لكنها لا تغني عن التحقيق العلمي أو المطابقة مع الطبعات الورقية.\n٣) تلاوات الـ ١١٤ سورة تُبث من cdn.islamic.network (ليست CC0)، بينما مختارات Wikimedia تحمل رخصها الفعلية (CC0 1.0 أو CC BY 4.0 أو CC BY-SA 4.0).\n٤) لا يجمع التطبيق أي تحليلات أو إعلانات، غير أن جلب المحتوى الحي من shamela.ws أو واجهات النصوص/الصوت يكشف للخادم المستضيف عنوان IP والمسار المطلوب فقط.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.foreground,
                    )
                }
            }
            item {
                Text("المصادر العشرة المعتمدة (${vm.bundle.sourceDirectory.size})", style = MaterialTheme.typography.titleMedium, color = c.foreground)
            }
            items(vm.bundle.sourceDirectory, key = { it.id }) { src ->
                SakinahCard(onClick = { openTrustedExternalUrl(context, src.url) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(src.name, style = MaterialTheme.typography.titleSmall, color = c.foreground, modifier = Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(src.scope, style = MaterialTheme.typography.bodySmall, color = c.muted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(src.url, style = MaterialTheme.typography.labelSmall, color = c.primary)
                }
            }
        }
    }
}
