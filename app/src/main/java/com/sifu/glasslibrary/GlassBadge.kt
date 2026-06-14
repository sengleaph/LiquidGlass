package com.sifu.glasslibrary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = Color(0xFFFF5C5C),
) {
    val liquid = LocalLiquidState.current
    Box(
        modifier
            .glass(
                liquid,
                GlassDefaults.Pill.copy(
                    frost = 2.dp,
                    refraction = 0.12f,
                    tint = accent.copy(alpha = 0.35f),
                )
            )
            .clip(GlassDefaults.Pill.shape)
            .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}

/**
 * Track is a glass pill; the progress fill is a brighter glass lens
 * sliding inside it, so the wallpaper refracts through both layers.
 */
@Composable
fun GlassLinearProgressIndicator(
    progress: () -> Float, // 0f..1f
    modifier: Modifier = Modifier,
) {
    val liquid = LocalLiquidState.current
    Box(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .glass(liquid, GlassDefaults.Pill.copy(refraction = 0.06f, curve = 0.1f))
            .clip(GlassDefaults.Pill.shape)
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress().coerceIn(0f, 1f))
                .height(10.dp)
                .glass(
                    liquid,
                    GlassDefaults.Pill.copy(
                        refraction = 0.3f, curve = 0.6f, saturation = 1.4f,
                        tint = Color.White.copy(alpha = 0.30f),
                    )
                )
        )
    }
}

/* ------------------------------ Snackbar ------------------------------ */

class GlassSnackbarState {
    internal var message by mutableStateOf<String?>(null)
    internal var actionLabel by mutableStateOf<String?>(null)
    internal var onAction: (() -> Unit)? = null

    fun show(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        this.message = message
        this.actionLabel = actionLabel
        this.onAction = onAction
    }

    fun dismiss() { message = null }
}

@Composable
fun rememberGlassSnackbarState() = remember { GlassSnackbarState() }

/**
 * Host this at the BOTTOM of GlassApp content (same composition as the
 * liquefiable background) — never inside a Dialog/window or the refraction dies.
 */
@Composable
fun GlassSnackbarHost(
    state: GlassSnackbarState,
    modifier: Modifier = Modifier,
    autoDismissMillis: Long = 3000L,
) {
    val visible = state.message != null
    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(autoDismissMillis)
            state.dismiss()
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        val liquid = LocalLiquidState.current
        Row(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .glass(liquid, GlassDefaults.Surface.copy(shape = RoundedCornerShape(20.dp)))
                .clip(RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                state.message.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = GlassDefaults.contentColor,
                modifier = Modifier.weight(1f),
            )
            state.actionLabel?.let { label ->
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF9BE8FF),
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .clip(GlassDefaults.Pill.shape)
                        .clickable { state.onAction?.invoke(); state.dismiss() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

/* ------------------------------ Tooltip ------------------------------ */

/**
 * IMPORTANT: M3 TooltipBox uses a Popup (separate window) -> liquid() would
 * sample nothing. This anchored, in-composition tooltip keeps the effect.
 * Wrap the anchor; tooltip floats above it inside the same composition.
 */
@Composable
fun GlassTooltipAnchor(
    tooltip: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
    anchor: @Composable () -> Unit,
) {
    Box(modifier) {
        anchor()
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, -120) },
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            val liquid = LocalLiquidState.current
            Box(
                Modifier
                    .glass(
                        liquid,
                        GlassDefaults.Surface.copy(
                            shape = RoundedCornerShape(12.dp),
                            frost = 6.dp,
                            tint = Color.Black.copy(alpha = 0.25f),
                        )
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(tooltip, style = MaterialTheme.typography.bodySmall, color = Color.White)
            }
        }
    }
}