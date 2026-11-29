package com.example.ui.screens

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.animation.PathInterpolator
import androidx.core.splashscreen.SplashScreen

/**
 * AndroidX Splash Screen API configuration and native exit transition controller.
 *
 * Design rationale (following official Android 12+ SplashScreen guidelines):
 * - No artificial minimum delay: hold the system splash strictly until initial local data
 *   (DataStore preferences + timeline defaults) is ready.
 * - Failsafe timeout ceiling prevents startup deadlocks if local storage is slow.
 * - Single crisp 220ms native exit animation (alpha fade + gentle 1.12x icon scale-out),
 *   skipped immediately when system animations are disabled (reduced motion).
 */
object AurisSplashConfig {
    const val EXIT_ANIMATION_DURATION_MS: Long = 220L
    const val STARTUP_FAILSAFE_TIMEOUT_MS: Long = 1500L
    const val EXIT_ICON_SCALE_TARGET: Float = 1.12f

    /**
     * Returns true while the native AndroidX splash screen should stay on screen.
     * Releases immediately as soon as [isInitialDataReady] becomes true OR the failsafe ceiling expires.
     */
    fun shouldKeepSplashOnScreen(
        isInitialDataReady: Boolean,
        elapsedSinceLaunchMs: Long
    ): Boolean {
        if (isInitialDataReady) return false
        return elapsedSinceLaunchMs < STARTUP_FAILSAFE_TIMEOUT_MS
    }
}

/**
 * Configures the AndroidX [SplashScreen] with a non-blocking readiness predicate and a smooth,
 * reduced-motion-aware native exit animation that never leaks the splash view.
 */
fun configureAurisCutSplashScreen(
    splashScreen: SplashScreen,
    context: Context,
    isInitialDataReady: () -> Boolean,
    onExitFinished: () -> Unit = {}
) {
    val launchElapsedRealtime = SystemClock.elapsedRealtime()

    splashScreen.setKeepOnScreenCondition {
        val elapsed = (SystemClock.elapsedRealtime() - launchElapsedRealtime).coerceAtLeast(0L)
        AurisSplashConfig.shouldKeepSplashOnScreen(
            isInitialDataReady = isInitialDataReady(),
            elapsedSinceLaunchMs = elapsed
        )
    }

    splashScreen.setOnExitAnimationListener { splashViewProvider ->
        val animatorScale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)

        if (animatorScale <= 0f) {
            splashViewProvider.remove()
            onExitFinished()
            return@setOnExitAnimationListener
        }

        val rootView = splashViewProvider.view
        // Guard iconView access: certain Android 12 OEM implementations throw NPE if iconView is null
        val iconView = runCatching { splashViewProvider.iconView }.getOrNull()
        val durationMs = (AurisSplashConfig.EXIT_ANIMATION_DURATION_MS * animatorScale)
            .toLong()
            .coerceIn(100L, 400L)
        val easeOut = PathInterpolator(0.22f, 1f, 0.36f, 1f)

        val animators = mutableListOf<Animator>(
            ObjectAnimator.ofFloat(rootView, View.ALPHA, 1f, 0f)
        )
        if (iconView != null) {
            animators += ObjectAnimator.ofFloat(iconView, View.SCALE_X, 1f, AurisSplashConfig.EXIT_ICON_SCALE_TARGET)
            animators += ObjectAnimator.ofFloat(iconView, View.SCALE_Y, 1f, AurisSplashConfig.EXIT_ICON_SCALE_TARGET)
            animators += ObjectAnimator.ofFloat(iconView, View.ALPHA, 1f, 0f)
        }

        var finished = false
        val completeCleanup = {
            if (!finished) {
                finished = true
                runCatching { splashViewProvider.remove() }
                onExitFinished()
            }
        }

        AnimatorSet().apply {
            playTogether(animators)
            duration = durationMs
            interpolator = easeOut
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) = completeCleanup()
                override fun onAnimationCancel(animation: Animator) = completeCleanup()
            })
            start()
        }
    }
}
