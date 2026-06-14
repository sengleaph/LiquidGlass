package com.sifu.glasslibrary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class GlassNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * Floating glass pill nav bar. With Voyager:
 *
 * TabNavigator(HomeTab) {
 *   Box(Modifier.fillMaxSize()) {
 *     CurrentTab()
 *     GlassNavigationBar(
 *       items = tabs.map { GlassNavItem(it.options.title, icons[it]!!) },
 *       selectedIndex = tabs.indexOf(LocalTabNavigator.current.current),
 *       onSelected = { tabNavigator.current = tabs[it] },
 *       modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
 *     )
 *   }
 * }
 */
@Composable
fun GlassNavigationBar(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val liquid = LocalLiquidState.current
    Row(
        modifier
            .glass(liquid, GlassDefaults.Bar.copy(shape = RoundedCornerShape(50)))
            .clip(RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            GlassNavSlot(
                item = item,
                selected = index == selectedIndex,
                onClick = { onSelected(index) },
            )
        }
    }
}

@Composable
private fun GlassNavSlot(item: GlassNavItem, selected: Boolean, onClick: () -> Unit) {
    val liquid = LocalLiquidState.current
    Column(
        Modifier
            .let {
                if (selected) it.glass(
                    liquid,
                    GlassDefaults.Pill.copy(
                        refraction = 0.3f, curve = 0.55f, dispersion = 0.12f,
                        tint = Color.White.copy(alpha = 0.18f),
                    )
                ) else it
            }
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            item.icon,
            contentDescription = item.label,
            tint = if (selected) GlassDefaults.contentColor else GlassDefaults.contentColorDim,
            modifier = Modifier.size(24.dp),
        )
        AnimatedVisibility(selected) {
            Text(
                item.label,
                style = MaterialTheme.typography.labelSmall,
                color = GlassDefaults.contentColor,
            )
        }
    }
}

@Composable
fun GlassNavigationRail(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val liquid = LocalLiquidState.current
    Column(
        modifier
            .fillMaxHeight()
            .padding(12.dp)
            .glass(liquid, GlassDefaults.Bar.copy(shape = RoundedCornerShape(28.dp)))
            .clip(RoundedCornerShape(28.dp))
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        header?.invoke(this)
        items.forEachIndexed { index, item ->
            GlassNavSlot(item, index == selectedIndex) { onSelected(index) }
        }
    }
}

/**
 * In-composition drawer (M3's ModalNavigationDrawer is fine since it's not
 * a window, but this variant gives the drawer sheet itself the glass look
 * and pairs with the GlassApp overlay layering).
 */
@Composable
fun GlassModalNavigationDrawer(
    open: Boolean,
    onDismissRequest: () -> Unit,
    drawerContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier.fillMaxSize()) {
        content()
        AnimatedVisibility(open, enter = fadeIn(), exit = fadeOut()) {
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
        AnimatedVisibility(
            visible = open,
            enter = slideInHorizontally { -it } + fadeIn(),
            exit = slideOutHorizontally { -it } + fadeOut(),
        ) {
            val liquid = LocalLiquidState.current
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(300.dp)
                    .padding(12.dp)
                    .glass(
                        liquid,
                        GlassDefaults.Sheet.copy(shape = RoundedCornerShape(28.dp), frost = 16.dp)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .padding(20.dp),
                content = drawerContent,
            )
        }
    }
}

@Composable
fun GlassTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = GlassSegmentedButtonRow(
    options = tabs,
    selectedIndex = selectedIndex,
    onSelected = onSelected,
    modifier = modifier.fillMaxWidth().height(48.dp),
)