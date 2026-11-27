package com.example.ui.screens

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.ui.theme.AurisCutTheme
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.RobotoFlexFontFamily
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.hypot

/**
 * Configurable splash timing and readiness constants for AurisCut.
 */
object AurisSplashConfig {
    const val MIN_DISPLAY_DURATION_MS: Long = 3000L
    const val EXIT_IRIS_DURATION_MS: Int = 800
    const val REDUCED_MOTION_HOLD_MS: Long = 450L
    val APP_READY_OVERRIDE: Boolean? = null
    const val FORCE_APP_READY_FOR_PREVIEW: Boolean = true
}

@Composable
fun AurisCutSplashOverlay(
    isAppReady: Boolean,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier,
    minDisplayDurationMs: Long = AurisSplashConfig.MIN_DISPLAY_DURATION_MS,
    previewFinalFrame: Boolean = false,
    darkThemeOverride: Boolean? = null
) {
    val systemDark = darkThemeOverride ?: isSystemInDarkTheme()
    val reducedMotion = rememberReducedMotion()
    val currentAppReady by rememberUpdatedState(isAppReady)
    val currentOnFinished by rememberUpdatedState(onSplashFinished)

    AurisCutTheme(darkTheme = systemDark) {
        val colors = AurisTheme.colors

        val initialFraction = if (reducedMotion || previewFinalFrame) 1f else 0f

        val tileGrowScale = remember { Animatable(initialFraction) }
        val tileCornerRatio = remember { Animatable(if (reducedMotion || previewFinalFrame) 0.324f else 0.50f) }
        val tileSquashScale = remember { Animatable(1f) }
        val piecesProgress = remember { Animatable(initialFraction) }
        val piecesAlpha = remember { Animatable(initialFraction) }
        val rippleScale = remember { Animatable(1f) }
        val rippleAlpha = remember { Animatable(0f) }
        val wordmarkAlpha = remember { Animatable(initialFraction) }
        val wordmarkBlurDp = remember { Animatable(if (reducedMotion || previewFinalFrame) 0f else 8f) }
        val wordmarkLetterSpacingSp = remember { Animatable(if (reducedMotion || previewFinalFrame) -0.4f else 6.4f) }
        val taglineAlpha = remember { Animatable(initialFraction) }
        val taglineOffsetYDp = remember { Animatable(if (reducedMotion || previewFinalFrame) 0f else 14f) }
        val irisClipProgress = remember { Animatable(1f) }

        LaunchedEffect(previewFinalFrame, reducedMotion, minDisplayDurationMs) {
            if (previewFinalFrame) {
                return@LaunchedEffect
            }

            if (reducedMotion) {
                tileGrowScale.snapTo(1f)
                tileCornerRatio.snapTo(0.324f)
                tileSquashScale.snapTo(1f)
                piecesProgress.snapTo(1f)
                piecesAlpha.snapTo(1f)
                rippleAlpha.snapTo(0f)
                wordmarkAlpha.snapTo(1f)
                wordmarkBlurDp.snapTo(0f)
                wordmarkLetterSpacingSp.snapTo(-0.4f)
                taglineAlpha.snapTo(1f)
                taglineOffsetYDp.snapTo(0f)

                snapshotFlow { currentAppReady }.first { it }
                delay(AurisSplashConfig.REDUCED_MOTION_HOLD_MS)
                currentOnFinished()
                return@LaunchedEffect
            }

            val startUptimeMs = SystemClock.uptimeMillis()
            val easeOutExpo = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
            val irisEase = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

            // 0.00s: Tile grows 0 -> 1.06 -> 1 while morphing circle (50%) -> rounded square (32.4%) over 0.95s
            launch {
                tileGrowScale.animateTo(
                    targetValue = 1f,
                    animationSpec = keyframes {
                        durationMillis = 950
                        0f at 0 using easeOutExpo
                        1.06f at 580 using CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
                        1f at 950
                    }
                )
            }
            launch {
                tileCornerRatio.animateTo(
                    targetValue = 0.324f,
                    animationSpec = tween(durationMillis = 950, easing = easeOutExpo)
                )
            }

            // 0.55s: Upper & lower cut pieces fly in (30x34dp, scale 0.4 -> 1, opacity 0 -> 1, 0.85s spring)
            launch {
                delay(550L)
                launch {
                    piecesProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.66f,
                            stiffness = 175f
                        )
                    )
                }
                launch {
                    piecesAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 480, easing = easeOutExpo)
                    )
                }
            }

            // 1.15s: Tile squash 1 -> 1.07 -> 1 (0.4s)
            launch {
                delay(1150L)
                tileSquashScale.animateTo(
                    targetValue = 1f,
                    animationSpec = keyframes {
                        durationMillis = 400
                        1f at 0 using easeOutExpo
                        1.07f at 160 using CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
                        1f at 400
                    }
                )
            }

            // 1.20s: Single 2dp amber outline ripple scales 1 -> 1.7 and fades out (0.9s)
            launch {
                delay(1200L)
                rippleAlpha.snapTo(0.95f)
                launch {
                    rippleScale.animateTo(
                        targetValue = 1.7f,
                        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    rippleAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                    )
                }
            }

            // 1.30s: Wordmark fades in from blur 8dp -> 0 and letterSpacing wide -> tight (0.9s)
            launch {
                delay(1300L)
                launch {
                    wordmarkAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 900, easing = easeOutExpo)
                    )
                }
                launch {
                    wordmarkBlurDp.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 900, easing = easeOutExpo)
                    )
                }
                launch {
                    wordmarkLetterSpacingSp.animateTo(
                        targetValue = -0.4f,
                        animationSpec = tween(durationMillis = 900, easing = easeOutExpo)
                    )
                }
            }

            // 1.90s: Tagline fades up (0.6s)
            launch {
                delay(1900L)
                launch {
                    taglineAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 600, easing = easeOutExpo)
                    )
                }
                launch {
                    taglineOffsetYDp.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 600, easing = easeOutExpo)
                    )
                }
            }

            // Wait for both minimum display duration (default 3000ms) AND real app readiness
            snapshotFlow { currentAppReady }.first { it }
            val elapsedMs = SystemClock.uptimeMillis() - startUptimeMs
            val remainingMs = (minDisplayDurationMs - elapsedMs).coerceAtLeast(0L)
            if (remainingMs > 0L) {
                delay(remainingMs)
            }

            // EXIT: Circular iris close shrinks to center over 0.8s, revealing Home screen underneath
            irisClipProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = AurisSplashConfig.EXIT_IRIS_DURATION_MS,
                    easing = irisEase
                )
            )
            currentOnFinished()
        }

        val irisFraction = irisClipProgress.value.coerceIn(0f, 1f)
        val irisShape = GenericShape { size, _ ->
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = hypot(size.width / 2f, size.height / 2f) + 2f
            val currentRadius = (maxRadius * irisFraction).coerceAtLeast(0f)
            addOval(Rect(center = center, radius = currentRadius))
        }

        val tileSize = 120.dp
        val effectiveTileScale = tileGrowScale.value * tileSquashScale.value
        val tileCornerDp = (120f * tileCornerRatio.value.coerceIn(0f, 0.5f)).dp

        Box(
            modifier = modifier
                .fillMaxSize()
                .clip(irisShape)
                .background(colors.bg)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .semantics { contentDescription = "AurisCut Splash Screen" }
                .testTag("auriscut_splash_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Center Emblem (Amber Tile + Ripple + Split Triangle Vector Pieces)
                Box(
                    modifier = Modifier.size(tileSize),
                    contentAlignment = Alignment.Center
                ) {
                    // Single non-looping 2dp amber outline ripple
                    if (rippleAlpha.value > 0.005f) {
                        Canvas(
                            modifier = Modifier
                                .size(tileSize)
                                .graphicsLayer {
                                    scaleX = rippleScale.value
                                    scaleY = rippleScale.value
                                    alpha = rippleAlpha.value
                                }
                        ) {
                            val strokePx = 2.dp.toPx()
                            val cornerPx = size.width * 0.324f
                            drawRoundRect(
                                color = colors.amber,
                                cornerRadius = CornerRadius(cornerPx, cornerPx),
                                style = Stroke(width = strokePx)
                            )
                        }
                    }

                    // Amber #FFB020 tile morphing circle -> 32.4% rounded square
                    Box(
                        modifier = Modifier
                            .size(tileSize)
                            .graphicsLayer {
                                scaleX = effectiveTileScale
                                scaleY = effectiveTileScale
                            }
                            .clip(RoundedCornerShape(tileCornerDp))
                            .background(colors.amber)
                    )

                    // Split triangle pieces (upper from top-left -30x-34dp, lower from bottom-right +30x+34dp)
                    val p = piecesProgress.value
                    val pAlpha = piecesAlpha.value.coerceIn(0f, 1f)
                    val pieceScale = lerp(0.4f, 1f, p)

                    if (pAlpha > 0.001f) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_splash_logo_upper),
                            contentDescription = null,
                            modifier = Modifier
                                .size(tileSize)
                                .graphicsLayer {
                                    translationX = (-30f * (1f - p)).dp.toPx()
                                    translationY = (-34f * (1f - p)).dp.toPx()
                                    scaleX = pieceScale * tileSquashScale.value
                                    scaleY = pieceScale * tileSquashScale.value
                                    alpha = pAlpha
                                }
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_splash_logo_lower),
                            contentDescription = null,
                            modifier = Modifier
                                .size(tileSize)
                                .graphicsLayer {
                                    translationX = (30f * (1f - p)).dp.toPx()
                                    translationY = (34f * (1f - p)).dp.toPx()
                                    scaleX = pieceScale * tileSquashScale.value
                                    scaleY = pieceScale * tileSquashScale.value
                                    alpha = pAlpha
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Wordmark "AurisCut" (32sp ExtraBold, blur 8dp -> 0dp, wide -> tight letter spacing)
                val blurRadius = wordmarkBlurDp.value.coerceAtLeast(0f)
                val wordmarkText = remember(colors.text, colors.amber) {
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = colors.text)) {
                            append("Auris")
                        }
                        withStyle(SpanStyle(color = colors.amber)) {
                            append("Cut")
                        }
                    }
                }

                Text(
                    text = wordmarkText,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    letterSpacing = wordmarkLetterSpacingSp.value.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer { alpha = wordmarkAlpha.value.coerceIn(0f, 1f) }
                        .then(if (blurRadius > 0.1f) Modifier.blur(blurRadius.dp) else Modifier)
                        .testTag("splash_wordmark")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Tagline "Cut. Create. Shine." (14sp muted gray, fades up)
                Text(
                    text = "Cut. Create. Shine.",
                    fontFamily = RobotoFlexFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = taglineAlpha.value.coerceIn(0f, 1f)
                            translationY = taglineOffsetYDp.value.dp.toPx()
                        }
                        .testTag("splash_tagline")
                )
            }
        }
    }
}

@Preview(name = "Splash Dark (Final Frame)", showBackground = true, showSystemUi = true)
@Composable
private fun AurisCutSplashDarkPreview() {
    AurisCutSplashOverlay(
        isAppReady = AurisSplashConfig.FORCE_APP_READY_FOR_PREVIEW,
        onSplashFinished = {},
        previewFinalFrame = true,
        darkThemeOverride = true
    )
}

@Preview(name = "Splash Light (Final Frame)", showBackground = true, showSystemUi = true)
@Composable
private fun AurisCutSplashLightPreview() {
    AurisCutSplashOverlay(
        isAppReady = AurisSplashConfig.FORCE_APP_READY_FOR_PREVIEW,
        onSplashFinished = {},
        previewFinalFrame = true,
        darkThemeOverride = false
    )
}

@Preview(name = "Splash Animated (Interactive)", showBackground = true, showSystemUi = true)
@Composable
private fun AurisCutSplashAnimatedPreview() {
    AurisCutSplashOverlay(
        isAppReady = true,
        onSplashFinished = {},
        minDisplayDurationMs = AurisSplashConfig.MIN_DISPLAY_DURATION_MS,
        previewFinalFrame = false
    )
}
