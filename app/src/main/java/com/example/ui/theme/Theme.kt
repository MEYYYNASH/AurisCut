package com.example.ui.theme

import android.animation.ValueAnimator
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

// ============================================================================
// TYPOGRAPHY FAMILIES (Inter + Roboto Flex + Bundled Khmer & Mono Editor Fonts)
// ============================================================================

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
    Font(R.font.inter, FontWeight.ExtraBold)
)

val RobotoFlexFontFamily = FontFamily(
    Font(R.font.roboto_flex, FontWeight.Normal),
    Font(R.font.roboto_flex, FontWeight.Medium),
    Font(R.font.roboto_flex, FontWeight.SemiBold),
    Font(R.font.roboto_flex, FontWeight.Bold)
)

val EditorMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium)
)

val EditorSpaceFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val EditorJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val KhmerKantumruyFontFamily = FontFamily(
    Font(R.font.kantumruy_pro, FontWeight.Normal),
    Font(R.font.kantumruy_pro, FontWeight.Bold)
)

val KhmerBattambangFontFamily = FontFamily(
    Font(R.font.battambang, FontWeight.Normal),
    Font(R.font.battambang, FontWeight.Bold)
)

val KhmerKoulenFontFamily = FontFamily(
    Font(R.font.koulen, FontWeight.Normal)
)

// ============================================================================
// DESIGN SYSTEM TOKENS
// ============================================================================

@Immutable
data class AurisColorTokens(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val text: Color,
    val muted: Color,
    val divider: Color,
    val amber: Color,
    val onAmber: Color,
    val amberSoft: Color,
    val success: Color,
    val onSuccess: Color,
    val successSoft: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerSoft: Color,
    val invertedBg: Color,
    val invertedText: Color,
    val heroCardBg: Color,
    val heroCardText: Color,
    val heroCardMuted: Color,
    // Studio timeline semantic track colors
    val trackVideo: Color,
    val trackAudio: Color,
    val trackText: Color,
    val trackSubtitle: Color,
    val trackOverlay: Color,
    val trackEffect: Color
)

@Immutable
data class AurisRadiusTokens(
    val card: Dp = 24.dp,
    val cardCompact: Dp = 22.dp,
    val cardLarge: Dp = 28.dp,
    val button: Dp = 18.dp,
    val sheet: Dp = 28.dp,
    val chip: Dp = 12.dp,
    val thumbnail: Dp = 16.dp,
    val pill: Dp = 999.dp
)

@Immutable
data class AurisSpacingTokens(
    val grid: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 18.dp,
    val screenPadding: Dp = 20.dp,
    val sectionGap: Dp = 24.dp,
    val minTouchTarget: Dp = 48.dp,
    val iconSize: Dp = 24.dp,
    val iconStroke: Dp = 2.dp
)

@Immutable
data class AurisMotionTokens(
    val fastMs: Int = 200,
    val standardMs: Int = 280,
    val sheetMs: Int = 350,
    val pressScale: Float = 0.97f,
    val easeOut: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
)

private val DarkPaletteTokens = AurisColorTokens(
    isDark = true,
    bg = Color(0xFF0E0E10),
    surface = Color(0xFF18181C),
    surface2 = Color(0xFF232329),
    text = Color(0xFFF4F4F6),
    muted = Color(0xFF8E9099),
    divider = Color(0xFF26262D),
    amber = Color(0xFFFFB020),
    onAmber = Color(0xFF1A1403),
    amberSoft = Color(0x26FFB020),
    success = Color(0xFF22B573),
    onSuccess = Color(0xFF041C11),
    successSoft = Color(0x2422B573),
    danger = Color(0xFFE5483F),
    onDanger = Color(0xFFFFFFFF),
    dangerSoft = Color(0x24E5483F),
    invertedBg = Color(0xFFF4F4F6),
    invertedText = Color(0xFF0E0E10),
    heroCardBg = Color(0xFFD8E2E6),
    heroCardText = Color(0xFF0E1114),
    heroCardMuted = Color(0xFF47545C),
    trackVideo = Color(0xFFFFB020),
    trackAudio = Color(0xFF2CC59B),
    trackText = Color(0xFFF4F4F6),
    trackSubtitle = Color(0xFF22B573),
    trackOverlay = Color(0xFF8B5CF6),
    trackEffect = Color(0xFFEC4899)
)

private val LightPaletteTokens = AurisColorTokens(
    isDark = false,
    bg = Color(0xFFF3F4F6),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFE9ECF0),
    text = Color(0xFF10131A),
    muted = Color(0xFF636B79),
    divider = Color(0xFFE2E5EA),
    amber = Color(0xFFFFB020),
    onAmber = Color(0xFF1A1403),
    amberSoft = Color(0x29FFB020),
    success = Color(0xFF22B573),
    onSuccess = Color(0xFFFFFFFF),
    successSoft = Color(0x1F22B573),
    danger = Color(0xFFD23B2E),
    onDanger = Color(0xFFFFFFFF),
    dangerSoft = Color(0x1FD23B2E),
    invertedBg = Color(0xFF10131A),
    invertedText = Color(0xFFFFFFFF),
    heroCardBg = Color(0xFF14171D),
    heroCardText = Color(0xFFF4F6F8),
    heroCardMuted = Color(0xFF9EA7B3),
    trackVideo = Color(0xFFD97706),
    trackAudio = Color(0xFF0F9F7A),
    trackText = Color(0xFF10131A),
    trackSubtitle = Color(0xFF16A34A),
    trackOverlay = Color(0xFF7C3AED),
    trackEffect = Color(0xFFDB2777)
)

private val LocalAurisColors = staticCompositionLocalOf { DarkPaletteTokens }
private val LocalAurisRadius = staticCompositionLocalOf { AurisRadiusTokens() }
private val LocalAurisSpacing = staticCompositionLocalOf { AurisSpacingTokens() }
private val LocalAurisMotion = staticCompositionLocalOf { AurisMotionTokens() }

object AurisTheme {
    val colors: AurisColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalAurisColors.current

    val radius: AurisRadiusTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalAurisRadius.current

    val spacing: AurisSpacingTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalAurisSpacing.current

    val motion: AurisMotionTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalAurisMotion.current
}

private val AurisDarkMaterialColorScheme = darkColorScheme(
    primary = DarkPaletteTokens.amber,
    onPrimary = DarkPaletteTokens.onAmber,
    primaryContainer = Color(0xFF3A2908),
    onPrimaryContainer = DarkPaletteTokens.amber,
    secondary = DarkPaletteTokens.surface2,
    onSecondary = DarkPaletteTokens.text,
    secondaryContainer = DarkPaletteTokens.surface2,
    onSecondaryContainer = DarkPaletteTokens.text,
    tertiary = DarkPaletteTokens.success,
    onTertiary = DarkPaletteTokens.onSuccess,
    background = DarkPaletteTokens.bg,
    onBackground = DarkPaletteTokens.text,
    surface = DarkPaletteTokens.surface,
    onSurface = DarkPaletteTokens.text,
    surfaceVariant = DarkPaletteTokens.surface2,
    onSurfaceVariant = DarkPaletteTokens.muted,
    surfaceContainerLow = DarkPaletteTokens.surface,
    surfaceContainer = DarkPaletteTokens.surface,
    surfaceContainerHigh = DarkPaletteTokens.surface2,
    surfaceContainerHighest = DarkPaletteTokens.surface2,
    outline = DarkPaletteTokens.divider,
    outlineVariant = DarkPaletteTokens.divider,
    error = DarkPaletteTokens.danger,
    onError = DarkPaletteTokens.onDanger
)

private val AurisLightMaterialColorScheme = lightColorScheme(
    primary = LightPaletteTokens.amber,
    onPrimary = LightPaletteTokens.onAmber,
    primaryContainer = Color(0xFFFFF0CE),
    onPrimaryContainer = LightPaletteTokens.onAmber,
    secondary = LightPaletteTokens.surface2,
    onSecondary = LightPaletteTokens.text,
    secondaryContainer = LightPaletteTokens.surface2,
    onSecondaryContainer = LightPaletteTokens.text,
    tertiary = LightPaletteTokens.success,
    onTertiary = LightPaletteTokens.onSuccess,
    background = LightPaletteTokens.bg,
    onBackground = LightPaletteTokens.text,
    surface = LightPaletteTokens.surface,
    onSurface = LightPaletteTokens.text,
    surfaceVariant = LightPaletteTokens.surface2,
    onSurfaceVariant = LightPaletteTokens.muted,
    surfaceContainerLow = LightPaletteTokens.surface,
    surfaceContainer = LightPaletteTokens.surface,
    surfaceContainerHigh = LightPaletteTokens.surface2,
    surfaceContainerHighest = LightPaletteTokens.surface2,
    outline = LightPaletteTokens.divider,
    outlineVariant = LightPaletteTokens.divider,
    error = LightPaletteTokens.danger,
    onError = LightPaletteTokens.onDanger
)

val AurisTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

val AurisShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AurisCutTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPaletteTokens else LightPaletteTokens
    val colorScheme = if (darkTheme) AurisDarkMaterialColorScheme else AurisLightMaterialColorScheme

    CompositionLocalProvider(
        LocalAurisColors provides palette,
        LocalAurisRadius provides AurisRadiusTokens(),
        LocalAurisSpacing provides AurisSpacingTokens(),
        LocalAurisMotion provides AurisMotionTokens()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AurisTypography,
            shapes = AurisShapes,
            content = content
        )
    }
}

// ============================================================================
// MOTION, REDUCED-MOTION, SHIMMER & INTERACTIVE PRESS HELPERS
// ============================================================================

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val animatorsOff = !ValueAnimator.areAnimatorsEnabled()
            val scaleZero = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
            animatorsOff || scaleZero
        } catch (_: Exception) {
            false
        }
    }
}

fun Modifier.aurisPressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = AurisTheme.motion
    val targetScale = if (pressed && enabled && !reducedMotion) motion.pressScale else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else motion.fastMs,
            easing = motion.easeOut
        ),
        label = "auris_press_scale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.aurisClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this
        .aurisPressScale(interactionSource = interactionSource, enabled = enabled)
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun rememberAurisShimmerBrush(): Brush {
    val colors = AurisTheme.colors
    val reducedMotion = rememberReducedMotion()
    val shimmerColors = listOf(
        colors.surface,
        colors.surface2,
        colors.surface
    )
    if (reducedMotion) {
        return Brush.linearGradient(colors = shimmerColors)
    }
    val transition = rememberInfiniteTransition(label = "auris_shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auris_shimmer_offset"
    )
    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translate - 320f, translate - 320f),
        end = Offset(translate, translate)
    )
}
