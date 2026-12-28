package com.app.sakinah.core.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.app.sakinah.core.ui.theme.LocalReducedMotion
import com.app.sakinah.core.ui.theme.SakinahTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object SakinahMotion {
    const val DURATION_FAST = 150
    const val DURATION_STANDARD = 180
    const val DURATION_CALM = 220

    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val NavCurve = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    fun <T> calmTween(durationMs: Int = DURATION_STANDARD, reducedMotion: Boolean = false) =
        tween<T>(durationMillis = if (reducedMotion) 0 else durationMs, easing = EaseOut)

    fun <T> calmSpring() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
    fun <T> beadSpring() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
}

@Composable
fun SakinahRollingNumber(
    value: String,
    suffix: String = "",
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = SakinahTheme.colors.primary,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalReducedMotion.current
    if (reduced) {
        Text(
            text = if (suffix.isBlank()) value else "$value $suffix",
            style = style,
            color = color,
            maxLines = 1,
            modifier = modifier,
        )
        return
    }
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            (slideInVertically(SakinahMotion.calmTween(SakinahMotion.DURATION_STANDARD)) { it / 3 } +
                fadeIn(SakinahMotion.calmTween(SakinahMotion.DURATION_STANDARD)))
                .togetherWith(
                    slideOutVertically(SakinahMotion.calmTween(SakinahMotion.DURATION_FAST)) { -it / 3 } +
                        fadeOut(SakinahMotion.calmTween(SakinahMotion.DURATION_FAST)),
                )
        },
        modifier = modifier,
        label = "sakinahOdometer",
    ) { txt ->
        Text(
            text = if (suffix.isBlank()) txt else "$txt $suffix",
            style = style,
            color = color,
            maxLines = 1,
        )
    }
}

/**
 * Pillars-Inspired Live Solar & Crescent Arc Sky Dome Canvas (60fps).
 * Draws the live celestial trajectory of the sun (daytime) or luminous crescent moon (night)
 * smoothly arching from horizon to horizon.
 */
@Composable
fun LiveSolarArcSkyDome(
    progress: Float,
    isDaytime: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = SakinahTheme.colors
    val reduced = LocalReducedMotion.current
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = SakinahMotion.calmTween(SakinahMotion.DURATION_CALM, reduced),
        label = "solarArcProgress",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp),
    ) {
        val padX = 28.dp.toPx()
        val horizonY = size.height - 16.dp.toPx()
        val arcWidth = size.width - padX * 2f
        val arcRadiusX = arcWidth / 2f
        val arcRadiusY = size.height - 34.dp.toPx()
        val centerX = size.width / 2f

        // Horizon baseline
        drawLine(
            color = c.border.copy(alpha = 0.7f),
            start = Offset(padX * 0.5f, horizonY),
            end = Offset(size.width - padX * 0.5f, horizonY),
            strokeWidth = 1.5f,
        )

        // Dashed full orbital arc
        val fullPath = Path()
        val steps = 40
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val angle = PI * (1.0 - t)
            val x = centerX + cos(angle).toFloat() * arcRadiusX
            val y = horizonY - sin(angle).toFloat() * arcRadiusY
            if (i == 0) fullPath.moveTo(x, y) else fullPath.lineTo(x, y)
        }
        drawPath(
            path = fullPath,
            color = c.muted.copy(alpha = 0.28f),
            style = Stroke(width = 2.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))),
        )

        // Elapsed luminous trajectory arc
        val activeColor = if (isDaytime) c.gold else c.primary
        val activePath = Path()
        val activeSteps = (animProgress * steps).toInt().coerceAtLeast(1)
        for (i in 0..activeSteps) {
            val t = (i.toFloat() / steps).coerceAtMost(animProgress)
            val angle = PI * (1.0 - t)
            val x = centerX + cos(angle).toFloat() * arcRadiusX
            val y = horizonY - sin(angle).toFloat() * arcRadiusY
            if (i == 0) activePath.moveTo(x, y) else activePath.lineTo(x, y)
        }
        drawPath(
            path = activePath,
            color = activeColor,
            style = Stroke(width = 4f, cap = StrokeCap.Round),
        )

        // Current Sun / Crescent Orb position
        val orbAngle = PI * (1.0 - animProgress)
        val orbX = centerX + cos(orbAngle).toFloat() * arcRadiusX
        val orbY = horizonY - sin(orbAngle).toFloat() * arcRadiusY
        val orbCenter = Offset(orbX, orbY)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(activeColor.copy(alpha = 0.45f), Color.Transparent),
                center = orbCenter,
                radius = 28.dp.toPx(),
            ),
            radius = 28.dp.toPx(),
            center = orbCenter,
        )
        drawCircle(color = activeColor, radius = 9.dp.toPx(), center = orbCenter)
        if (!isDaytime) {
            // Subtle crescent cutout for night sky
            drawCircle(
                color = c.surface,
                radius = 7.dp.toPx(),
                center = Offset(orbX - 4.dp.toPx(), orbY - 2.dp.toPx()),
            )
        } else {
            drawCircle(
                color = Color.White.copy(alpha = 0.5f),
                radius = 3.5.dp.toPx(),
                center = Offset(orbX - 2.dp.toPx(), orbY - 2.dp.toPx()),
            )
        }
    }
}

/**
 * Physical 3D-Feel Gliding Beaded Tasbih Strip (60fps Canvas):
 * Each count smoothly slides a polished emerald/amber bead across the cord with spring physics!
 */
@Composable
fun PhysicalBeadedTasbihCanvas(
    count: Int,
    target: Int,
    modifier: Modifier = Modifier,
) {
    val c = SakinahTheme.colors
    val animatedStep by animateFloatAsState(
        targetValue = count.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "tasbihBeadSlide",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp),
    ) {
        val cy = size.height / 2f
        val cordStart = 12.dp.toPx()
        val cordEnd = size.width - 12.dp.toPx()

        // Woven silk cord
        drawLine(
            color = c.gold.copy(alpha = 0.5f),
            start = Offset(cordStart, cy),
            end = Offset(cordEnd, cy),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round,
        )

        val visibleBeads = 9
        val spacing = (cordEnd - cordStart) / (visibleBeads - 1)
        val frac = animatedStep - kotlin.math.floor(animatedStep)

        for (i in 0 until visibleBeads) {
            val shifted = i - frac
            val bx = cordStart + shifted * spacing
            if (bx < cordStart - 16f || bx > cordEnd + 16f) continue

            val distFromCenter = kotlin.math.abs(bx - size.width / 2f) / (size.width / 2f)
            val isHero = distFromCenter < 0.18f
            val beadR = (if (isHero) 17.dp.toPx() else 12.dp.toPx()) * (1f - distFromCenter * 0.22f)
            val beadColor = if (isHero) c.gold else c.primary

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), beadColor, beadColor.copy(alpha = 0.65f)),
                    center = Offset(bx - beadR * 0.28f, cy - beadR * 0.28f),
                    radius = beadR * 1.35f,
                ),
                radius = beadR,
                center = Offset(bx, cy),
            )
            if (isHero) {
                drawCircle(
                    color = c.gold.copy(alpha = 0.35f),
                    radius = beadR * 1.38f,
                    center = Offset(bx, cy),
                    style = Stroke(width = 2f),
                )
            }
        }
    }
}
