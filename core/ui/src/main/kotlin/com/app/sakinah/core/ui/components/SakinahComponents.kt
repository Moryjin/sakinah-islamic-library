package com.app.sakinah.core.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.app.sakinah.core.model.BookMeta
import com.app.sakinah.core.model.HadithMeta
import com.app.sakinah.core.model.QiraatMeta
import com.app.sakinah.core.model.ReminderMeta
import com.app.sakinah.core.model.SourceMeta
import com.app.sakinah.core.model.TafsirMeta
import com.app.sakinah.core.security.SakinahSecurityPolicy
import com.app.sakinah.core.ui.theme.SakinahTheme

fun openTrustedExternalUrl(context: Context, rawUrl: String) {
    val safe = SakinahSecurityPolicy.trustedUrlOrNull(rawUrl)
    if (safe == null) {
        Toast.makeText(context, "الرابط خارج قائمة مصادر سَكينة الموثوقة", Toast.LENGTH_SHORT).show()
        return
    }
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safe)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "تعذر فتح الرابط في المتصفح", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun SakinahCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SakinahTheme.colors.surface,
    borderColor: Color = SakinahTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SakinahTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    val c = SakinahTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Surface(
                shape = CircleShape,
                color = c.surface,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.size(44.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = c.foreground,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = c.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        actions()
    }
}

@Composable
fun SakinahStatusChip(
    label: String,
    containerColor: Color = SakinahTheme.colors.surfaceTint,
    contentColor: Color = SakinahTheme.colors.primary,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SakinahSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val c = SakinahTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = c.muted) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = c.primary) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = c.muted)
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.primary,
            unfocusedBorderColor = c.border,
            focusedContainerColor = c.surface,
            unfocusedContainerColor = c.surface,
            focusedTextColor = c.foreground,
            unfocusedTextColor = c.foreground,
        ),
    )
}

@Composable
fun SakinahEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = SakinahTheme.colors
    SakinahCard(
        containerColor = c.surface,
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = c.foreground)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = c.muted)
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(onClick = onAction, border = BorderStroke(1.dp, c.primary)) {
                    Text(actionLabel, color = c.primary)
                }
            }
        }
    }
}

/**
 * Mandatory Source Proof Card — enforces Sakinah's foundational contract "لا سند، لا نص".
 */
@Composable
fun CitationProofCard(
    source: SourceMeta,
    hadith: HadithMeta? = null,
    tafsir: TafsirMeta? = null,
    book: BookMeta? = null,
    qiraat: QiraatMeta? = null,
    reminder: ReminderMeta? = null,
    modifier: Modifier = Modifier,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current

    SakinahCard(
        modifier = modifier,
        containerColor = c.surfaceTint.copy(alpha = if (c.isDark) 0.55f else 0.72f),
        borderColor = c.primary.copy(alpha = 0.35f),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "بطاقة التوثيق والمصدر · لا سند، لا نص",
                style = MaterialTheme.typography.titleSmall,
                color = c.primary,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        ProofRow(label = "المصدر", value = source.label)
        ProofRow(label = "المرجع", value = source.reference)
        ProofRow(label = "المنصة", value = source.site)
        if (source.note.isNotBlank()) {
            ProofRow(label = "ملاحظة التوثيق", value = source.note)
        }

        if (hadith != null) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = c.border)
            ProofRow(label = "الكتاب", value = hadith.sourceBook)
            ProofRow(label = "الباب", value = hadith.chapter)
            ProofRow(label = "رقم الحديث", value = hadith.number)
            ProofRow(label = "الراوي", value = hadith.narrator)
            ProofRow(label = "الإسناد", value = hadith.isnad)
            ProofRow(label = "الحكم", value = "${hadith.grade} — ${hadith.grader}")
            ProofRow(label = "التخريج", value = hadith.takhrij)
        }

        if (tafsir != null) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = c.border)
            ProofRow(label = "التفسير", value = tafsir.tafsirName)
            ProofRow(label = "المؤلف", value = tafsir.scholar)
            ProofRow(label = "نطاق الآيات", value = tafsir.ayahRange)
        }

        if (book != null) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = c.border)
            ProofRow(label = "المؤلف", value = book.author)
            ProofRow(label = "الطبعة", value = book.edition)
            if (!book.publisher.isNullOrBlank()) {
                ProofRow(label = "الناشر", value = book.publisher!!)
            }
            ProofRow(label = "الموضع", value = book.location)
        }

        if (qiraat != null) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = c.border)
            ProofRow(label = "القارئ والرواية", value = "${qiraat.qari} — ${qiraat.riwayah}")
            ProofRow(label = "الطريق", value = qiraat.tariq)
            ProofRow(label = "الموضع", value = qiraat.locus)
        }

        if (reminder != null) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = c.border)
            ProofRow(label = "الوقت المقترح", value = "${reminder.suggestedTime} · التكرار: ${reminder.repetitions}")
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { openTrustedExternalUrl(context, source.url) },
                border = BorderStroke(1.dp, c.primary),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("فتح المصدر الموثّق", color = c.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (hadith != null) {
                OutlinedButton(
                    onClick = { openTrustedExternalUrl(context, hadith.verifierUrl) },
                    border = BorderStroke(1.dp, c.gold),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("التحقق بالدرر", color = c.gold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            } else if (tafsir != null) {
                OutlinedButton(
                    onClick = { openTrustedExternalUrl(context, tafsir.tafsirUrl) },
                    border = BorderStroke(1.dp, c.gold),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("صفحة التفسير", color = c.gold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ProofRow(label: String, value: String) {
    val c = SakinahTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = c.primary,
            modifier = Modifier.width(86.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = c.foreground,
            modifier = Modifier.weight(1f),
        )
    }
}

enum class SakinahMainTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME("home", "الرئيسية", Icons.Rounded.Home),
    LIBRARY("library", "المكتبة", Icons.Rounded.LocalLibrary),
    QURAN("quran", "القرآن", Icons.AutoMirrored.Rounded.MenuBook),
    ADHKAR("adhkar", "الأذكار", Icons.Rounded.AutoAwesome),
    MORE("more", "المزيد", Icons.Rounded.MoreHoriz),
}

@Composable
fun SakinahFloatingBottomBar(
    currentRoute: String,
    onSelect: (SakinahMainTab) -> Unit,
) {
    val c = SakinahTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = c.surface,
            border = BorderStroke(1.dp, c.border),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SakinahMainTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) c.surfaceTint else Color.Transparent)
                            .clickable { onSelect(tab) }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) c.primary else c.muted,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) c.primary else c.muted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SakinahAudioMiniBar(
    title: String,
    reciter: String,
    isPlaying: Boolean,
    isBuffering: Boolean,
    progress: Float,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = SakinahTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = c.surfaceElevated,
        border = BorderStroke(1.dp, c.primary.copy(alpha = 0.4f)),
        shadowElevation = 4.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(shape = CircleShape, color = c.primary.copy(alpha = 0.16f), modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = c.primary, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = c.foreground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (isBuffering) "جارٍ التحميل..." else reciter,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                        tint = c.primary,
                    )
                }
                IconButton(onClick = onStop) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق المشغل", tint = c.muted)
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = c.primary,
                trackColor = c.border,
            )
        }
    }
}
