package com.sifu.glasslibrary

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/*
 * Tiny controls get a glass CONTAINER, not a refracting check-mark —
 * a 24dp lens over a busy wallpaper is unreadable. The container refracts,
 * the mark stays solid white for contrast.
 */

@Composable
fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val liquid = LocalLiquidState.current
    val tint by animateColorAsState(
        if (checked) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.08f),
        tween(200), label = "checkboxTint",
    )
    Box(
        modifier
            .size(28.dp)
            .glass(
                liquid,
                GlassDefaults.Pill.copy(
                    shape = RoundedCornerShape(8.dp),
                    refraction = if (checked) 0.3f else 0.1f,
                    curve = if (checked) 0.5f else 0.2f,
                    tint = tint,
                )
            )
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun GlassRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val liquid = LocalLiquidState.current
    Box(
        modifier
            .size(28.dp)
            .glass(
                liquid,
                GlassDefaults.Pill.copy(
                    shape = CircleShape,
                    refraction = if (selected) 0.3f else 0.1f,
                    curve = if (selected) 0.55f else 0.2f,
                )
            )
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val liquid = LocalLiquidState.current
    val thumbOffset by animateDpAsState(
        if (checked) 24.dp else 2.dp, tween(200), label = "switchThumb",
    )
    val trackTint by animateColorAsState(
        if (checked) Color(0xFF7CDFFF).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f),
        tween(200), label = "switchTrack",
    )
    Box(
        modifier
            .width(52.dp)
            .height(30.dp)
            .glass(liquid, GlassDefaults.Pill.copy(refraction = 0.08f, tint = trackTint))
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Thumb is its own little liquid lens sliding over the track
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(26.dp)
                .glass(
                    liquid,
                    GlassDefaults.Pill.copy(
                        shape = CircleShape,
                        refraction = 0.4f, curve = 0.7f, dispersion = 0.15f,
                        tint = Color.White.copy(alpha = 0.35f),
                    )
                )
        )
    }
}

@Composable
fun GlassSlider(
    value: Float, // 0f..1f
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    trackHeight: androidx.compose.ui.unit.Dp = 10.dp,
    thumbSize: androidx.compose.ui.unit.Dp = 26.dp,
) {
    val liquid = LocalLiquidState.current
    val density = LocalDensity.current
    var widthPx by remember { mutableFloatStateOf(0f) }

    Box(
        modifier
            .fillMaxWidth()
            .height(thumbSize + 8.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (widthPx > 0f) onValueChange((offset.x / widthPx).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    if (widthPx > 0f) onValueChange((change.position.x / widthPx).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Track
        Box(
            Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .glass(liquid, GlassDefaults.Pill.copy(refraction = 0.05f, curve = 0.1f))
                .clip(RoundedCornerShape(50))
                .androidLayoutWidth { widthPx = it },
        )
        // Active fill
        Box(
            Modifier
                .fillMaxWidth(value.coerceIn(0f, 1f))
                .height(trackHeight)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.45f))
        )
        // Thumb — strongest lens in the kit
        val thumbX = with(density) { (widthPx * value).toDp() } - thumbSize / 2
        Box(
            Modifier
                .offset(x = thumbX.coerceAtLeast(0.dp))
                .size(thumbSize)
                .glass(
                    liquid,
                    GlassDefaults.Pill.copy(
                        shape = CircleShape,
                        refraction = 0.45f, curve = 0.8f, dispersion = 0.18f,
                        tint = Color.White.copy(alpha = 0.30f),
                    )
                )
        )
    }
}

/** Helper: report measured width in px. */
private fun Modifier.androidLayoutWidth(onWidth: (Float) -> Unit): Modifier =
    this.then(
        Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            onWidth(placeable.width.toFloat())
            layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        }
    )