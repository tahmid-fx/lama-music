package com.lastwave.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Lama Music v6.2.4 design tokens: premium purple gradient + glassmorphism.
 *
 * The identity comes from the v6.2.4 reference set: deep violet backgrounds,
 * purple-to-pink ambient light and translucent glass surfaces with thin light
 * borders. Accent colours stay close to the reference palette so the app keeps
 * one identity instead of following the cover art.
 */
object GlassDesign {

    object Colors {
        // Backgrounds
        val Background = Color(0xFF190D32)
        val BackgroundSecondary = Color(0xFF21103D)
        val Surface = Color(0xFF241340)
        val SurfaceElevated = Color(0xFF2E1950)

        // Glass
        val Glass = Color(0x991F1236)          // rgba(31,18,54,0.60)
        val GlassBorder = Color(0x26FFFFFF)    // rgba(255,255,255,0.15)

        // Brand
        val Purple = Color(0xFF5216A0)
        val DeepPurple = Color(0xFF321064)
        val DarkViolet = Color(0xFF190D32)
        val Violet = Color(0xFF7950B5)
        val Magenta = Color(0xFFC62DEB)
        val Pink = Color(0xFFE65B9F)
        val Lavender = Color(0xFFE7C3F1)
        val AccentBlue = Color(0xFF498CEB)
        val AccentGreen = Color(0xFF49DDA0)

        // Type
        val TextPrimary = Color(0xFFFFFFFF)
        val TextSecondary = Color(0xFFD3C5E2)
        val TextMuted = Color(0xFFA797BA)
        val Divider = Color(0x1FFFFFFF)
    }

    object Radius {
        val Artwork = 18.dp
        val Card = 22.dp
        val GlassPanel = 28.dp
        val Sheet = 38.dp
    }

    /** Top-down purple atmosphere used behind scrollable screens. */
    val AmbientGradient = Brush.verticalGradient(
        0f to Color(0xFF4B1A73),
        0.35f to Color(0xFF321064),
        0.70f to Color(0xFF22103F),
        1f to Colors.Background,
    )

    /** Sweep gradient for the circular playback ring. */
    fun ringBrush(): Brush = Brush.sweepGradient(
        listOf(
            Colors.AccentBlue,
            Colors.Violet,
            Colors.Lavender,
            Colors.AccentBlue,
        ),
    )

    /** Colourful action tile gradients from the reference set. */
    val PinkTile = Brush.linearGradient(listOf(Color(0xFFF06AA5), Color(0xFFDF3F86)))
    val MintTile = Brush.linearGradient(listOf(Color(0xFF5FD3D0), Color(0xFF6FD98F)))
    val BlueTile = Brush.linearGradient(listOf(Color(0xFF5B8DEF), Color(0xFF7A5BD6)))
    val ChipActive = Brush.horizontalGradient(listOf(Color(0xFFB14BF4), Color(0xFFD45BE0)))
}

/** Fixed v6.2.4 surface stack; the user accent colours interactive elements only. */
@Immutable
data class GlassSurfaceTokens(
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val secondaryLabel: Color,
    val separator: Color,
)

fun glassSurfaces(dark: Boolean): GlassSurfaceTokens = if (dark) {
    GlassSurfaceTokens(
        background = GlassDesign.Colors.Background,
        surface = GlassDesign.Colors.Surface,
        elevated = GlassDesign.Colors.SurfaceElevated,
        secondaryLabel = GlassDesign.Colors.TextSecondary,
        separator = GlassDesign.Colors.Divider,
    )
} else {
    GlassSurfaceTokens(
        background = Color(0xFFF7F2FE),
        surface = Color(0xFFFFFFFF),
        elevated = Color(0xFFEFE7FA),
        secondaryLabel = Color(0xFF6C5E80),
        separator = Color(0x1F000000),
    )
}

/**
 * Applies the v6.2.4 purple palette over the resolved scheme.
 * Primary/secondary/tertiary become the brand purple so chips, buttons and
 * icon tints read as Lama Music rather than the current album.
 */
fun applyGlassSurfaces(scheme: ColorScheme, dark: Boolean): ColorScheme {
    val t = glassSurfaces(dark)
    return if (dark) {
        scheme.copy(
            primary = Color(0xFFC77DFF),
            onPrimary = Color(0xFF220733),
            primaryContainer = Color(0xFF3A1A6B),
            onPrimaryContainer = GlassDesign.Colors.Lavender,
            secondary = Color(0xFFE7A0D8),
            onSecondary = Color(0xFF2C0726),
            secondaryContainer = Color(0xFF3B1D3A),
            onSecondaryContainer = Color(0xFFF6D6EE),
            tertiary = GlassDesign.Colors.AccentBlue,
            onTertiary = Color(0xFF07132B),
            tertiaryContainer = Color(0xFF22224A),
            onTertiaryContainer = Color(0xFFD6E2FF),
            background = t.background,
            onBackground = GlassDesign.Colors.TextPrimary,
            surface = t.background,
            onSurface = GlassDesign.Colors.TextPrimary,
            surfaceDim = Color(0xFF0E0619),
            surfaceBright = t.elevated,
            surfaceContainerLowest = Color(0xFF120726),
            surfaceContainerLow = GlassDesign.Colors.BackgroundSecondary,
            surfaceContainer = t.surface,
            surfaceContainerHigh = t.elevated,
            surfaceContainerHighest = Color(0xFF3A2160),
            surfaceVariant = GlassDesign.Colors.Glass,
            onSurfaceVariant = t.secondaryLabel,
            outline = Color(0x40FFFFFF),
            outlineVariant = GlassDesign.Colors.Divider,
            inverseSurface = Color(0xFFEDE2F7),
            inverseOnSurface = t.background,
        )
    } else {
        scheme.copy(
            primary = Color(0xFF5216A0),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFEAD9FB),
            onPrimaryContainer = Color(0xFF321064),
            secondary = Color(0xFF7950B5),
            secondaryContainer = Color(0xFFF0E4FB),
            tertiary = GlassDesign.Colors.AccentBlue,
            background = t.background,
            onBackground = Color(0xFF190D32),
            surface = t.surface,
            onSurface = Color(0xFF190D32),
            surfaceDim = Color(0xFFE5DCF2),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF4EDFC),
            surfaceContainer = t.elevated,
            surfaceContainerHigh = Color(0xFFEBE0F7),
            surfaceContainerHighest = Color(0xFFE2D5F2),
            surfaceVariant = Color(0xFFEFE7F9),
            onSurfaceVariant = t.secondaryLabel,
            outline = Color(0xFFC6B7D8),
            outlineVariant = t.separator,
            inverseSurface = GlassDesign.Colors.Surface,
            inverseOnSurface = Color(0xFFFFFFFF),
        )
    }
}
