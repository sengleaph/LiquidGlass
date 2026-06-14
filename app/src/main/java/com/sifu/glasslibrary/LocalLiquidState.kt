package com.sifu.glasslibrary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fletchmckee.liquid.LiquidState
import io.github.fletchmckee.liquid.liquefiable
import io.github.fletchmckee.liquid.liquid
import io.github.fletchmckee.liquid.rememberLiquidState

/**
 * Hoisted LiquidState shared across the whole app.
 *
 * RULE: LiquidState is NOT Parcelable -> never pass it through a Voyager
 * Screen constructor. Provide it here, read it with [LocalLiquidState.current]
 * inside any Screen / composable.
 */
val LocalLiquidState = staticCompositionLocalOf<LiquidState> {
    error("LiquidState not provided. Wrap your app in GlassApp { } or provide LocalLiquidState above the Voyager Navigator.")
}

/** Tunable token set for one glass variant. Mirrors LiquidScope properties. */
data class GlassStyle(
    val shape: Shape = RoundedCornerShape(50),
    val frost: Dp = 1.dp,           // API 31+, no-op below
    val refraction: Float = 0f,  // API 33+, no-op below
    val curve: Float = 0.9f,       // API 33+, no-op below
    val edge: Float = .30f,
    val saturation: Float = 1f,
    val dispersion: Float = 0f,  // API 33+, no-op below
    val contrast: Float = 1.0f,
    val tint: Color = Color.White.copy(alpha = 0.05f), // keeps glass visible on API < 31
)

/** Central defaults — tweak once, every component follows. */
object GlassDefaults {
    val Pill = GlassStyle() // buttons, switches, badges, nav pills
    val Surface = GlassStyle(
        shape = RoundedCornerShape(24.dp),
        frost = 0.dp,
        refraction = 0f,
        curve = 0f,
        dispersion = 0.04f,
        tint = Color.White.copy(alpha = 0.05f),
    )
    val Sheet = GlassStyle(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        frost = 0.dp,
        refraction = 0f,
        curve = 0f,
        edge = 0f,
        tint = Color.White.copy(alpha = 0.05f),
    )
    val Bar = GlassStyle(
        shape = RoundedCornerShape(28.dp),
        frost = 0.dp,
        refraction = 0f,
        curve = 0f,
        tint = Color.White.copy(alpha = 0.05f),
    )
    val Field = GlassStyle(
        shape = RoundedCornerShape(16.dp),
        frost = 0.dp,
        refraction = 0f,
        curve = 0f,
        dispersion = 0f,
        tint = Color.White.copy(alpha = 0.05f),
    )

    /** Content color that reads well on top of glass over busy backgrounds. */
    val contentColor = Color.White
    val contentColorDim = Color.White.copy(alpha = 0.7f)
}

/**
 * Apply a liquid glass effect using a [GlassStyle].
 * Non-composable on purpose — pass the state from LocalLiquidState.current.
 */
fun Modifier.glass(state: LiquidState, style: GlassStyle): Modifier = this.liquid(state) {
    shape = style.shape
    frost = style.frost
    refraction = style.refraction
    curve = style.curve
    edge = style.edge
    saturation = style.saturation
    dispersion = style.dispersion
    contrast = style.contrast
    tint = style.tint
}

/**
 * Root container for the whole app.
 *
 * Layer 1: [background] is tagged liquefiable -> this is what every glass
 *          component refracts. Put your wallpaper / scrolling content here.
 * Layer 2: [content] is where Voyager Navigator + all Glass* components live.
 *
 * RULE: liquefiable() and liquid() nodes must live under the same Box.
 */
@Composable
fun GlassApp(
    modifier: Modifier = Modifier,
    background: @Composable BoxScope.(Modifier) -> Unit = { mod ->
        Box(
            mod.background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                )
            )
        )
    },
    content: @Composable BoxScope.() -> Unit,
) {
    val liquidState = rememberLiquidState()
    CompositionLocalProvider(LocalLiquidState provides liquidState) {
        Box(modifier.fillMaxSize()) {
            // Content layer — source pixels
            background(
                Modifier
                    .fillMaxSize()
                    .liquefiable(liquidState)
            )
            // Effect layer — Navigator, glass components, overlays
            content()
        }
    }
}