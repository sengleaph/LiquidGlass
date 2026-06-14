package com.sifu.glasslibrary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ripple
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Base interactive glass surface. Every clickable component builds on this.
 * Order matters: glass() draws the refraction, clip() bounds the ripple.
 */
@Composable
internal fun GlassClickableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassDefaults.Pill,
    enabled: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable () -> Unit,
) {
    val liquid = LocalLiquidState.current
    Box(
        modifier = modifier
            .glass(liquid, style)
            .clip(style.shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White),
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = contentAlignment,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (enabled) GlassDefaults.contentColor
            else GlassDefaults.contentColor.copy(alpha = 0.4f)
        ) { content() }
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: GlassStyle = GlassDefaults.Pill,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) = GlassClickableSurface(onClick, modifier, style, enabled) {
    ProvideTextStyle(MaterialTheme.typography.labelLarge) {
        Row(
            Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun GlassFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassDefaults.Pill.copy(
        frost = 8.dp,
        refraction = 0.25f,
        curve = 0.5f,
        dispersion = 0.12f,
    ),
    content: @Composable () -> Unit,
) = GlassClickableSurface(onClick, modifier.size(56.dp), style, content = content)

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: GlassStyle = GlassDefaults.Pill,
    content: @Composable () -> Unit,
) = GlassClickableSurface(onClick, modifier.size(44.dp), style, enabled, content = content)

/**
 * Segmented control. One shared glass pill behind the row; the selected
 * segment gets a second, stronger glass layer for the "raised lens" look.
 */
@Composable
fun GlassSegmentedButtonRow(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val liquid = LocalLiquidState.current
    Row(
        modifier
            .glass(liquid, GlassDefaults.Pill.copy(refraction = 0.08f, curve = 0.15f))
            .clip(GlassDefaults.Pill.shape)
            .padding(4.dp)
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val segmentModifier = Modifier
                .weight(1f)
                .let {
                    if (selected) it.glass(
                        liquid,
                        GlassDefaults.Pill.copy(
                            refraction = 0.3f, curve = 0.5f,
                            tint = Color.White.copy(alpha = 0.18f),
                        )
                    ) else it
                }
                .clip(GlassDefaults.Pill.shape)
                .clickable { onSelected(index) }
            Box(segmentModifier, contentAlignment = Alignment.Center) {
                androidx.compose.material3.Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) GlassDefaults.contentColor else GlassDefaults.contentColorDim,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
}