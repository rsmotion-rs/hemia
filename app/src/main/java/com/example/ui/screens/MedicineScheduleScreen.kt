package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MealInstruction
import com.example.model.MedicineItem
import com.example.model.TimeSlot
import com.example.notifications.MedicineReminderScheduler
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.AccentMedicine
import com.example.ui.theme.AccentMedicineDeep
import com.example.ui.theme.LocalHemiaGlass
import com.example.ui.theme.LocalReducedMotion
import java.util.Locale

@Composable
fun MedicineScheduleScreen(
    medicines: List<MedicineItem>,
    takenIdsToday: Set<String>,
    onToggleDose: (String) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (MedicineItem) -> Unit,
    contentPadding: PaddingValues,
) {
    val glass = LocalHemiaGlass.current
    val context = LocalContext.current
    var hasNotifPermission by remember {
        mutableStateOf(MedicineReminderScheduler.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val groupedMedicines by remember(medicines) {
        derivedStateOf {
            TimeSlot.entries.mapNotNull { slot ->
                val list = medicines.filter { it.timeSlot == slot }
                    .sortedBy { it.minutesOfDay }
                if (list.isEmpty()) null else slot to list
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "schedule_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Medicine Schedule",
                            style = MaterialTheme.typography.headlineMedium,
                            color = glass.ink,
                        )
                        val taken = medicines.count { it.id in takenIdsToday }
                        Text(
                            text = if (medicines.isEmpty()) {
                                "Tap Add to build your daily plan"
                            } else {
                                "$taken of ${medicines.size} doses taken today"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.inkSecondary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    GlassPillButton(
                        text = "Add",
                        leadingIcon = Icons.Rounded.Add,
                        onClick = onAddClick,
                        modifier = Modifier.testTag("schedule_add_button"),
                    )
                }
            }

            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item(key = "notif_permission_banner") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        accentGlow = AccentMedicine,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Enable reminders",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Turn on dose reminders",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = glass.ink,
                                )
                                Text(
                                    text = "Allow gentle alerts at your scheduled medicine times.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.inkSecondary,
                                )
                            }
                            TextButton(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.testTag("enable_notifications_button"),
                            ) {
                                Text("Allow")
                            }
                        }
                    }
                }
            }

            if (medicines.isEmpty()) {
                item(key = "empty_meds") {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_hemia_empty_meds_1798140436139)
                    } else {
                        null
                    }
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 28.dp,
                        accentGlow = AccentMedicine,
                        strongFill = true,
                        contentPadding = PaddingValues(24.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_hemia_empty_meds_1798140436139,
                                contentDescription = "No medicines added yet",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(164.dp)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(24.dp)),
                            )
                            Text(
                                text = "Your schedule is clear",
                                style = MaterialTheme.typography.titleLarge,
                                color = glass.ink,
                            )
                            Text(
                                text = "Add prescriptions, vitamins, or supplements with meal timing to track each day effortlessly.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.inkSecondary,
                            )
                            GlassPillButton(
                                text = "Add Your First Medicine",
                                leadingIcon = Icons.Rounded.Add,
                                onClick = onAddClick,
                                modifier = Modifier.testTag("empty_add_medicine_button"),
                            )
                        }
                    }
                }
            } else {
                groupedMedicines.forEach { (slot, itemsInSlot) ->
                    item(key = "slot_${slot.name}") {
                        Text(
                            text = slot.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.inkSecondary,
                            modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                        )
                    }
                    items(
                        items = itemsInSlot,
                        key = { it.id.ifBlank { "${it.name}_${it.minutesOfDay}" } },
                    ) { med ->
                        MedicineRowCard(
                            medicine = med,
                            isTaken = med.id in takenIdsToday,
                            onToggleTaken = { onToggleDose(med.id) },
                            onEdit = { onEditClick(med) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicineRowCard(
    medicine: MedicineItem,
    isTaken: Boolean,
    onToggleTaken: () -> Unit,
    onEdit: () -> Unit,
) {
    val glass = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current

    val checkScale by animateFloatAsState(
        targetValue = if (isTaken) 1.06f else 1f,
        animationSpec = if (reducedMotion) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            )
        },
        label = "dose_check_scale",
    )

    val checkBg by animateColorAsState(
        targetValue = if (isTaken) {
            if (glass.isDark) AccentMedicine else AccentMedicineDeep
        } else {
            Color.Transparent
        },
        label = "dose_check_bg",
    )

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medicine_card_${medicine.id}"),
        cornerRadius = 24.dp,
        accentGlow = if (isTaken) AccentMedicine else null,
        strongFill = isTaken,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Accessible 48dp touch target for check-off circle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = false, radius = 24.dp, color = AccentMedicine),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleTaken()
                        },
                    )
                    .testTag("toggle_dose_${medicine.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .scale(checkScale)
                        .clip(CircleShape)
                        .background(checkBg)
                        .border(
                            width = 2.dp,
                            color = if (isTaken) checkBg else glass.inkMuted.copy(alpha = 0.7f),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isTaken) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Taken",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isTaken) glass.inkMuted else glass.ink,
                    textDecoration = if (isTaken) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = medicine.formattedTime,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (glass.isDark) AccentMedicine else AccentMedicineDeep,
                    )
                    Text(
                        text = "· ${medicine.dosage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.inkSecondary,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = glass.inkMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = medicine.resolvedMeal.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.inkMuted,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (medicine.reminderEnabled) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsOff
                        },
                        contentDescription = if (medicine.reminderEnabled) "Reminder on" else "Reminder off",
                        tint = glass.inkMuted,
                        modifier = Modifier.size(14.dp),
                    )
                }
                if (medicine.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = medicine.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("edit_medicine_${medicine.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit ${medicine.name}",
                    tint = glass.inkSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MedicineEditorBottomSheet(
    existing: MedicineItem?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        name: String,
        dosage: String,
        hour: Int,
        minute: Int,
        mealInstruction: MealInstruction,
        reminderEnabled: Boolean,
        notes: String,
    ) -> Unit,
    onDelete: (String) -> Unit,
) {
    val glass = LocalHemiaGlass.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var dosage by remember(existing) { mutableStateOf(existing?.dosage.orEmpty()) }
    var hour by remember(existing) { mutableIntStateOf(existing?.hour ?: 8) }
    var minute by remember(existing) { mutableIntStateOf(existing?.minute ?: 0) }
    var meal by remember(existing) { mutableStateOf(existing?.resolvedMeal ?: MealInstruction.AFTER_FOOD) }
    var reminderEnabled by remember(existing) { mutableStateOf(existing?.reminderEnabled ?: true) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val formattedTime = remember(hour, minute) {
        val isPm = hour >= 12
        val dispH = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        String.format(Locale.US, "%d:%02d %s", dispH, minute, if (isPm) "PM" else "AM")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (glass.isDark) Color(0xFF18221F) else Color(0xFFF7F5F0),
        contentColor = glass.ink,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (existing == null) "Add Medicine" else "Edit Medicine",
                    style = MaterialTheme.typography.headlineSmall,
                    color = glass.ink,
                )
                if (existing != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_medicine_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete medicine",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) name = it },
                label = { Text("Medicine name") },
                placeholder = { Text("e.g., Vitamin D3, Metformin") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = glass.ink,
                    unfocusedTextColor = glass.ink,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("medicine_name_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { if (it.length <= 40) dosage = it },
                    label = { Text("Dosage") },
                    placeholder = { Text("e.g., 500 mg") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = glass.ink,
                        unfocusedTextColor = glass.ink,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("medicine_dosage_input"),
                )

                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    accentGlow = AccentMedicine,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    onClick = { showTimePicker = true },
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .heightIn(min = 56.dp)
                        .testTag("medicine_time_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Choose time",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.ink,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Meal instruction",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.ink,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MealInstruction.entries.forEach { option ->
                        val selected = option == meal
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.30f else 0.16f)
                                    } else {
                                        glass.cardFillSubtle
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else glass.borderHighlight.copy(alpha = 0.45f),
                                    shape = CircleShape,
                                )
                                .clickable { meal = option }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) {
                                    if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary
                                } else {
                                    glass.inkSecondary
                                },
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily notification reminder",
                        style = MaterialTheme.typography.titleSmall,
                        color = glass.ink,
                    )
                    Text(
                        text = "Send a gentle alert at $formattedTime",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.inkSecondary,
                    )
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    modifier = Modifier.testTag("medicine_reminder_switch"),
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 300) notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("e.g., Drink a full glass of water") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = glass.ink,
                    unfocusedTextColor = glass.ink,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            GlassPillButton(
                text = if (existing == null) "Save Medicine" else "Save Changes",
                enabled = name.isNotBlank() && dosage.isNotBlank(),
                onClick = {
                    onSave(
                        existing?.id,
                        name,
                        dosage,
                        hour,
                        minute,
                        meal,
                        reminderEnabled,
                        notes,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_medicine_button"),
            )
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        hour = pickerState.hour
                        minute = pickerState.minute
                        showTimePicker = false
                    }
                ) { Text("Set Time") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            title = { Text("Choose dose time") },
            text = { TimePicker(state = pickerState) },
        )
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove medicine?") },
            text = { Text("This will remove ${existing.name} and stop its daily reminder.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existing.id)
                    }
                ) { Text("Remove", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Keep") }
            },
        )
    }
}
