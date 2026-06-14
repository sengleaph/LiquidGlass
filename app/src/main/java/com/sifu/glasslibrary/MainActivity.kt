package com.sifu.glasslibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.sifu.glasslibrary.GlassAlertDialog
import com.sifu.glasslibrary.GlassApp
import com.sifu.glasslibrary.GlassBottomSheet
import com.sifu.glasslibrary.GlassButton
import com.sifu.glasslibrary.GlassCard
import com.sifu.glasslibrary.GlassCheckbox
import com.sifu.glasslibrary.GlassLinearProgressIndicator
import com.sifu.glasslibrary.GlassNavItem
import com.sifu.glasslibrary.GlassNavigationBar
import com.sifu.glasslibrary.GlassSegmentedButtonRow
import com.sifu.glasslibrary.GlassSlider
import com.sifu.glasslibrary.GlassSnackbarHost
import com.sifu.glasslibrary.GlassSwitch
import com.sifu.glasslibrary.GlassTextField
import com.sifu.glasslibrary.rememberGlassSnackbarState
import com.sifu.glasslibrary.ui.theme.GlassLibraryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GlassLibraryTheme {
                GlassRoot()
            }
        }
    }
}

/**
 * setContent { GlassRoot() }
 *
 * Layering (bottom -> top), ALL inside one composition:
 *   1. liquefiable background  (inside GlassApp)
 *   2. Voyager TabNavigator / CurrentTab
 *   3. GlassNavigationBar
 *   4. GlassSnackbarHost
 *   5. GlassBottomSheet / GlassAlertDialog overlays
 */
@Composable
fun GlassRoot() {
    GlassApp {
        TabNavigator(HomeTab) {
            val tabNavigator = LocalTabNavigator.current
            val tabs = listOf(HomeTab, ProfileTab, SettingsTab)
            val icons = listOf(Icons.Default.Home, Icons.Default.Person, Icons.Default.Settings)

            var showSheet by remember { mutableStateOf(false) }
            var showDialog by remember { mutableStateOf(false) }
            val snackbar = rememberGlassSnackbarState()

            Box(Modifier.fillMaxSize()) {
                CurrentTab()

                GlassNavigationBar(
                    items = tabs.mapIndexed { i, tab -> GlassNavItem(tab.options.title, icons[i]) },
                    selectedIndex = tabs.indexOf(tabNavigator.current),
                    onSelected = { tabNavigator.current = tabs[it] },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp),
                )

                GlassSnackbarHost(
                    state = snackbar,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 96.dp),
                )

                // Overlays last = drawn on top, still same composition = glass works
                GlassBottomSheet(visible = showSheet, onDismissRequest = { showSheet = false }) {
                    Text("Glass sheet over the live wallpaper", color = androidx.compose.ui.graphics.Color.White)
                    GlassButton(onClick = { showSheet = false }, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Close")
                    }
                }
                BackHandler(showSheet || showDialog) {
                    showSheet = false; showDialog = false
                }
                GlassAlertDialog(
                    visible = showDialog,
                    onDismissRequest = { showDialog = false },
                    title = "Confirm",
                    text = "Liquid glass dialog — no window, full refraction.",
                    confirmLabel = "OK",
                    onConfirm = { showDialog = false; snackbar.show("Confirmed", "Undo") },
                    dismissLabel = "Cancel",
                )
            }
        }
    }
}

/* ----------------------- Voyager tabs (no LiquidState in ctor!) ----------------------- */

object HomeTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(index = 0u, title = "Home") }

    @Composable
    override fun Content() {
        // Reads LocalLiquidState implicitly through every Glass* component.
        var progress by remember { mutableFloatStateOf(0.6f) }
        var checked by remember { mutableStateOf(true) }
        var on by remember { mutableStateOf(false) }
        var segment by remember { mutableIntStateOf(0) }
        var query by remember { mutableStateOf("") }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            GlassTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search…",
                label = "Glass field",
            )
            GlassSegmentedButtonRow(
                options = listOf("Day", "Week", "Month"),
                selectedIndex = segment,
                onSelected = { segment = it },
            )
            GlassCard {
                Text("Glass card", color = androidx.compose.ui.graphics.Color.White)
                GlassLinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            GlassSlider(value = progress, onValueChange = { progress = it })
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassCheckbox(checked = checked, onCheckedChange = { checked = it })
                GlassSwitch(checked = on, onCheckedChange = { on = it })
            }
            GlassButton(onClick = { /* … */ }) { Text("Action") }
        }
    }
}

object ProfileTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(index = 1u, title = "Profile") }

    @Composable
    override fun Content() = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlassCard { Text("Profile", color = androidx.compose.ui.graphics.Color.White) }
    }
}

object SettingsTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(index = 2u, title = "Settings") }

    @Composable
    override fun Content() = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlassCard { Text("Settings", color = androidx.compose.ui.graphics.Color.White) }
    }
}