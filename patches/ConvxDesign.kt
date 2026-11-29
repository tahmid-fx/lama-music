/*
 * Design tokens ported from Convx (https://github.com/cosmictaserdev-creator/Convx),
 * Copyright (C) 2026 the Convx contributors, licensed under GPL-3.0.
 *
 * Lama Music is GPL-3.0 as well (see LICENSE / NOTICE.md). Only the visual
 * language is ported here - colours, corner radii, spacing, motion curves and
 * the navigation capsule. No Convx playback, network or account code is used;
 * Lama Music keeps its own engine, database and services.
 */

package com.lastwave.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Brand, layout, and motion defaults shared by the Convx interface.
 * Values mirror Convx's `ConvxDesignTokens`, `IosColors` and `MotionTokens`.
 */
object ConvxDesign {

    /** Convx's fixed iOS-style surfaces; the user accent colours interactive elements only. */
    object Colors {
        val AccentRed = Color(0xFFFA2D48)

        val Background = Color(0xFF121212)
        val BackgroundElevated = Color(0xFF1A1A1A)
        val Card = Color(0xFF1C1C1E)
        val CardSecondary = Color(0xFF2C2C2E)

        /** Convx dark system background is true black. */
        val SystemBackgroundDark = Color(0xFF000000)
        val SystemBackgroundLight = Color(0xFFFFFFFF)
        val SecondarySystemBackgroundDark = Color(0xFF1C1C1E)
        val SecondarySystemBackgroundLight = Color(0xFFF2F2F7)

        val LabelDark = Color(0xFFFFFFFF)
        val LabelLight = Color(0xFF000000)
        val SecondaryLabelDark = Color(0xFFA1A1AA)
        val SecondaryLabelLight = Color(0x993C3C43)

        val SeparatorDark = Color(0x99545458)
        val SeparatorLight = Color(0x493C3C43)

        // iOS system accents, used by badges, like state and destructive actions.
        val SystemRedDark = Color(0xFFFF453A)
        val SystemGreenDark = Color(0xFF30D158)
        val SystemBlueDark = Color(0xFF0A84FF)
        val SystemOrangeDark = Color(0xFFFF9F0A)
        val SystemPinkDark = Color(0xFFFF375F)
    }

    /** Convx layout metrics, in dp. */
    object Metrics {
        val ContentGutter: Dp = 20.dp
        val SectionGap: Dp = 24.dp
        val ItemGap: Dp = 16.dp
        val TextGap: Dp = 2.dp

        val ArtworkCorner: Dp = 8.dp
        val CardCorner: Dp = 14.dp
        val LargeCardCorner: Dp = 18.dp
        val GroupedCorner: Dp = 26.dp
        val SheetCorner: Dp = 38.dp

        val TabBarHeight: Dp = 56.dp
        val TabBarMargin: Dp = 12.dp
        val ListRowInset: Dp = 16.dp
        val IconTileSize: Dp = 29.dp
        val IconTileRadius: Dp = 7.dp

        val MiniPlayerHeight: Dp = 64.dp
        val MiniPlayerArtworkSize: Dp = 38.dp
        val MiniPlayerControlSize: Dp = 36.dp
    }

    /**
     * Convx's navigation capsule: a continuous (G2) capsule, not a plain
     * rounded rectangle. Material's shape system only needs the corner
     * fraction here because the dock is a pill.
     */
    val NavCapsule = RoundedCornerShape(CornerSize(50))

    /** Convx's grouped-content shape used for lists and settings sections. */
    val GroupedList = RoundedCornerShape(Metrics.GroupedCorner)
    val Sheet = RoundedCornerShape(Metrics.SheetCorner)

    /** Shared timing and curves for navigation, artwork morphs and selection motion. */
    object Motion {
        const val ArtworkMillis = 350
        const val PushMillis = 260
        const val PageEnterMillis = 300
        const val PageExitMillis = 220
        const val PlayerMorphEnterMillis = 340
        const val PlayerMorphExitMillis = 260

        /** Convx's push curve: fast out, long settle. */
        val PushEasing: Easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
        val PlayerMorphEasing: Easing = CubicBezierEasing(0.3f, 0.5f, 0.4f, 1f)
    }
}

/**
 * Convx routes the user's accent to interactive elements only and keeps text
 * neutral. This clamps an accent to a legible tone on the current surface
 * instead of letting a pale theme colour wash out labels.
 */
fun convxAccentTextColor(accent: Color, dark: Boolean): Color {
    val luma = 0.2126f * accent.red + 0.7152f * accent.green + 0.0722f * accent.blue
    val min = if (dark) 0.72f else 0.0f
    val max = if (dark) 1f else 0.32f
    if (luma in min..max) return accent
    val target = luma.coerceIn(min, max)
    val shade = if (luma <= 0f) 1f else target / luma
    return Color(
        red = (accent.red * shade).coerceIn(0f, 1f),
        green = (accent.green * shade).coerceIn(0f, 1f),
        blue = (accent.blue * shade).coerceIn(0f, 1f),
        alpha = accent.alpha,
    )
}

/** Immutable bundle for the Convx surfaces applied app-wide. */
@Immutable
data class ConvxSurfaceTokens(
    val background: Color,
    val elevated: Color,
    val card: Color,
    val cardSecondary: Color,
    val secondaryLabel: Color,
    val separator: Color,
)

fun convxSurfaces(dark: Boolean): ConvxSurfaceTokens = if (dark) {
    ConvxSurfaceTokens(
        background = ConvxDesign.Colors.Background,
        elevated = ConvxDesign.Colors.BackgroundElevated,
        card = ConvxDesign.Colors.Card,
        cardSecondary = ConvxDesign.Colors.CardSecondary,
        secondaryLabel = ConvxDesign.Colors.SecondaryLabelDark,
        separator = ConvxDesign.Colors.SeparatorDark,
    )
} else {
    ConvxSurfaceTokens(
        background = ConvxDesign.Colors.SystemBackgroundLight,
        elevated = ConvxDesign.Colors.SecondarySystemBackgroundLight,
        card = ConvxDesign.Colors.SystemBackgroundLight,
        cardSecondary = ConvxDesign.Colors.SecondarySystemBackgroundLight,
        secondaryLabel = ConvxDesign.Colors.SecondaryLabelLight,
        separator = ConvxDesign.Colors.SeparatorLight,
    )
}
