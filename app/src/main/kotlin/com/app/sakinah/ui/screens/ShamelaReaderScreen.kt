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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.model.ShamelaBookIndex
import com.app.sakinah.core.model.ShamelaPageContent
import com.app.sakinah.core.model.SourceMeta
import com.app.sakinah.core.model.VERIFIED_MADHAB_BOOKS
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
import com.app.sakinah.core.ui.theme.sakinahScriptureTextStyle
import com.app.sakinah.core.ui.theme.toSakinahDigits

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShamelaReaderScreen(
    bookId: Int,
    initialPage: Int,
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    val uiExtras by vm.uiExtras.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val resolvedTheme = resolveSakinahTheme(settings.themeMode, uiExtras.amoledGlassEffects)
    val activeReadingSurface = uiExtras.readingSurfaceOverride ?: defaultReadingSurfaceFor(resolvedTheme.baseTheme)
    val readPalette = readingPaletteFor(activeReadingSurface)

    val knownBook = remember(bookId) {
        VERIFIED_MADHAB_BOOKS.firstOrNull { it.sourceUrl == "https://shamela.ws/book/$bookId" }
    }
    val fallbackTitle = knownBook?.title ?: "كتاب الشاملة #$bookId"

    var currentPage by remember(bookId, initialPage) { mutableIntStateOf(initialPage.coerceAtLeast(1)) }
    var bookIndex by remember(bookId) { mutableStateOf<ShamelaBookIndex?>(null) }
    var pageContent by remember { mutableStateOf<ShamelaPageContent?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var showTocSheet by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var jumpInput by remember { mutableStateOf("") }
    var showPageSearch by remember { mutableStateOf(false) }
    var pageSearchQuery by remember { mutableStateOf("") }

    val pageBookmarkId = "shamela-$bookId-$currentPage"
    val isBookmarked = bookmarks.any { it.id == pageBookmarkId }

    LaunchedEffect(bookId) {
        vm.shamelaRepo.getBookIndex(bookId, fallbackTitle)
            .onSuccess { idx ->
                bookIndex = idx
                // If user opened page 1 and TOC starts at a later intro page, stay on page 1 unless empty
            }
    }

    LaunchedEffect(bookId, currentPage, reloadNonce) {
        loading = true
        error = null
        vm.shamelaRepo.getBookPage(bookId, currentPage, fallbackTitle)
            .onSuccess { content ->
                pageContent = content
                loading = false
            }
            .onFailure { err ->
                error = err.message ?: "تعذر تحميل الصفحة من المكتبة الشاملة"
                loading = false
            }
    }

    val totalPages = maxOf(pageContent?.totalPages ?: 1, bookIndex?.totalPages ?: 1, currentPage)
    val displayTitle = pageContent?.bookTitle?.ifBlank { fallbackTitle } ?: fallbackTitle

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = displayTitle,
            subtitle = "صفحة $currentPage من $totalPages · القارئ الداخلي للشاملة",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showPageSearch = !showPageSearch; if (!showPageSearch) pageSearchQuery = "" }) {
                    Icon(Icons.Rounded.Search, contentDescription = "بحث في الصفحة", tint = if (showPageSearch) c.gold else c.primary)
                }
                IconButton(onClick = { showTocSheet = true }) {
                    Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, contentDescription = "فهرس الكتاب", tint = c.primary)
                }
                IconButton(onClick = { vm.setFontSize(settings.fontSizeSp - 2f) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = c.primary)
                }
                IconButton(onClick = { vm.setFontSize(settings.fontSizeSp + 2f) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = c.primary)
                }
                IconButton(
                    onClick = {
                        vm.toggleShamelaPageBookmark(bookId, currentPage, displayTitle)
                        Toast.makeText(context, if (isBookmarked) "أُزيلت الصفحة من المحفوظات" else "حُفظت الصفحة في المحفوظات", Toast.LENGTH_SHORT).show()
                    },
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "حفظ الصفحة",
                        tint = c.primary,
                    )
                }
            },
        )

        LinearProgressIndicator(
            progress = { (currentPage.toFloat() / totalPages.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = c.gold,
            trackColor = c.border,
        )

        if (showPageSearch) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SakinahSearchField(
                    value = pageSearchQuery,
                    onValueChange = { pageSearchQuery = it },
                    placeholder = "تصفية فقرات هذه الصفحة...",
                )
            }
        }

        when {
            loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = c.primary)
                    Text("جارٍ جلب الصفحة $currentPage من المكتبة الشاملة...", style = MaterialTheme.typography.bodySmall, color = c.muted)
                }
            }
            error != null -> Box(modifier = Modifier.padding(16.dp)) {
                SakinahEmptyState(
                    title = "تعذر تحميل صفحة الكتاب",
                    subtitle = error ?: "تحقق من اتصال الإنترنت ثم أعد المحاولة.",
                    actionLabel = "إعادة المحاولة",
                    onAction = { reloadNonce++ },
                )
            }
            else -> {
                val loaded = pageContent ?: return
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Reading Surface Quick Switcher
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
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

                    // Main Book Page Surface
                    item {
                        SakinahCard(
                            containerColor = readPalette.pageSurface,
                            borderColor = readPalette.border,
                            contentPadding = PaddingValues(20.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SakinahStatusChip(
                                    label = "صفحة ${currentPage.toSakinahDigits()} / ${totalPages.toSakinahDigits()}",
                                    containerColor = readPalette.goldSoft,
                                    contentColor = readPalette.gold,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val bodyPreview = loaded.paragraphs.joinToString("\n\n").take(1400)
                                            val cited = "«$bodyPreview»\n— [$displayTitle · صفحة $currentPage · المكتبة الشاملة]"
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("صفحة من الشاملة", cited))
                                            Toast.makeText(context, "تم نسخ الصفحة موثّقة بالسند", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ موثق بالسند", tint = readPalette.gold, modifier = Modifier.size(19.dp))
                                    }
                                    IconButton(
                                        onClick = { openTrustedExternalUrl(context, loaded.sourceUrl) },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "فتح الصفحة في المتصفح", tint = readPalette.primary, modifier = Modifier.size(19.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            val bodyPreview = loaded.paragraphs.joinToString("\n\n").take(1400)
                                            val shareText = "$displayTitle — صفحة $currentPage\n\n$bodyPreview\n\n— المصدر (المكتبة الشاملة):\n${loaded.sourceUrl}"
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, "مشاركة الصفحة بالسند"))
                                        },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة الصفحة", tint = readPalette.primary, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            if (loaded.paragraphs.isEmpty()) {
                                Text(
                                    text = "هذه الصفحة فارغة أو غلاف تمهيدي في الطبعة الأصلية. يمكنك الانتقال للصفحة التالية أو فتح فهرس الكتاب من الأعلى.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = readPalette.muted,
                                )
                            } else {
                                val displayedParagraphs = remember(loaded.paragraphs, pageSearchQuery) {
                                    val q = pageSearchQuery.trim()
                                    if (q.isEmpty()) loaded.paragraphs else loaded.paragraphs.filter { it.contains(q, ignoreCase = true) }
                                }
                                if (displayedParagraphs.isEmpty()) {
                                    Text(
                                        text = "لا توجد فقرات تطابق «$pageSearchQuery» في هذه الصفحة.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = readPalette.muted,
                                    )
                                }
                                displayedParagraphs.forEachIndexed { idx, para ->
                                    Text(
                                        text = para,
                                        style = sakinahScriptureTextStyle(
                                            fontSizeSp = settings.fontSizeSp,
                                            lineHeightMultiplier = (settings.lineHeightMultiplier + 0.10f).coerceIn(1.65f, 2.25f),
                                        ),
                                        color = readPalette.ink,
                                        textAlign = TextAlign.Start,
                                    )
                                    if (idx < displayedParagraphs.lastIndex) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Footnotes Card (الحاشية والهوامش)
                    if (loaded.footnotes.isNotEmpty()) {
                        item {
                            SakinahCard(
                                containerColor = readPalette.pageSurface,
                                borderColor = readPalette.border,
                                contentPadding = PaddingValues(16.dp),
                            ) {
                                Text("الحاشية والهوامش", style = MaterialTheme.typography.titleSmall, color = readPalette.gold)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = readPalette.border)
                                loaded.footnotes.forEachIndexed { idx, note ->
                                    Text(
                                        text = note,
                                        style = sakinahScriptureTextStyle(
                                            fontSizeSp = (settings.fontSizeSp - 3f).coerceAtLeast(13f),
                                            lineHeightMultiplier = 1.75f,
                                        ),
                                        color = readPalette.muted,
                                    )
                                    if (idx < loaded.footnotes.lastIndex) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Source Proof Card
                    item {
                        CitationProofCard(
                            source = SourceMeta(
                                label = displayTitle,
                                reference = knownBook?.author?.let { "$it · صفحة $currentPage من $totalPages" } ?: "صفحة $currentPage من $totalPages",
                                url = loaded.sourceUrl,
                                site = "المكتبة الشاملة (shamela.ws)",
                                note = "تُجلب الصفحة عبر اتصال HTTPS مباشر مع shamela.ws (يرى الموقع عنوان IP ورقم الكتاب والصفحة). بطاقة المصدر توثّق الإسناد إلى الرابط الأصلي ولا تغني عن مراجعة الطبعة الورقية.",
                            ),
                        )
                    }
                }

                // Bottom Page Navigation Bar (clears system nav bar & optional Audio Mini-Bar)
                val bottomBarClearance = (LocalSakinahBottomInset.current - 16.dp).coerceAtLeast(0.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = bottomBarClearance),
                    color = c.surface,
                    border = BorderStroke(1.dp, c.border),
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { if (currentPage > 1) currentPage -= 1 },
                            enabled = currentPage > 1,
                            border = BorderStroke(1.dp, c.borderInteractive),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("السابقة", color = if (currentPage > 1) c.foreground else c.muted)
                        }
                        OutlinedButton(
                            onClick = {
                                jumpInput = currentPage.toString()
                                showJumpDialog = true
                            },
                            border = BorderStroke(1.dp, c.primary),
                        ) {
                            Text("ص $currentPage", color = c.primary)
                        }
                        Button(
                            onClick = { if (currentPage < totalPages) currentPage += 1 },
                            enabled = currentPage < totalPages,
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("التالية")
                        }
                    }
                }
            }
        }
    }

    // Table of Contents Modal Bottom Sheet
    if (showTocSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var tocQuery by remember { mutableStateOf("") }
        val tocItems = bookIndex?.toc.orEmpty()
        val filteredToc = remember(tocItems, tocQuery) {
            val q = tocQuery.trim()
            if (q.isEmpty()) tocItems else tocItems.filter { it.title.contains(q, ignoreCase = true) }
        }
        ModalBottomSheet(
            onDismissRequest = { showTocSheet = false },
            sheetState = sheetState,
            containerColor = c.surface,
            contentColor = c.foreground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("فهرس أبواب الكتاب (${tocItems.size})", style = MaterialTheme.typography.titleLarge, color = c.foreground)
                SakinahSearchField(
                    value = tocQuery,
                    onValueChange = { tocQuery = it },
                    placeholder = "ابحث في فهرس الأبواب والفصول...",
                )
                if (filteredToc.isEmpty()) {
                    Text(
                        text = if (tocItems.isEmpty()) "جارٍ تحميل الفهرس أو لا يحتوي هذا الكتاب على فهرس مفصل." else "لا توجد أبواب مطابقة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(filteredToc, key = { "${it.pageNumber}_${it.title}" }) { entry ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (entry.pageNumber == currentPage) c.surfaceTint else c.background,
                                border = BorderStroke(1.dp, c.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPage = entry.pageNumber
                                        showTocSheet = false
                                    },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(entry.title, style = MaterialTheme.typography.bodyMedium, color = c.foreground, modifier = Modifier.weight(1f))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SakinahStatusChip(label = "ص ${entry.pageNumber}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Jump to Page Dialog
    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("الانتقال السريع لصفحة") },
            text = {
                OutlinedTextField(
                    value = jumpInput,
                    onValueChange = { jumpInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("رقم الصفحة (١ - $totalPages)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = c.primary,
                        unfocusedBorderColor = c.borderInteractive,
                        focusedLabelColor = c.primary,
                        unfocusedLabelColor = c.muted,
                        focusedTextColor = c.foreground,
                        unfocusedTextColor = c.foreground,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = jumpInput.toIntOrNull()?.coerceIn(1, totalPages)
                        if (target != null) currentPage = target
                        showJumpDialog = false
                    },
                ) {
                    Text("انتقال", color = c.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("إلغاء")
                }
            },
        )
    }
}
