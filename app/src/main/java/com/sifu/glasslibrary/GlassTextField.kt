package com.sifu.glasslibrary

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/* ----------------------------- Text fields ---------------------------- */

/**
 * BasicTextField wrapped in a glass surface. M3 TextField paints its own
 * opaque container which would hide the refraction, so we own the chrome.
 */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val liquid = LocalLiquidState.current
    Column(modifier) {
        label?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelMedium,
                color = GlassDefaults.contentColorDim,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .glass(
                    liquid,
                    GlassDefaults.Field.copy(
                        frost = if (focused) 10.dp else 6.dp,
                        tint = Color.White.copy(alpha = if (focused) 0.14f else 0.08f),
                    )
                )
                .clip(GlassDefaults.Field.shape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                leading?.let { it(); Spacer8() }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = GlassDefaults.contentColorDim.copy(alpha = 0.5f),
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        textStyle = TextStyle(
                            color = GlassDefaults.contentColor,
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                        ),
                        cursorBrush = SolidColor(Color.White),
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                    )
                }
                trailing?.let { Spacer8(); it() }
            }
        }
    }
}

/** Outlined variant: thinner glass + visible border ring. */
@Composable
fun GlassOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    singleLine: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    val liquid = LocalLiquidState.current
    Column(modifier) {
        label?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelMedium,
                color = GlassDefaults.contentColorDim,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .glass(
                    liquid,
                    GlassDefaults.Field.copy(frost = 3.dp, tint = Color.Transparent)
                )
                .clip(GlassDefaults.Field.shape)
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = Color.White.copy(alpha = if (focused) 0.7f else 0.35f),
                    shape = GlassDefaults.Field.shape,
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            if (value.isEmpty()) {
                Text(
                    placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = GlassDefaults.contentColorDim.copy(alpha = 0.5f),
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = TextStyle(
                    color = GlassDefaults.contentColor,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                ),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
            )
        }
    }
}

@Composable
private fun Spacer8() = Spacer(Modifier.width(8.dp))

/* ------------------------------- Pickers ------------------------------ */

/*
 * Strategy for Date/Time pickers: rebuilding the full calendar grid in glass
 * is not worth it. Instead, host the real M3 picker INSIDE a glass card with
 * transparent picker colors, presented via GlassBottomSheet / GlassAlertDialog
 * (NOT DatePickerDialog — that's a window and kills the refraction).
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassDatePicker(
    state: DatePickerState,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, style = GlassDefaults.Surface.copy(frost = 18.dp)) {
        DatePicker(
            state = state,
            colors = DatePickerDefaults.colors(
                containerColor = Color.Transparent,
                titleContentColor = GlassDefaults.contentColor,
                headlineContentColor = GlassDefaults.contentColor,
                weekdayContentColor = GlassDefaults.contentColorDim,
                dayContentColor = GlassDefaults.contentColor,
                selectedDayContentColor = Color(0xFF0F2027),
                selectedDayContainerColor = Color.White.copy(alpha = 0.85f),
                todayContentColor = Color(0xFF9BE8FF),
                todayDateBorderColor = Color(0xFF9BE8FF),
                yearContentColor = GlassDefaults.contentColor,
                selectedYearContainerColor = Color.White.copy(alpha = 0.85f),
                navigationContentColor = GlassDefaults.contentColor,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassTimePicker(
    state: TimePickerState,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, style = GlassDefaults.Surface.copy(frost = 18.dp)) {
        TimePicker(
            state = state,
            colors = TimePickerDefaults.colors(
                clockDialColor = Color.White.copy(alpha = 0.12f),
                clockDialSelectedContentColor = Color(0xFF0F2027),
                clockDialUnselectedContentColor = GlassDefaults.contentColor,
                selectorColor = Color.White.copy(alpha = 0.85f),
                containerColor = Color.Transparent,
                periodSelectorSelectedContainerColor = Color.White.copy(alpha = 0.30f),
                periodSelectorUnselectedContainerColor = Color.Transparent,
                periodSelectorSelectedContentColor = GlassDefaults.contentColor,
                periodSelectorUnselectedContentColor = GlassDefaults.contentColorDim,
                timeSelectorSelectedContainerColor = Color.White.copy(alpha = 0.30f),
                timeSelectorUnselectedContainerColor = Color.White.copy(alpha = 0.08f),
                timeSelectorSelectedContentColor = GlassDefaults.contentColor,
                timeSelectorUnselectedContentColor = GlassDefaults.contentColorDim,
            ),
        )
    }
}