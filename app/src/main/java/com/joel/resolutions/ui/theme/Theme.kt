package com.joel.resolutions.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joel.resolutions.R

/*
 * Design system ported from iWill (app.iwill.habits), light glass style.
 * Colors, type scale, spacing and radii below are extracted from the app;
 * values marked "derived" are contrast-adjusted versions of its pastels,
 * since iWill ships light mode only.
 */

// ---------- Palette (extracted) ----------
object IWillColors {
    // Surfaces and ink
    val Surface = Color(0xFFFDFEFF)
    val SurfaceMuted = Color(0xB8FDFEFF)          // rgba(253,254,255,0.72)
    val DoneFill = Color(0xFFEEF5F6)
    val Glass = Color(0xECFFFFFF)                 // crisp airy white card over mint->sky gradient (matches iWill screenshots)
    val GlassStrong = Color(0xF7FFFFFF)           // bright white floating nav bar & dialog cards
    val GlassBorder = Color(0xCCFFFFFF)           // subtle crisp white edge
    val GlassLight = Color(0x59FFFFFF)            // rgba(255,255,255,0.35)
    val DarkGlass = Color(0xD9162024)             // derived dark card fill
    val DarkGlassStrong = Color(0xED162024)       // derived dark floating nav fill
    val DarkGlassBorder = Color(0x2E9FD8C8)       // derived dark mint-tinted hairline border
    val Ink = Color(0xFF17191B)
    val InkSoft = Color(0xFF3D4448)
    val InkMuted = Color(0xFF51595E)
    val Outline = Color(0xFFE9EBEC)               // rgba(23,25,27,0.10) over Surface
    val YellowCard = Color(0xFFFFEE58)            // sunny iWill Progress streak card yellow
    val YellowSoft = Color(0xFFFFF7C2)            // soft cream circle inside streak card
    val DarkYellowCard = Color(0xFF383211)        // derived dark mode streak card
    val DarkYellowSoft = Color(0xFF4D4518)        // derived dark mode cream circle
    val MintPill = Color(0xFFA0EEDD)              // active tab pill in bottom nav bar
    val MintDisc = Color(0xFFC8F3E8)              // circular row icon disc background

    // Signature tints
    val Mint = Color(0xFFA0EEDD)
    val MintSoft = Color(0xFFC4F1E6)
    val IcyBlue = Color(0xFFE0F2F8)
    val Sky = Color(0xFFCBE5F6)
    val Lavender = Color(0xFFD0B8F2)
    val Lemon = Color(0xFFFFF06E)
    val Coral = Color(0xFFFF9685)

    // Status
    val Success = Color(0xFF0E6B55)
    val Danger = Color(0xFFA4271A)
    val DangerSoft = Color(0xFFFDE2DE)

    // Hero gradient: mint -> icy blue -> sky, diagonal top-left to bottom-right
    val HeroGradient = listOf(Color(0xFF9DECD9), Color(0xFFD3EEF4), Color(0xFFCDE6F6))
    // Derived dark hero gradient matching the same mint -> slate -> sky hues
    val DarkHeroGradient = listOf(Color(0xFF0C2220), Color(0xFF101922), Color(0xFF131D2A))
}

// ---------- Habit swatches (extracted) ----------
@Immutable
data class HabitAccent(
    val name: String,
    val swatch: Color,   // chip / dot color
    val accent: Color,   // stronger tone for rings and progress
    val accentSoft: Color // soft fill behind content
)

object IWillHabits {
    // swatch row as iWill presents it
    val Swatches = listOf(
        HabitAccent("lavender", Color(0xFFD0B8F2), Color(0xFFA98BEA), Color(0xFFEADFFB)),
        HabitAccent("lemon", Color(0xFFFFF06E), Color(0xFFE3C94E), Color(0xFFF7EDD3)),
        HabitAccent("coral", Color(0xFFFF9685), Color(0xFFFF9F7A), Color(0xFFFFE4D6)),
        HabitAccent("mint", Color(0xFFA0EEDD), Color(0xFF5FD9BD), Color(0xFFD9F4EC)),
        HabitAccent("sky", Color(0xFFBFE3F7), Color(0xFF5AAEF0), Color(0xFFDCECFC)),
        HabitAccent("peach", Color(0xFFFFD3B6), Color(0xFFF2A56B), Color(0xFFFFE9DA)),
        HabitAccent("sage", Color(0xFFCFE8C4), Color(0xFF8FBE7C), Color(0xFFE8F3E2)),
        HabitAccent("rose", Color(0xFFF9C9D6), Color(0xFFEE8FAB), Color(0xFFFDE6EE)),
        HabitAccent("periwinkle", Color(0xFFC9D0F6), Color(0xFF8B96E8), Color(0xFFE4E8FB)),
        HabitAccent("apricot", Color(0xFFFFE0A6), Color(0xFFE8B45C), Color(0xFFFCF0D8)),
        HabitAccent("lilac", Color(0xFFE7CDF2), Color(0xFFC08AD9), Color(0xFFF4E8FA)),
        HabitAccent("sand", Color(0xFFEEE2CC), Color(0xFFC9AE7C), Color(0xFFF7EFDF))
    )
}

// ---------- Type (Manrope, iWill's scale) ----------
val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold)
)

val IWillTypography = Typography(
    // display: 88/96 (iWill "display")
    displayLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 88.sp, lineHeight = 96.sp, letterSpacing = (-2).sp),
    // hero: 36/44, -0.6
    displayMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = (-0.6).sp),
    // wordmark: 26/34, -0.5
    displaySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = (-0.6).sp),
    // title: 24/32, -0.3
    headlineMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 30.sp),
    // cardTitle: 18/26
    titleMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp),
    titleSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    // body: 16/24
    bodyLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    // small: 14/20
    bodyMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    // eyebrow: 12/16, +0.8, uppercase
    labelSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.8.sp)
)

// ---------- Metrics (extracted) ----------
object IWillMetrics {
    // spacing scale: xs 4, sm 8, md 12, lg 16, xl 24, xxl 32, xxxl 48
    val SpacingXs = 4.dp; val SpacingSm = 8.dp; val SpacingMd = 12.dp
    val SpacingLg = 16.dp; val SpacingXl = 24.dp; val SpacingXxl = 32.dp; val SpacingXxxl = 48.dp

    // radii: sm 12, md 20, lg 28, pill
    val RadiusSm = 12.dp; val RadiusMd = 20.dp; val RadiusLg = 28.dp
    val RadiusPill = 999.dp
    val TabRadius = 38.dp; val CardRadius = 30.dp; val Fillet = 14.dp

    // sizes: touch 44, primary button 60, secondary button 52,
    // icon 22, icon disc 40, nav bar 72, screen gutter 22
    val Touch = 44.dp; val ButtonPrimaryHeight = 60.dp; val ButtonSecondaryHeight = 52.dp
    val Icon = 22.dp; val IconDisc = 40.dp
    val NavHeight = 72.dp; val NavRaise = 18.dp; val ScreenGutter = 22.dp
}

// ---------- Shapes ----------
private val IWillShapes = Shapes(
    small = RoundedCornerShape(IWillMetrics.RadiusSm),
    medium = RoundedCornerShape(IWillMetrics.RadiusMd),
    large = RoundedCornerShape(IWillMetrics.RadiusLg)
)

// ---------- Material 3 mapping ----------
private val IWillLightColors = lightColorScheme(
    primary = IWillColors.Success, onPrimary = Color.White,
    primaryContainer = IWillColors.MintSoft, onPrimaryContainer = Color(0xFF084B3C), // derived
    secondary = Color(0xFF2E6E9E), onSecondary = Color.White,                        // derived from Sky
    secondaryContainer = IWillColors.Sky, onSecondaryContainer = Color(0xFF123A56),  // derived
    tertiary = Color(0xFF8E6BC1), onTertiary = Color.White,                          // derived from Lavender
    tertiaryContainer = IWillColors.Lavender, onTertiaryContainer = Color(0xFF3D2A5C), // derived
    background = IWillColors.Surface, onBackground = IWillColors.Ink,
    surface = IWillColors.Surface, onSurface = IWillColors.Ink,
    surfaceVariant = IWillColors.DoneFill, onSurfaceVariant = IWillColors.InkMuted,
    surfaceContainer = IWillColors.DoneFill,
    surfaceContainerHigh = IWillColors.IcyBlue,
    surfaceContainerHighest = IWillColors.Sky,
    surfaceContainerLow = IWillColors.SurfaceMuted,
    outline = IWillColors.Outline, outlineVariant = IWillColors.DoneFill,
    error = IWillColors.Danger, onError = Color.White,
    errorContainer = IWillColors.DangerSoft, onErrorContainer = IWillColors.Danger
)

// iWill is light-only ("userInterfaceStyle": "light"); this dark scheme is derived
// from the same hues so the app's dark toggle keeps working.
private val IWillDarkColors = darkColorScheme(
    primary = Color(0xFF7FD8C0), onPrimary = Color(0xFF06231C),                      // derived
    primaryContainer = Color(0xFF0E3B30), onPrimaryContainer = IWillColors.MintSoft, // derived
    secondary = Color(0xFF8FB8D8), onSecondary = Color(0xFF0E2434),                  // derived
    secondaryContainer = Color(0xFF1C3A50), onSecondaryContainer = IWillColors.Sky,  // derived
    tertiary = Color(0xFFC3A8E8), onTertiary = Color(0xFF2A1C40),                    // derived
    tertiaryContainer = Color(0xFF3D2A5C), onTertiaryContainer = IWillColors.Lavender, // derived
    background = Color(0xFF0F1213), onBackground = Color(0xFFE8ECEF),                // derived
    surface = Color(0xFF15191A), onSurface = Color(0xFFE8ECEF),                      // derived
    surfaceVariant = Color(0xFF20262A), onSurfaceVariant = Color(0xFF9BA3A8),        // derived
    outline = Color(0xFF33393C),                                                     // derived
    error = Color(0xFFFF8A76), onErrorContainer = IWillColors.DangerSoft             // derived
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }

/** Pick a deterministic iWill habit swatch for any item ID. */
fun habitSwatchFor(id: Long): HabitAccent {
    val swatches = IWillHabits.Swatches
    val index = ((id % swatches.size) + swatches.size) % swatches.size
    return swatches[index.toInt()]
}

/** Diagonal hero gradient sized to the composable it paints. */
fun heroGradient(sizePx: Float, darkTheme: Boolean = false): Brush = Brush.linearGradient(
    colors = if (darkTheme) IWillColors.DarkHeroGradient else IWillColors.HeroGradient,
    start = Offset(0f, sizePx * 0.2f),
    end = Offset(sizePx, sizePx * 0.8f)
)

/** Paints iWill's signature diagonal mint -> icy blue -> sky gradient backdrop. */
@Composable
fun Modifier.iWillHeroBackdrop(): Modifier {
    val isDark = LocalIsDarkTheme.current
    return this.drawWithCache {
        val brush = Brush.linearGradient(
            colors = if (isDark) IWillColors.DarkHeroGradient else IWillColors.HeroGradient,
            start = Offset(0f, size.height * 0.08f),
            end = Offset(size.width, size.height * 0.92f)
        )
        onDrawBehind { drawRect(brush) }
    }
}

/** iWill's signature translucent glass card with crisp highlight border and 30dp radius. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(IWillMetrics.CardRadius),
    strong: Boolean = false,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val fill = when {
        isDark && strong -> IWillColors.DarkGlassStrong
        isDark -> IWillColors.DarkGlass
        strong -> IWillColors.GlassStrong
        else -> IWillColors.Glass
    }
    val borderColor = if (isDark) IWillColors.DarkGlassBorder else IWillColors.GlassBorder
    Surface(
        modifier = modifier,
        color = fill,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = shape,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isDark) shadowElevation else shadowElevation * 0.35f,
        content = content
    )
}

@Composable
fun ResolutionsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) IWillDarkColors else IWillLightColors,
            typography = IWillTypography,
            shapes = IWillShapes,
            content = content
        )
    }
}
