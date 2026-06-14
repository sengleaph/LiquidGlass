package com.sifu.glasslibrary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassDefaults.Surface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val liquid = LocalLiquidState.current
    Column(
        modifier
            .glass(liquid, style)
            .clip(style.shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun GlassDivider(
    modifier: Modifier = Modifier,
    thickness: androidx.compose.ui.unit.Dp = 1.dp,
) = Box(
    modifier
        .fillMaxWidth()
        .height(thickness)
        .background(Color.White.copy(alpha = 0.25f))
)

/* ---------------------------- Bottom Sheet ---------------------------- */

/**
 * M3 ModalBottomSheet renders in its own window -> refraction breaks.
 * This in-composition sheet keeps the glass alive. Place it LAST inside
 * GlassApp content so it draws above the Navigator.
 */
@Composable
fun GlassBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Scrim
    AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
        )
    }
    // Sheet
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(tween(300)) { it } + fadeIn(),
            exit = slideOutVertically(tween(250)) { it } + fadeOut(),
        ) {
            val liquid = LocalLiquidState.current
            Column(
                modifier
                    .fillMaxWidth()
                    .glass(liquid, GlassDefaults.Sheet)
                    .clip(GlassDefaults.Sheet.shape)
                    .padding(top = 12.dp, start = 20.dp, end = 20.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Drag handle
                Box(
                    Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.4f))
                )
                Column(Modifier.padding(top = 16.dp), content = content)
            }
        }
    }
}

/* ---------------------------- Alert Dialog ---------------------------- */

/**
 * In-composition dialog (no window). Same rule as the sheet: render it
 * last inside GlassApp so it sits on top of everything and still refracts.
 * NOTE: back-press must be handled by the caller (BackHandler(visible) { onDismiss() }).
 */
@Composable
fun GlassAlertDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
) {
    AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                ),
            contentAlignment = Alignment.Center,
        ) {
            val liquid = LocalLiquidState.current
            Column(
                modifier
                    .padding(32.dp)
                    .glass(liquid, GlassDefaults.Surface.copy(frost = 16.dp))
                    .clip(GlassDefaults.Surface.shape)
                    // Consume clicks so tapping the dialog doesn't dismiss
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(24.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = GlassDefaults.contentColor)
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlassDefaults.contentColorDim,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                ) {
                    dismissLabel?.let {
                        GlassButton(
                            onClick = onDismissRequest,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        ) { Text(it) }
                    }
                    GlassButton(
                        onClick = onConfirm,
                        style = GlassDefaults.Pill.copy(tint = Color.White.copy(alpha = 0.22f)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    ) { Text(confirmLabel) }
                }
            }
        }
    }
}

/* ------------------------------ Carousel ------------------------------ */

/**
 * Pager-based carousel; each page is a glass card whose refraction/scale
 * intensifies as it settles into center — cheap "liquid lens" feel.
 */
@Composable
fun GlassCarousel(
    itemCount: Int,
    modifier: Modifier = Modifier,
    state: PagerState = rememberPagerState { itemCount },
    itemContent: @Composable (page: Int) -> Unit,
) {
    HorizontalPager(
        state = state,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 48.dp),
        pageSpacing = 12.dp,
    ) { page ->
        val offset = (state.currentPage - page + state.currentPageOffsetFraction).absoluteValue
        val focus = 1f - offset.coerceIn(0f, 1f)
        val liquid = LocalLiquidState.current
        Box(
            Modifier
                .graphicsLayer {
                    val scale = lerp(0.9f, 1f, focus)
                    scaleX = scale; scaleY = scale
                }
                .glass(
                    liquid,
                    GlassDefaults.Surface.copy(
                        refraction = lerp(0.04f, 0.18f, focus),
                        curve = lerp(0.08f, 0.35f, focus),
                        dispersion = lerp(0f, 0.1f, focus),
                    )
                )
                .clip(GlassDefaults.Surface.shape)
        ) { itemContent(page) }
    }
}