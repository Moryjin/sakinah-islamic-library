package com.app.sakinah.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.model.DownloadPackId
import com.app.sakinah.core.model.HadithBookSummary
import com.app.sakinah.core.model.HadithSection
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
import com.app.sakinah.core.ui.theme.SakinahTheme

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
    var reloadNonce by remember { mutableIntStateOf(0) }
    val savedDownloads by vm.savedDownloads.collectAsState()
    val hasOfflineQuran = savedDownloads.any { it.key == DownloadPackId.QURAN_UTHMANI.key }

    LaunchedEffect(reloadNonce) {
        loading = true
        error = null
        vm.onlineRepo.getQuranSurahs()
            .onSuccess { surahs = it; loading = false }
            .onFailure { error = it.message ?: "تعذر تحميل فهرس السور"; loading = false }
    }

    val filtered = remember(surahs, query) {
        val q = query.trim()
        if (q.isEmpty()) surahs
        else surahs.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.englishName.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "المصحف الشريف",
            subtitle = if (hasOfflineQuran) "١١٤ سورة · متاح دون إنترنت" else "١١٤ سورة · الرسم العثماني (AlQuran Cloud)",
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
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                            SakinahStatusChip(label = "قراءة")
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(84.dp)) }
            }
        }
    }
}

@Composable
fun QuranSurahScreen(
    surahNumber: Int,
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    var surah by remember { mutableStateOf<QuranSurah?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    val isBookmarked = bookmarks.any { it.id == "surah-$surahNumber" }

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
            subtitle = surah?.let { "${it.numberOfAyahs} آية · الرسم العثماني" },
            onBack = onBack,
            actions = {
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (loaded.number != 1 && loaded.number != 9) {
                        item {
                            SakinahCard(
                                containerColor = c.goldSoft,
                                borderColor = c.gold.copy(alpha = 0.4f),
                                contentPadding = PaddingValues(14.dp),
                            ) {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = c.foreground,
                                    )
                                }
                            }
                        }
                    }

                    items(loaded.ayahs, key = { it.numberInSurah }) { ayah ->
                        SakinahCard(contentPadding = PaddingValues(16.dp)) {
                            Text(
                                text = "${ayah.text} ﴿${ayah.numberInSurah}﴾",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = (settings.fontSizeSp + 2f).sp,
                                    lineHeight = ((settings.fontSizeSp + 2f) * settings.lineHeightMultiplier).sp,
                                ),
                                color = c.foreground,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "الجزء ${ayah.juz} · الصفحة ${ayah.page}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.muted,
                            )
                        }
                    }

                    item {
                        CitationProofCard(
                            source = SourceMeta(
                                label = "القرآن الكريم — الرسم العثماني (مصحف المدينة)",
                                reference = "${loaded.name} (${loaded.numberOfAyahs} آية)",
                                url = "https://quran.ksu.edu.sa/index.php?l=ar#aya=${loaded.number}_1",
                                site = "جامعة الملك سعود / AlQuran Cloud",
                                note = "النص القرآني محفوظ كما ورد من المصدر دون أي تعديل، ورابط التفسير المعتمد يفتح مصحف جامعة الملك سعود.",
                            ),
                        )
                    }

                    item {
                        OutlinedButton(
                            onClick = { openTrustedExternalUrl(context, "https://quran.ksu.edu.sa/index.php?l=ar#aya=${loaded.number}_1") },
                            border = BorderStroke(1.dp, c.primary),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح التفسير المعتمد (ابن كثير والطبري والسعدي)", color = c.primary)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(84.dp)) }
                }
            }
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
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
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
                item { Spacer(modifier = Modifier.height(84.dp)) }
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(loaded.hadiths, key = { "${it.number}_${it.chapterNumber}" }) { h ->
                        SakinahCard(contentPadding = PaddingValues(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                SakinahStatusChip(label = "حديث رقم ${h.number}")
                                SakinahStatusChip(
                                    label = if (isBukhari) "صحيح البخاري" else "صحيح مسلم",
                                    containerColor = c.goldSoft,
                                    contentColor = c.gold,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = h.text,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = settings.fontSizeSp.sp,
                                    lineHeight = (settings.fontSizeSp * settings.lineHeightMultiplier).sp,
                                ),
                                color = c.foreground,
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
                    item { Spacer(modifier = Modifier.height(84.dp)) }
                }
            }
        }
    }
}
