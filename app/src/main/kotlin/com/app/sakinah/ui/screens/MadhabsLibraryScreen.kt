package com.app.sakinah.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.data.ShamelaHtmlParser
import com.app.sakinah.core.model.MadhabBookEntry
import com.app.sakinah.core.model.MadhabSchool
import com.app.sakinah.core.model.VERIFIED_MADHAB_BOOKS
import com.app.sakinah.core.ui.components.SakinahCard
import com.app.sakinah.core.ui.components.SakinahEmptyState
import com.app.sakinah.core.ui.components.SakinahSearchField
import com.app.sakinah.core.ui.components.SakinahStatusChip
import com.app.sakinah.core.ui.components.SakinahTopBar
import com.app.sakinah.core.ui.components.openTrustedExternalUrl
import com.app.sakinah.core.ui.theme.LocalSakinahBottomInset
import com.app.sakinah.core.ui.theme.SakinahTheme
import com.app.sakinah.core.ui.theme.parseSectionColor

@Composable
fun MadhabsLibraryScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
    onOpenShamelaBook: (Int) -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val bookmarks by vm.bookmarks.collectAsState()
    var selectedSchool by remember { mutableStateOf<MadhabSchool?>(null) }
    var query by remember { mutableStateOf("") }

    val filteredBooks = remember(selectedSchool, query) {
        val q = query.trim()
        VERIFIED_MADHAB_BOOKS.filter { book ->
            val schoolMatch = selectedSchool == null || book.school == selectedSchool
            val queryMatch = q.isEmpty() ||
                book.title.contains(q, ignoreCase = true) ||
                book.author.contains(q, ignoreCase = true) ||
                book.description.contains(q, ignoreCase = true) ||
                book.level.contains(q, ignoreCase = true) ||
                book.school.title.contains(q, ignoreCase = true) ||
                book.school.shortTitle.contains(q, ignoreCase = true)
            schoolMatch && queryMatch
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "المذاهب الأربعة والعقيدة الأثرية",
            subtitle = "٤٩ مرجعاً (٤٨ كتاباً من shamela.ws داخل التطبيق + ١ من binbaz.org.sa)",
            onBack = onBack,
        )

        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            SakinahSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "ابحث عن كتاب، مؤلف، مذهب (المغني، المدونة، الأم، بدائع...)...",
            )
        }

        // School Filter Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                val allActive = selectedSchool == null
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (allActive) c.primary else c.surface,
                    border = BorderStroke(1.dp, if (allActive) c.primary else c.borderInteractive),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedSchool = null },
                ) {
                    Text(
                        text = "الكل (${VERIFIED_MADHAB_BOOKS.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (allActive) c.onPrimary else c.foreground,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            items(MadhabSchool.entries, key = { it.id }) { school ->
                val active = selectedSchool == school
                val count = remember(school) { VERIFIED_MADHAB_BOOKS.count { it.school == school } }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) c.primary else c.surface,
                    border = BorderStroke(1.dp, if (active) c.primary else c.borderInteractive),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedSchool = school },
                ) {
                    Text(
                        text = "${school.shortTitle} ($count)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) c.onPrimary else c.foreground,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        val bottomInset = LocalSakinahBottomInset.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Selected School Profile Banner
            val activeSchool = selectedSchool
            if (activeSchool != null) {
                item {
                    val accent = parseSectionColor(activeSchool.colorHex, c.primary)
                    SakinahCard(
                        containerColor = c.surfaceTint.copy(alpha = 0.6f),
                        borderColor = accent.copy(alpha = 0.45f),
                    ) {
                        Text(activeSchool.title, style = MaterialTheme.typography.titleLarge, color = c.primary)
                        Text(activeSchool.imam, style = MaterialTheme.typography.titleSmall, color = c.gold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(activeSchool.summary, style = MaterialTheme.typography.bodySmall, color = c.foreground)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { openTrustedExternalUrl(context, activeSchool.categoryUrl) },
                            border = BorderStroke(1.dp, c.primary),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = c.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تصفّح كامل قسم ${activeSchool.title} في المكتبة الشاملة", color = c.primary)
                        }
                    }
                }
            } else {
                item {
                    SakinahCard(containerColor = c.surfaceTint.copy(alpha = 0.48f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = c.primary)
                            Text("فهرس موثّق لأمهات كتب الفقه والاعتقاد", style = MaterialTheme.typography.titleSmall, color = c.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "يشمل ٤٨ كتاباً من المكتبة الشاملة (shamela.ws) قابلة للقراءة داخل التطبيق (الحنفية ٩، المالكية ٩، الشافعية ١٠، الحنبلية ١٠، العقيدة الأثرية ومنهج السلف ١٠) + مرجع واحد خارجي لفتاوى الشيخ ابن باز (binbaz.org.sa). القراءة الداخلية تتصل مباشرة بـ shamela.ws.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.foreground,
                        )
                    }
                }
            }

            if (filteredBooks.isEmpty()) {
                item {
                    SakinahEmptyState(
                        title = "لا توجد كتب مطابقة للبحث",
                        subtitle = "جرّب البحث باسم كتاب آخر أو اختر «الكل» لعرض جميع المراجع الموثّقة (${VERIFIED_MADHAB_BOOKS.size}).",
                    )
                }
            } else {
                items(filteredBooks, key = { it.id }) { book ->
                    val isSaved = bookmarks.any { it.id == "madhab-${book.id}" }
                    val shamelaId = remember(book.sourceUrl) { ShamelaHtmlParser.extractBookId(book.sourceUrl) }
                    MadhabBookCard(
                        book = book,
                        isSaved = isSaved,
                        canReadInApp = shamelaId != null,
                        onPrimaryRead = {
                            if (shamelaId != null) onOpenShamelaBook(shamelaId)
                            else openTrustedExternalUrl(context, book.sourceUrl)
                        },
                        onOpenExternal = { openTrustedExternalUrl(context, book.sourceUrl) },
                        onToggleBookmark = { vm.toggleMadhabBookBookmark(book) },
                        onShare = {
                            val shareText = "${book.title}\nالمؤلف: ${book.author}\nالقسم: ${book.school.title} (${book.level})\n\n${book.description}\n\n— المصدر الموثّق (${book.sourceSite}):\n${book.sourceUrl}"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "مشاركة الكتاب الموثّق"))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MadhabBookCard(
    book: MadhabBookEntry,
    isSaved: Boolean,
    canReadInApp: Boolean,
    onPrimaryRead: () -> Unit,
    onOpenExternal: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
) {
    val c = SakinahTheme.colors
    val accent = parseSectionColor(book.school.colorHex, c.primary)

    SakinahCard(
        borderColor = accent.copy(alpha = 0.35f),
        onClick = onPrimaryRead,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SakinahStatusChip(
                    label = book.school.shortTitle,
                    containerColor = accent.copy(alpha = 0.16f),
                    contentColor = if (c.isDark) c.primary else accent,
                )
                SakinahStatusChip(
                    label = book.level,
                    containerColor = c.goldSoft,
                    contentColor = c.gold,
                )
            }
            Row {
                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "حفظ الكتاب",
                        tint = c.primary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = c.muted, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(book.title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
        Text(book.author, style = MaterialTheme.typography.bodySmall, color = c.primary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(book.description, style = MaterialTheme.typography.bodySmall, color = c.muted)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onPrimaryRead,
                colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(if (canReadInApp) "قراءة صفحات الكتاب داخل التطبيق" else "فتح في ${book.sourceSite}")
            }
            if (canReadInApp) {
                OutlinedButton(
                    onClick = onOpenExternal,
                    border = BorderStroke(1.dp, c.borderInteractive),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "فتح بالموقع", tint = c.primary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
