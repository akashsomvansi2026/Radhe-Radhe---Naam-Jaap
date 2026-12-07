package com.skysoftsolutions.localaiapp.feature.reminder.presentation

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.database.entity.ReminderEntity
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.ConfirmationDialog
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.EmptyState
import com.skysoftsolutions.localaiapp.core.designsystem.component.GoldenGradientButton
import java.util.Locale

@Composable
fun ReminderRoute(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    viewModel: ReminderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissionStates()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ReminderScreen(
        uiState = uiState,
        contentPadding = contentPadding,
        onBackClick = onBackClick,
        onToggleGlobal = viewModel::setGlobalRemindersEnabled,
        onToggleReminder = viewModel::toggleReminder,
        onToggleSound = viewModel::toggleReminderSound,
        onSaveReminder = viewModel::saveReminder,
        onDeleteReminder = viewModel::deleteReminder,
        onSendTestNotification = viewModel::sendTestNotification,
        onPermissionResult = viewModel::refreshPermissionStates
    )
}

@Composable
fun ReminderScreen(
    uiState: ReminderUiState,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onToggleGlobal: (Boolean) -> Unit,
    onToggleReminder: (ReminderEntity, Boolean) -> Unit,
    onToggleSound: (ReminderEntity, Boolean) -> Unit,
    onSaveReminder: (ReminderEntity?, String, Int, Int, Boolean, String) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onSendTestNotification: () -> Unit,
    onPermissionResult: () -> Unit
) {
    val colors = RadheTheme.colors
    val context = LocalContext.current
    val isHindi = uiState.languageCode == "hi"

    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var deletingReminder by remember { mutableStateOf<ReminderEntity?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onPermissionResult()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 24.dp)
    ) {
        DevotionalTopBar(
            title = stringResource(id = R.string.shortcut_reminder),
            subtitle = if (isHindi) "नित्य नाम जप स्मरण" else "Daily Jaap Reminders",
            onBackClick = onBackClick,
            rightIcon = null
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Notification permission warning card (Android 13+ or disabled channel)
            if (!uiState.hasNotificationPermission) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.2.dp, DevotionalPalette.DivineGold),
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = DevotionalPalette.ErrorRed,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "सूचना अनुमति आवश्यक है" else "Notification Permission Needed",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isHindi) {
                                "समय पर नाम जप रिमाइंडर प्राप्त करने के लिए कृपया नोटिफिकेशन की अनुमति दें।"
                            } else {
                                "Grant notification permission so daily Naam Jaap reminders can reach you on time."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Button(
                                    onClick = {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentRose),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(if (isHindi) "अनुमति दें" else "Allow", color = Color.White)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "ऐप सेटिंग्स" else "App Settings",
                                    color = colors.accentRose
                                )
                            }
                        }
                    }
                }
            }

            // Exact alarm status card (Android 12+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !uiState.canScheduleExactAlarms) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shadowElevation = 3.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isHindi) "सटीक अलार्म अनुमति (वैकल्पिक)" else "Exact Alarm Permission (Optional)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isHindi) {
                                "बिना इस अनुमति के भी रिमाइंडर कार्य करेंगे, परंतु बिल्कुल सटीक समय के लिए अलार्म अनुमति दे सकते हैं।"
                            } else {
                                "Reminders still work without this, or grant exact alarm permission for minute-accurate timing."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = "package:${context.packageName}".toUri()
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = if (isHindi) "सटीक अलार्म खोलें" else "Grant Exact Alarm",
                                color = colors.accentRose
                            )
                        }
                    }
                }
            }

            // Master reminder toggle
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = colors.accentRose,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isHindi) "दैनिक रिमाइंडर सक्रिय" else "Daily Reminders Enabled",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (isHindi) "सभी निर्धारित समय पर सूचना पाएं" else "Receive alerts at scheduled times",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                            )
                        }
                    }
                    Switch(
                        checked = uiState.globalRemindersEnabled,
                        onCheckedChange = onToggleGlobal,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.accentRose
                        )
                    )
                }
            }

            GoldenGradientButton(
                text = if (isHindi) "नया रिमाइंडर जोड़ें" else "Add Custom Reminder",
                onClick = {
                    editingReminder = null
                    showAddDialog = true
                },
                showTrailingChevron = false
            )

            // List of reminders
            if (uiState.reminders.isEmpty()) {
                EmptyState(
                    title = if (isHindi) "कोई रिमाइंडर नहीं" else "No Reminders Yet",
                    message = if (isHindi) "प्रातः, सायं या कस्टम रिमाइंडर जोड़ें।" else "Add morning, evening, or custom reminders."
                )
            } else {
                uiState.reminders.forEach { reminder ->
                    ReminderRowCard(
                        reminder = reminder,
                        isHindi = isHindi,
                        globalEnabled = uiState.globalRemindersEnabled,
                        onToggle = { enabled ->
                            if (enabled && !uiState.hasNotificationPermission &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                            ) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onToggleReminder(reminder, enabled)
                        },
                        onToggleSound = { sound -> onToggleSound(reminder, sound) },
                        onEdit = {
                            editingReminder = reminder
                            showAddDialog = true
                        },
                        onDelete = { deletingReminder = reminder }
                    )
                }
            }

            // Preview / Test Notification
            if (uiState.hasNotificationPermission) {
                OutlinedButton(
                    onClick = onSendTestNotification,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = colors.accentRose,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "नमूना सूचना देखें" else "Preview Reminder Notification",
                        color = colors.textPrimary
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        ReminderEditorDialog(
            existing = editingReminder,
            isHindi = isHindi,
            onDismiss = { showAddDialog = false },
            onSave = { label, hour, minute, sound, type ->
                onSaveReminder(editingReminder, label, hour, minute, sound, type)
                showAddDialog = false
            }
        )
    }

    deletingReminder?.let { target ->
        ConfirmationDialog(
            title = if (isHindi) "रिमाइंडर हटाएं?" else "Delete Reminder?",
            message = if (isHindi) {
                "क्या आप \"${target.label}\" को हटाना चाहते हैं?"
            } else {
                "Remove \"${target.label}\"?"
            },
            confirmText = stringResource(id = R.string.delete),
            cancelText = stringResource(id = R.string.cancel),
            isDestructive = true,
            onConfirm = {
                onDeleteReminder(target)
                deletingReminder = null
            },
            onDismiss = { deletingReminder = null }
        )
    }
}

@Composable
private fun ReminderRowCard(
    reminder: ReminderEntity,
    isHindi: Boolean,
    globalEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = RadheTheme.colors
    val timeFormatted = formatReminderTime(reminder.hour, reminder.minute)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(
            1.dp,
            if (reminder.isEnabled && globalEnabled) DevotionalPalette.DivineGold else colors.cardBorder
        ),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = colors.accentRose,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = timeFormatted,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = reminder.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = colors.textSecondary
                            )
                        )
                    }
                }
                Switch(
                    checked = reminder.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.accentRose
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleSound(!reminder.soundEnabled) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (reminder.soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = null,
                        tint = if (reminder.soundEnabled) colors.accentRose else colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (reminder.soundEnabled) {
                            if (isHindi) "ध्वनि चालू" else "Sound On"
                        } else {
                            if (isHindi) "मूक सूचना" else "Silent"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary)
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(id = R.string.delete),
                        tint = DevotionalPalette.ErrorRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderEditorDialog(
    existing: ReminderEntity?,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSave: (label: String, hour: Int, minute: Int, soundEnabled: Boolean, type: String) -> Unit
) {
    val colors = RadheTheme.colors
    var label by remember {
        mutableStateOf(
            existing?.label ?: if (isHindi) "दैनिक नाम जप" else "Daily Naam Jaap"
        )
    }
    var soundEnabled by remember { mutableStateOf(existing?.soundEnabled ?: true) }
    val timePickerState = rememberTimePickerState(
        initialHour = existing?.hour ?: 6,
        initialMinute = existing?.minute ?: 30,
        is24Hour = false
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = {
            Text(
                text = if (existing == null) {
                    if (isHindi) "नया रिमाइंडर" else "New Reminder"
                } else {
                    if (isHindi) "रिमाइंडर संपादित करें" else "Edit Reminder"
                },
                style = MaterialTheme.typography.titleLarge.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    singleLine = true,
                    label = { Text(if (isHindi) "रिमाइंडर नाम" else "Reminder Label") },
                    modifier = Modifier.fillMaxWidth()
                )
                TimePicker(state = timePickerState)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) "सूचना ध्वनि" else "Notification Sound",
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary)
                    )
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { soundEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.accentRose)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val type = existing?.type ?: when {
                        timePickerState.hour < 12 -> "MORNING"
                        timePickerState.hour >= 17 -> "EVENING"
                        else -> "CUSTOM"
                    }
                    onSave(label, timePickerState.hour, timePickerState.minute, soundEnabled, type)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentRose),
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(id = R.string.save), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(id = R.string.cancel), color = colors.textSecondary)
            }
        }
    )
}

private fun formatReminderTime(hour24: Int, minute: Int): String {
    val amPm = if (hour24 < 12) "AM" else "PM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.getDefault(), "%02d:%02d %s", hour12, minute, amPm)
}
