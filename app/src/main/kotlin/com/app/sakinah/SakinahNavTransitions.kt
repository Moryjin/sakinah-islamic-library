package com.app.sakinah

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry
import com.app.sakinah.core.ui.components.SakinahMotion

internal object SakinahNavTransitions {
    fun AnimatedContentTransitionScope<NavBackStackEntry>.enterTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): EnterTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeIn(tween(160, easing = SakinahMotion.EaseOut)) +
                scaleIn(initialScale = 0.985f, animationSpec = tween(160, easing = SakinahMotion.EaseOut))
        }
        if (to in modalRoutes) {
            return slideInVertically(
                animationSpec = tween(260, easing = SakinahMotion.NavCurve),
                initialOffsetY = { (it * 0.08f).toInt() },
            ) + fadeIn(tween(190, easing = SakinahMotion.EaseOut))
        }
        val sign = if (isRtl) -1 else 1
        return slideInHorizontally(
            animationSpec = tween(280, easing = SakinahMotion.NavCurve),
            initialOffsetX = { (it * 0.24f * sign).toInt() },
        ) + fadeIn(tween(200, easing = SakinahMotion.EaseOut))
    }

    fun AnimatedContentTransitionScope<NavBackStackEntry>.exitTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): ExitTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeOut(tween(120, easing = SakinahMotion.EaseOut))
        }
        if (to in modalRoutes) {
            return scaleOut(targetScale = 0.97f, animationSpec = tween(220, easing = SakinahMotion.NavCurve)) +
                fadeOut(tween(170, easing = SakinahMotion.EaseOut))
        }
        val sign = if (isRtl) 1 else -1
        return slideOutHorizontally(
            animationSpec = tween(240, easing = SakinahMotion.NavCurve),
            targetOffsetX = { (it * 0.12f * sign).toInt() },
        ) + scaleOut(targetScale = 0.97f, animationSpec = tween(240, easing = SakinahMotion.NavCurve)) +
            fadeOut(tween(180, easing = SakinahMotion.EaseOut))
    }

    fun AnimatedContentTransitionScope<NavBackStackEntry>.popEnterTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): EnterTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeIn(tween(160, easing = SakinahMotion.EaseOut))
        }
        if (from in modalRoutes) {
            return scaleIn(initialScale = 0.97f, animationSpec = tween(220, easing = SakinahMotion.NavCurve)) +
                fadeIn(tween(180, easing = SakinahMotion.EaseOut))
        }
        val sign = if (isRtl) 1 else -1
        return slideInHorizontally(
            animationSpec = tween(240, easing = SakinahMotion.NavCurve),
            initialOffsetX = { (it * 0.12f * sign).toInt() },
        ) + scaleIn(initialScale = 0.97f, animationSpec = tween(240, easing = SakinahMotion.NavCurve)) +
            fadeIn(tween(200, easing = SakinahMotion.EaseOut))
    }

    fun AnimatedContentTransitionScope<NavBackStackEntry>.popExitTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): ExitTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeOut(tween(120, easing = SakinahMotion.EaseOut))
        }
        if (from in modalRoutes) {
            return slideOutVertically(
                animationSpec = tween(220, easing = SakinahMotion.NavCurve),
                targetOffsetY = { (it * 0.08f).toInt() },
            ) + fadeOut(tween(160, easing = SakinahMotion.EaseOut))
        }
        val sign = if (isRtl) -1 else 1
        return slideOutHorizontally(
            animationSpec = tween(240, easing = SakinahMotion.NavCurve),
            targetOffsetX = { (it * 0.26f * sign).toInt() },
        ) + fadeOut(tween(170, easing = SakinahMotion.EaseOut))
    }
}
