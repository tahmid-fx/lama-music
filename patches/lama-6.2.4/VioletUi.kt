package com.lastwave.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * v6.2.4 shared purple surfaces. Screens compose these instead of repeating
 * gradients, glass cards and chips, so the identity stays consistent.
 */

/** Vertical purple gradient with two soft ambient glows. */
@Composable
fun VioletBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .background(GlassDesign.AmbientGradient),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0f to GlassDesign.Colors.Magenta.copy(alpha = 0.20f),
                        0.55f to GlassDesign.Colors.Violet.copy(alpha = 0.08f),
                        1f to Color.Transparent,
                        center = Offset(0.82f * 1000f, 0.12f * 1000f),
                        radius = 900f,
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0f to GlassDesign.Colors.AccentBlue.copy(alpha = 0.12f),
                        1f to Color.Transparent,
                        center = Offset(0.05f * 1000f, 0.78f * 1000f),
                        radius = 800f,
                    ),
                ),
        )
    }
}

/** Translucent rounded container with a thin light border. */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(GlassDesign.Radius.Card),
    color: Color = GlassDesign.Colors.Glass,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Box(
        modifier
            .clip(shape)
            .background(color)
            .border(1.dp, GlassDesign.Colors.GlassBorder, shape),
        content = content,
    )
}

/** Pill category chip: gradient when selected, translucent outline when not. */
@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = CircleShape
    Box(
        modifier
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.background(GlassDesign.ChipActive)
                } else {
                    Modifier
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else GlassDesign.Colors.TextSecondary,
            maxLines = 1,
        )
    }
}

/** Colourful action tile: pink/magenta, mint/cyan or blue/violet. */
@Composable
fun GradientActionTile(
    icon: ImageVector,
    label: String,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 92.dp,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(brush)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Section title row: bold white title with an optional "See All" action. */
@Composable
fun VioletSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
) {
    Row(
        modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = GlassDesign.Colors.TextPrimary,
        )
        if (onSeeAll != null) {
            Text(
                "See All",
                style = MaterialTheme.typography.labelMedium,
                color = GlassDesign.Colors.TextSecondary,
                modifier = Modifier.clickable(onClick = onSeeAll),
            )
        }
    }
}

internal fun DrawScope.violetGlow(center: Offset, radius: Float, color: Color, alpha: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to color.copy(alpha = alpha),
            1f to Color.Transparent,
            center = center,
            radius = radius,
        ),
        radius = radius,
    )
}
