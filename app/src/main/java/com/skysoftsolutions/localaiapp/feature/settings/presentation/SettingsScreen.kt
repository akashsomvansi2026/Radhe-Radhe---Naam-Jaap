package com.skysoftsolutions.localaiapp.feature.settings.presentation

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StarRate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.BuildConfig
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.ThemeMode
import com.skysoftsolutions.localaiapp.core.designsystem.component.ConfirmationDialog
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.LanguageSelector
import com.skysoftsolutions.localaiapp.core.designsystem.component.SadhanaStatCard
import com.skysoftsolutions.localaiapp.core.designsystem.component.ThemeSelector
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SettingsRoute(
    contentPadding: PaddingValues,
    onOpenDrawer: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenBhajans: () -> Unit,
    onOpenPravachan: () -> Unit,
    onOpenRadhaNaam: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupFromUri(uri)
        }
    }

    SettingsScreen(
        uiState = uiState,
        contentPadding = contentPadding,
        onOpenDrawer = onOpenDrawer,
        onSelectLanguage = viewModel::setLanguage,
        onSelectTheme = viewModel::setThemeMode,
        onToggleVibration = viewModel::setVibrationEnabled,
        onToggleSound = viewModel::setSoundEnabled,
        onToggleKeepAwake = viewModel::setKeepScreenAwake,
        onToggleReminders = viewModel::setRemindersEnabled,
        onOpenReminders = onOpenReminders,
        onOpenBhajans = onOpenBhajans,
        onOpenPravachan = onOpenPravachan,
        onOpenRadhaNaam = onOpenRadhaNaam,
        onExportBackup = {
            scope.launch {
                viewModel.createExportFile().onSuccess { file ->
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(sendIntent, "Export Sadhana Backup")
                        )
                    }
                }
            }
        },
        onImportBackup = {
            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        },
        onShareApp = {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "राधे राधे - नाम जप साधना: https://play.google.com/store/apps/details?id=${context.packageName}"
                )
            }
            runCatching {
                context.startActivity(Intent.createChooser(shareIntent, "Share App"))
            }
        },
        onRateApp = {
            val marketIntent = Intent(
                Intent.ACTION_VIEW,
                "market://details?id=${context.packageName}".toUri()
            )
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=${context.packageName}".toUri()
            )
            runCatching { context.startActivity(marketIntent) }
                .onFailure { runCatching { context.startActivity(webIntent) } }
        },
        onResetAllData = viewModel::resetAllData,
        onDismissStatus = viewModel::clearStatusMessage
    )
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    contentPadding: PaddingValues,
    onOpenDrawer: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleKeepAwake: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenBhajans: () -> Unit,
    onOpenPravachan: () -> Unit,
    onOpenRadhaNaam: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onShareApp: () -> Unit,
    onRateApp: () -> Unit,
    onResetAllData: () -> Unit,
    onDismissStatus: () -> Unit
) {
    val colors = RadheTheme.colors
    val prefs = uiState.preferences
    val isHindi = prefs.languageCode == "hi"
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showResetStep1 by remember { mutableStateOf(false) }
    var showResetStep2 by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 24.dp)
    ) {
        DevotionalTopBar(
            title = stringResource(id = R.string.nav_my_sadhana),
            subtitle = if (isHindi) "सेटिंग्स, बैकअप एवं भक्ति" else "Settings, Backup & Devotion",
            onMenuClick = onOpenDrawer,
            rightIcon = Icons.Rounded.Notifications,
            rightIconDescription = stringResource(id = R.string.shortcut_reminder),
            showNotificationBadge = uiState.stats.hasEnabledReminders,
            onRightClick = onOpenReminders
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.statusMessage != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, DevotionalPalette.DivineGold)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.statusMessage,
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textPrimary),
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissStatus) {
                            Text(stringResource(id = R.string.close), color = colors.accentRose)
                        }
                    }
                }
            }

            // Personal Sadhana snapshot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SadhanaStatCard(
                    label = stringResource(id = R.string.stat_total_jaap),
                    value = numberFmt.format(uiState.stats.lifetimeChants),
                    iconVector = Icons.Rounded.AutoAwesome,
                    iconTint = DevotionalPalette.DivineGold,
                    modifier = Modifier.weight(1f)
                )
                SadhanaStatCard(
                    label = stringResource(id = R.string.stat_completed_malas),
                    value = numberFmt.format(uiState.stats.lifetimeMalas),
                    iconPainter = painterResource(id = R.drawable.ic_mala),
                    iconTint = colors.accentRose,
                    modifier = Modifier.weight(1f)
                )
            }

            // Devotional library quick links
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "भक्ति संग्रह एवं स्मरण" else "Devotional Modules",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Notifications,
                        title = stringResource(id = R.string.shortcut_reminder),
                        subtitle = if (isHindi) "प्रातः, सायं व कस्टम रिमाइंडर" else "Morning, evening & custom times",
                        onClick = onOpenReminders
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = stringResource(id = R.string.shortcut_radha_naam),
                        subtitle = if (isHindi) "नाम महिमा एवं साधना विधि" else "Naam Mahima & practice guide",
                        onClick = onOpenRadhaNaam
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.StarRate,
                        title = "${stringResource(id = R.string.shortcut_bhajan)} / ${stringResource(id = R.string.shortcut_pravachan)}",
                        subtitle = if (isHindi) "ऑडियो प्लेयर एवं पसंदीदा" else "Offline Media3 player & favorites",
                        onClick = onOpenBhajans
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = stringResource(id = R.string.shortcut_pravachan),
                        subtitle = if (isHindi) "अधिकृत प्रवचन ऑडियो पुस्तकालय" else "Authorized Pravachan audio library",
                        onClick = onOpenPravachan
                    )
                }
            }

            // Language & Theme
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isHindi) "भाषा और थीम" else "Language & Theme",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    LanguageSelector(
                        selectedLanguageCode = prefs.languageCode,
                        onSelectLanguage = onSelectLanguage
                    )
                    ThemeSelector(
                        selectedMode = prefs.themeMode,
                        onSelectMode = onSelectTheme,
                        labels = mapOf(
                            ThemeMode.LIGHT to if (isHindi) "लाइट" else "Light",
                            ThemeMode.DARK to if (isHindi) "डार्क" else "Dark",
                            ThemeMode.SYSTEM to if (isHindi) "सिस्टम" else "System"
                        )
                    )
                }
            }

            // Chanting Preferences
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "जप प्राथमिकताएं" else "Chanting Preferences",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsSwitchRow(
                        title = if (isHindi) "जप कंपन (Vibration)" else "Chant Vibration",
                        checked = prefs.vibrationEnabled,
                        onCheckedChange = onToggleVibration
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsSwitchRow(
                        title = if (isHindi) "जप ध्वनि (Sound)" else "Bead & Bell Sound",
                        checked = prefs.soundEnabled,
                        onCheckedChange = onToggleSound
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsSwitchRow(
                        title = stringResource(id = R.string.jaap_keep_awake),
                        checked = prefs.keepScreenAwake,
                        onCheckedChange = onToggleKeepAwake
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsSwitchRow(
                        title = if (isHindi) "दैनिक रिमाइंडर सूचना" else "Daily Reminder Notifications",
                        checked = prefs.reminderNotificationsEnabled,
                        onCheckedChange = onToggleReminders
                    )
                }
            }

            // Data Export / Import & App Info
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "डेटा बैकअप और ऐप जानकारी" else "Backup & App Info",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Backup,
                        title = if (isHindi) "साधना डेटा एक्सपोर्ट (JSON)" else "Export Sadhana Backup (JSON)",
                        subtitle = if (isHindi) "अपने जप व इतिहास की बैकअप फ़ाइल सहेजें" else "Save or share local JSON backup",
                        onClick = onExportBackup
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.Download,
                        title = if (isHindi) "साधना डेटा इम्पोर्ट (JSON)" else "Restore Backup (JSON)",
                        subtitle = if (isHindi) "पूर्व सहेजी गई बैकअप फ़ाइल से पुनर्स्थापित करें" else "Restore from a JSON backup file",
                        onClick = onImportBackup
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = if (isHindi) "गोपनीयता नीति (Privacy Policy)" else "Privacy Policy",
                        subtitle = if (isHindi) "100% ऑफ़लाइन डेटा, कोई ट्रैकिंग नहीं" else "100% offline storage, zero tracking",
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = if (isHindi) "ऐप के बारे में एवं अस्वीकरण" else "About App & Disclaimer",
                        subtitle = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        onClick = { showAboutDialog = true }
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.Share,
                        title = if (isHindi) "ऐप साझा करें" else "Share App",
                        subtitle = if (isHindi) "प्रियजनों के साथ नाम जप साझा करें" else "Share with fellow devotees",
                        onClick = onShareApp
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.StarRate,
                        title = if (isHindi) "ऐप को रेटिंग दें" else "Rate App",
                        subtitle = "Google Play",
                        onClick = onRateApp
                    )
                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteForever,
                        title = if (isHindi) "सभी साधना डेटा रीसेट करें" else "Reset All Sadhana Data",
                        subtitle = if (isHindi) "सभी जप, माला और इतिहास मिटाएं" else "Permanently clear all local records",
                        tint = DevotionalPalette.ErrorRed,
                        onClick = { showResetStep1 = true }
                    )
                }
            }

            // Visible disclaimer footer
            Text(
                text = stringResource(id = R.string.independent_disclaimer),
                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = if (isHindi) "गोपनीयता नीति" else "Privacy Policy",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Text(
                    text = if (isHindi) {
                        "• यह ऐप पूर्णतः ऑफ़लाइन कार्य करता है।\n" +
                            "• आपका सभी जप, माला, संकल्प और रिमाइंडर डेटा केवल आपके डिवाइस (Room Database व DataStore) में सुरक्षित रहता है।\n" +
                            "• कोई लॉगिन, कोई विज्ञापन ट्रैकर, और कोई बाहरी डेटा संग्रहण नहीं है।\n" +
                            "• बैकअप एक्सपोर्ट/इम्पोर्ट पूर्णतः आपके नियंत्रण में है।"
                    } else {
                        "• This app works completely offline.\n" +
                            "• All Naam Jaap counts, malas, sankalps, and reminders stay exclusively on your device in local Room and DataStore storage.\n" +
                            "• There is no mandatory login, no ad tracking, and no cloud telemetry.\n" +
                            "• JSON backup export and restore are user-initiated only."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentRose)
                ) {
                    Text(stringResource(id = R.string.close), color = Color.White)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = "${stringResource(id = R.string.app_title_hindi)} (${BuildConfig.VERSION_NAME})",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Text(
                    text = stringResource(id = R.string.independent_disclaimer),
                    style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                )
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentRose)
                ) {
                    Text(stringResource(id = R.string.close), color = Color.White)
                }
            }
        )
    }

    if (showResetStep1) {
        ConfirmationDialog(
            title = if (isHindi) "सभी डेटा रीसेट करें?" else "Reset All Data?",
            message = if (isHindi) {
                "क्या आप सचमुच अपने सभी जप, पूर्ण मालाएं, संकल्प और इतिहास हटाना चाहते हैं?"
            } else {
                "Do you want to delete all recorded chants, malas, sankalps, and history?"
            },
            confirmText = if (isHindi) "आगे बढ़ें" else "Continue",
            cancelText = stringResource(id = R.string.cancel),
            isDestructive = true,
            onConfirm = {
                showResetStep1 = false
                showResetStep2 = true
            },
            onDismiss = { showResetStep1 = false }
        )
    }

    if (showResetStep2) {
        ConfirmationDialog(
            title = if (isHindi) "अंतिम पुष्टि" else "Final Confirmation",
            message = if (isHindi) {
                "यह क्रिया पूर्ववत नहीं की जा सकती। यदि चाहें तो पहले JSON बैकअप एक्सपोर्ट करें। क्या सभी डेटा स्थायी रूप से मिटाएं?"
            } else {
                "This action cannot be undone. Export a JSON backup first if needed. Permanently erase all Sadhana data?"
            },
            confirmText = if (isHindi) "स्थायी रूप से मिटाएं" else "Erase Permanently",
            cancelText = stringResource(id = R.string.cancel),
            isDestructive = true,
            onConfirm = {
                showResetStep2 = false
                onResetAllData()
            },
            onDismiss = { showResetStep2 = false }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = RadheTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accentRose
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color = RadheTheme.colors.accentRose,
    onClick: () -> Unit
) {
    val colors = RadheTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = if (tint == DevotionalPalette.ErrorRed) tint else colors.textPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}
