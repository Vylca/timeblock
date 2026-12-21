package app.timeblock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.timeblock.data.Block
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val DurationPresets = listOf(15, 30, 45, 60, 90, 120, 180)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BlockEditorSheet(
    existing: Block?,
    date: LocalDate,
    defaultStartMinute: Int,
    onDismiss: () -> Unit,
    onSave: (Block) -> Unit,
    onDelete: (Block) -> Unit,
) {
    val autoFor: (String) -> IconCatalog.Entry = { IconCatalog.suggest(it) ?: IconCatalog.entry(IconCatalog.DEFAULT_KEY) }

    var title by rememberSaveable { mutableStateOf(existing?.title ?: "") }
    var iconKey by rememberSaveable { mutableStateOf(existing?.iconKey ?: IconCatalog.DEFAULT_KEY) }
    var colorIndex by rememberSaveable { mutableIntStateOf(existing?.colorIndex ?: BlockColors.DEFAULT) }
    // "Manual" means the user picked it, so typing a title no longer overrides it.
    var iconManual by rememberSaveable { mutableStateOf(existing != null && existing.iconKey != autoFor(existing.title).key) }
    var colorManual by rememberSaveable { mutableStateOf(existing != null && existing.colorIndex != autoFor(existing.title).colorIndex) }
    var day by rememberSaveable { mutableStateOf(existing?.epochDay ?: date.toEpochDay()) }
    var startMinute by rememberSaveable { mutableIntStateOf(existing?.startMinute ?: defaultStartMinute) }
    var duration by rememberSaveable { mutableIntStateOf(existing?.durationMinutes ?: 60) }

    var showIconPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    fun onTitleChange(value: String) {
        title = value
        val auto = autoFor(value)
        if (!iconManual) iconKey = auto.key
        if (!colorManual) colorIndex = auto.colorIndex
    }

    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (existing == null) focus.requestFocus() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                if (existing == null) "New block" else "Edit block",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(BlockColors[colorIndex])
                        .clickable { showIconPicker = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(IconCatalog.icon(iconKey), contentDescription = "Change icon", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = ::onTitleChange,
                    label = { Text("What?") },
                    placeholder = { Text("Gym, Read, Deep work…") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.weight(1f).focusRequester(focus),
                )
            }

            Section("When") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = { showDatePicker = true },
                        label = { Text(LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("EEE d MMM"))) },
                        leadingIcon = { Icon(Icons.Rounded.Event, null, Modifier.size(18.dp)) },
                    )
                    AssistChip(
                        onClick = { showTimePicker = true },
                        label = { Text(formatMinute(startMinute)) },
                        leadingIcon = { Icon(Icons.Rounded.Schedule, null, Modifier.size(18.dp)) },
                    )
                    Text(
                        "until ${formatMinute(startMinute + duration)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Section("Duration") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DurationPresets.forEach { preset ->
                        FilterChip(
                            selected = duration == preset,
                            onClick = { duration = preset },
                            label = { Text(formatDuration(preset)) },
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { duration = (duration - 5).coerceAtLeast(5) }) {
                        Icon(Icons.Rounded.Remove, "5 minutes less")
                    }
                    Text(formatDuration(duration), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { duration = (duration + 5).coerceAtMost(24 * 60 - startMinute) }) {
                        Icon(Icons.Rounded.Add, "5 minutes more")
                    }
                }
            }

            Section("Color") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BlockColors.all.forEachIndexed { i, c ->
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .then(
                                    if (i == colorIndex) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier,
                                )
                                .clickable { colorIndex = i; colorManual = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (i == colorIndex) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (existing != null) {
                    TextButton(onClick = { onDelete(existing) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        val base = existing ?: Block(title = "", iconKey = "", colorIndex = 0, epochDay = 0, startMinute = 0, durationMinutes = 0)
                        onSave(
                            base.copy(
                                title = title.trim(),
                                iconKey = iconKey,
                                colorIndex = colorIndex,
                                epochDay = day,
                                startMinute = startMinute,
                                durationMinutes = duration,
                            ),
                        )
                    },
                ) { Text("Save") }
            }
        }
    }

    if (showIconPicker) {
        AlertDialog(
            onDismissRequest = { showIconPicker = false },
            title = { Text("Icon") },
            text = {
                LazyVerticalGrid(columns = GridCells.Adaptive(52.dp), modifier = Modifier.heightIn(max = 420.dp)) {
                    items(IconCatalog.entries, key = { it.key }) { entry ->
                        Box(
                            Modifier
                                .padding(4.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (entry.key == iconKey) BlockColors[colorIndex]
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                )
                                .clickable {
                                    iconKey = entry.key
                                    iconManual = true
                                    showIconPicker = false
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                entry.icon,
                                contentDescription = entry.key,
                                tint = if (entry.key == iconKey) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { iconManual = false; onTitleChange(title); showIconPicker = false }) {
                    Text("Auto")
                }
            },
            dismissButton = { TextButton(onClick = { showIconPicker = false }) { Text("Cancel") } },
        )
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(startMinute / 60, startMinute % 60, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    startMinute = state.hour * 60 + state.minute
                    duration = duration.coerceAtMost(24 * 60 - startMinute).coerceAtLeast(5)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } },
        )
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(day).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        day = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) { DatePicker(state = state) }
    }
}

@Composable
private fun Section(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}
