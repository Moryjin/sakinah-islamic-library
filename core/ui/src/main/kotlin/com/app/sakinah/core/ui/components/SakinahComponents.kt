package com.app.sakinah.core.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.sakinah.core.model.BookMeta
import com.app.sakinah.core.model.HadithMeta
import com.app.sakinah.core.model.QiraatMeta
import com.app.sakinah.core.model.ReminderMeta
import com.app.sakinah.core.model.SakinahThemeMode
import com.app.sakinah.core.model.SourceMeta
import com.app.sakinah.core.model.TafsirMeta
import com.app.sakinah.core.model.formatDurationMs
import com.app.sakinah.core.security.SakinahSecurityPolicy
import com.app.sakinah.core.ui.theme.SakinahAppTheme
import com.app.sakinah.core.ui.theme.SakinahTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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

/**
 * Pure Jetpack Compose vector canvas rendering delicate 8-point Islamic geometric star rosettes
 * (Rub el Hizb) in translucent antique gold — zero heavy raster assets, silky 60fps.
 */
@Composable
fun IslamicGeometricBackdrop(
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFFFFE0A3).copy(alpha = 0.14f),
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = 110f
        val radius = 38f
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step + if (r % 2 == 1) step * 0.5f else 0f
                val cy = r * step
                val sq1 = Path()
                val sq2 = Path()
                for (i in 0..3) {
                    val a1 = (i * 90.0) * PI / 180.0
                    val a2 = (i * 90.0 + 45.0) * PI / 180.0
                    val x1 = cx + (radius * cos(a1)).toFloat()
                    val y1 = cy + (radius * sin(a1)).toFloat()
                    val x2 = cx + (radius * cos(a2)).toFloat()
                    val y2 = cy + (radius * sin(a2)).toFloat()
                    if (i == 0) {
                        sq1.moveTo(x1, y1)
                        sq2.moveTo(x2, y2)
                    } else {
                        sq1.lineTo(x1, y1)
                        sq2.lineTo(x2, y2)
                    }
                }
                sq1.close()
                sq2.close()
                drawPath(sq1, color = lineColor, style = Stroke(width = 1.2f))
                drawPath(sq2, color = lineColor, style = Stroke(width = 1.2f))
                drawCircle(
                    color = lineColor,
                    radius = radius * 0.36f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1f),
                )
            }
        }
    }
}

/**
 * Ambient multi-layered Liquid Glass studio orbs (subtle 60fps static vector gradient — zero GPU drain)
 * providing visible optical refraction depth behind translucent Liquid Glass Dark & Light cards.
 */
@Composable
fun SakinahLiquidBackdrop(modifier: Modifier = Modifier) {
    val c = SakinahTheme.colors
    if (!c.isLiquidGlass) return
    Canvas(modifier = modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c.orbPrimary, Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.10f),
                radius = size.width * 0.72f,
            ),
            radius = size.width * 0.72f,
            center = Offset(size.width * 0.85f, size.height * 0.10f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c.orbGold, Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.42f),
                radius = size.width * 0.65f,
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.15f, size.height * 0.42f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c.orbPrimary.copy(alpha = c.orbPrimary.alpha * 0.75f), Color.Transparent),
                center = Offset(size.width * 0.75f, size.height * 0.86f),
                radius = size.width * 0.62f,
            ),
            radius = size.width * 0.62f,
            center = Offset(size.width * 0.75f, size.height * 0.86f),
        )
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
    val c = SakinahTheme.colors
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.978f else 1f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f),
        label = "sakinahCardPress",
    )
    val strokeBorder = if (c.isLiquidGlass) {
        BorderStroke(
            width = 1.1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(c.glassRimTop, borderColor, c.glassRimBottom),
            ),
        )
    } else {
        BorderStroke(1.dp, borderColor)
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(interactionSource = interactionSource, indication = null) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = strokeBorder,
        shadowElevation = if (c.isLiquidGlass) 6.dp else 0.dp,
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
                border = BorderStroke(1.dp, c.borderInteractive),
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
        shape = RoundedCornerShape(18.dp),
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
            unfocusedBorderColor = c.borderInteractive,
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
            val publisher = book.publisher
            if (!publisher.isNullOrBlank()) {
                ProofRow(label = "الناشر", value = publisher)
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
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.primary)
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
fun SakinahTabletNavigationRail(
    currentRoute: String,
    onSelect: (SakinahMainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = SakinahTheme.colors
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(86.dp),
        color = if (c.isLiquidGlass) c.surface.copy(alpha = 0.88f) else c.surface,
        border = if (c.isLiquidGlass) {
            BorderStroke(1.dp, Brush.verticalGradient(listOf(c.glassRimTop, c.glassRimBottom)))
        } else {
            BorderStroke(1.dp, c.border)
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SakinahMainTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.93f else if (selected) 1.06f else 1f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 440f),
                    label = "railTabScale",
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) c.primary.copy(alpha = 0.18f) else Color.Transparent,
                    animationSpec = tween(190),
                    label = "railTabBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) c.primary else c.muted,
                    animationSpec = tween(190),
                    label = "railTabFg",
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(pillBg)
                        .clickable(interactionSource = interactionSource, indication = null) {
                            if (!selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(tab)
                        }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(tab.icon, contentDescription = tab.label, tint = fg, modifier = Modifier.size(22.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun SakinahFloatingBottomBar(
    currentRoute: String,
    onSelect: (SakinahMainTab) -> Unit,
) {
    val c = SakinahTheme.colors
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = if (c.isLiquidGlass) c.surface.copy(alpha = 0.90f) else c.surface.copy(alpha = 0.96f),
            border = if (c.isLiquidGlass) {
                BorderStroke(1.2.dp, Brush.verticalGradient(listOf(c.glassRimTop, c.glassRimBottom)))
            } else {
                BorderStroke(1.dp, c.primary.copy(alpha = 0.22f))
            },
            shadowElevation = if (c.isLiquidGlass) 16.dp else 10.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SakinahMainTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) c.primary.copy(alpha = 0.15f) else Color.Transparent,
                        animationSpec = tween(180, easing = SakinahMotion.EaseOut),
                        label = "sakinahTabBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) c.primary else c.muted,
                        animationSpec = tween(180, easing = SakinahMotion.EaseOut),
                        label = "sakinahTabFg",
                    )
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed) 0.94f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        label = "sakinahTabPress",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "sakinahTabIcon",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillBg)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                if (!selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(tab)
                            }
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = fg,
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                                .size(22.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = fg,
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
    sleepRemainingSec: Int?,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = SakinahTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onExpand),
        shape = RoundedCornerShape(20.dp),
        color = c.surfaceElevated,
        border = BorderStroke(1.dp, c.primary.copy(alpha = 0.42f)),
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(shape = CircleShape, color = c.primary.copy(alpha = 0.18f), modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = c.primary, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (sleepRemainingSec != null) {
                            SakinahStatusChip(
                                label = "مؤقت ${formatDurationMs(sleepRemainingSec * 1000L)}",
                                containerColor = c.goldSoft,
                                contentColor = c.gold,
                            )
                        }
                    }
                    Text(
                        text = if (isBuffering) "جارٍ التحميل · يعمل بالخلفية..." else "$reciter · يعمل بالخلفية",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(Icons.Rounded.ExpandLess, contentDescription = "توسيع المشغّل", tint = c.muted, modifier = Modifier.size(20.dp))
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SakinahAudioPlayerSheet(
    title: String,
    reciter: String,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isLocalOffline: Boolean,
    positionMs: Long,
    durationMs: Long,
    playbackSpeed: Float,
    repeatOne: Boolean,
    sleepRemainingSec: Int?,
    error: String?,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleRepeatOne: () -> Unit,
    onSelectSleepMinutes: (Int?) -> Unit,
    onStop: () -> Unit,
) {
    val c = SakinahTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface,
        contentColor = c.foreground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(shape = RoundedCornerShape(16.dp), color = c.surfaceTint, modifier = Modifier.size(54.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = c.primary, modifier = Modifier.size(28.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = c.foreground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(reciter, style = MaterialTheme.typography.bodySmall, color = c.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    SakinahStatusChip(
                        label = if (isLocalOffline) "تشغيل محلي بالخلفية · دون إنترنت" else "تشغيل بالخلفية والتحكم من شاشة القفل",
                        containerColor = c.goldSoft,
                        contentColor = c.gold,
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                Text(error, style = MaterialTheme.typography.bodySmall, color = c.error)
            }

            // Progress Scrubber
            Column {
                val safeDuration = durationMs.coerceAtLeast(1L)
                Slider(
                    value = positionMs.coerceIn(0L, safeDuration).toFloat() / safeDuration.toFloat(),
                    onValueChange = { ratio -> onSeekTo((ratio * safeDuration).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = c.primary, activeTrackColor = c.primary),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(formatDurationMs(positionMs), style = MaterialTheme.typography.labelSmall, color = c.muted)
                    Text(
                        text = if (isBuffering) "جارٍ التحميل..." else formatDurationMs(durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.muted,
                    )
                }
            }

            // Primary Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onToggleRepeatOne) {
                    Icon(
                        imageVector = if (repeatOne) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "تكرار التلاوة للحفظ",
                        tint = if (repeatOne) c.primary else c.muted,
                    )
                }
                IconButton(onClick = { onSeekBy(-10_000L) }) {
                    Icon(Icons.Rounded.Replay10, contentDescription = "رجوع ١٠ ثوانٍ", tint = c.foreground, modifier = Modifier.size(30.dp))
                }
                Surface(
                    shape = CircleShape,
                    color = c.primary,
                    modifier = Modifier.size(64.dp),
                ) {
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                            tint = c.onPrimary,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
                IconButton(onClick = { onSeekBy(10_000L) }) {
                    Icon(Icons.Rounded.Forward10, contentDescription = "تقديم ١٠ ثوانٍ", tint = c.foreground, modifier = Modifier.size(30.dp))
                }
                IconButton(onClick = { onStop(); onDismiss() }) {
                    Icon(Icons.Rounded.Close, contentDescription = "إيقاف كامل", tint = c.error)
                }
            }

            HorizontalDivider(color = c.border)

            // Playback Speed Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                Text("السرعة:", style = MaterialTheme.typography.labelMedium, color = c.foreground)
                listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { sp ->
                    val active = kotlin.math.abs(playbackSpeed - sp) < 0.05f
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) c.primary else c.surfaceElevated,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectSpeed(sp) },
                    ) {
                        Text(
                            text = "${sp}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) c.onPrimary else c.foreground,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Sleep Timer Pills
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (sleepRemainingSec != null) {
                            "مؤقت النوم يعمل: ${formatDurationMs(sleepRemainingSec * 1000L)}"
                        } else {
                            "مؤقت النوم التلقائي (يوقف التلاوة بهدوء):"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = c.foreground,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "إيقاف", 15 to "١٥ د", 30 to "٣٠ د", 45 to "٤٥ د", 60 to "٦٠ د").forEach { (mins, label) ->
                        val active = (mins == null && sleepRemainingSec == null)
                        OutlinedButton(
                            onClick = { onSelectSleepMinutes(mins) },
                            border = BorderStroke(1.dp, if (active) c.primary else c.borderInteractive),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) c.primary else c.foreground)
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = c.surfaceTint, contentColor = c.primary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("تصغير والاستمرار بالاستماع في الخلفية")
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SakinahPhase0ComponentPreviewContent(themeMode: SakinahThemeMode) {
    SakinahAppTheme(themeMode = themeMode) {
        val c = SakinahTheme.colors
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SakinahSearchField(
                value = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                onValueChange = {},
                placeholder = "ابحث في السور والأحاديث والكتب الموثّقة...",
            )
            SakinahStatusChip(
                label = "توثيق المصدر · صحيح البخاري",
                containerColor = c.goldSoft,
                contentColor = c.gold,
            )
            CitationProofCard(
                source = SourceMeta(
                    label = "صحيح البخاري — كتاب بدء الوحي",
                    reference = "باب كَيْفَ كَانَ بَدْءُ الْوَحْيِ إِلَى رَسُولِ اللَّهِ ﷺ · حديث ١",
                    url = "https://sunnah.com/bukhari:1",
                    site = "نصوص الأسانيد (Sunnah.com)",
                    note = "بطاقة التوثيق تثبت نسبة النص إلى مصدره الرقمي المعتمد.",
                ),
            )
            SakinahFloatingBottomBar(
                currentRoute = SakinahMainTab.QURAN.route,
                onSelect = {},
            )
        }
    }
}

@Preview(name = "رقّ — نهاري", showBackground = true, locale = "ar")
@Composable
private fun PreviewSakinahCoreLight() {
    SakinahPhase0ComponentPreviewContent(SakinahThemeMode.LIGHT)
}

@Preview(name = "محراب — داكن", showBackground = true, locale = "ar")
@Composable
private fun PreviewSakinahCoreDark() {
    SakinahPhase0ComponentPreviewContent(SakinahThemeMode.DARK)
}

@Preview(name = "AMOLED", showBackground = true, locale = "ar")
@Composable
private fun PreviewSakinahCoreAmoled() {
    SakinahPhase0ComponentPreviewContent(SakinahThemeMode.AMOLED)
}

@Preview(name = "رقّ — خط 200%", showBackground = true, locale = "ar", fontScale = 2.0f)
@Composable
private fun PreviewSakinahCoreLargeFont() {
    SakinahPhase0ComponentPreviewContent(SakinahThemeMode.LIGHT)
}
