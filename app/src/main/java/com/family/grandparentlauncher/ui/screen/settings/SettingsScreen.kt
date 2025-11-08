package com.family.grandparentlauncher.ui.screen.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.family.grandparentlauncher.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.family.grandparentlauncher.util.ButtonSize
import com.family.grandparentlauncher.util.FontSize
import com.family.grandparentlauncher.util.ScreenTimeout

enum class SettingsTab {
    GENERAL, DISPLAY, VOICE, SECURITY, ADVANCED
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    var selectedTab by remember { mutableStateOf(SettingsTab.GENERAL) }
    var searchQuery by remember { mutableStateOf("") }

    // PIN Setup Dialog State
    var showPINSetupDialog by remember { mutableStateOf(false) }
    var pinCode by remember { mutableStateOf("") }
    var confirmPinCode by remember { mutableStateOf("") }

    // Exit Kiosk Dialog State
    var showExitKioskDialog by remember { mutableStateOf(false) }

    // Voice Settings State
    val voiceFeedbackEnabled by viewModel.voiceFeedbackEnabled.collectAsState()
    val speechRate by viewModel.speechRate.collectAsState()
    val voiceVolume by viewModel.voiceVolume.collectAsState()

    // Display Settings State
    val fontSize by viewModel.fontSize.collectAsState()
    val buttonSize by viewModel.buttonSize.collectAsState()
    val highContrastEnabled by viewModel.highContrastEnabled.collectAsState()

    // Kiosk Mode Settings State
    val autoStartKioskEnabled by viewModel.autoStartKioskEnabled.collectAsState()
    val kioskExitTimeout by viewModel.kioskExitTimeout.collectAsState()

    // Security Settings State
    val pinEnabled by viewModel.pinEnabled.collectAsState()
    val volumeKeysDisabled by viewModel.volumeKeysDisabled.collectAsState()

    // Emergency Settings State
    val emergencyContactName by viewModel.emergencyContactName.collectAsState()
    val emergencyContactNumber by viewModel.emergencyContactNumber.collectAsState()
    val emergencyButtonEnabled by viewModel.emergencyButtonEnabled.collectAsState()

    // WhatsApp Settings State
    val whatsappIntegrationEnabled by viewModel.whatsappIntegrationEnabled.collectAsState()

    // System Settings State
    val screenTimeout by viewModel.screenTimeout.collectAsState()
    val darkModeEnabled by viewModel.darkModeEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search settings...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            // Tab Row
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                modifier = Modifier.fillMaxWidth()
            ) {
                SettingsTab.values().forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Text(
                                text = when (tab) {
                                    SettingsTab.GENERAL -> "General"
                                    SettingsTab.DISPLAY -> "Display"
                                    SettingsTab.VOICE -> "Voice"
                                    SettingsTab.SECURITY -> "Security"
                                    SettingsTab.ADVANCED -> "Advanced"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    SettingsTab.GENERAL -> Icons.Default.Settings
                                    SettingsTab.DISPLAY -> Icons.Default.Settings
                                    SettingsTab.VOICE -> Icons.Default.Settings
                                    SettingsTab.SECURITY -> Icons.Default.Lock
                                    SettingsTab.ADVANCED -> Icons.Default.Build
                                },
                                contentDescription = null
                            )
                        }
                    )
                }
            }

            // Content based on selected tab
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
                when (selectedTab) {
                    SettingsTab.GENERAL -> {
                        generalSettingsItems(
                            viewModel = viewModel,
                            searchQuery = searchQuery,
                            whatsappIntegrationEnabled = whatsappIntegrationEnabled,
                            emergencyButtonEnabled = emergencyButtonEnabled,
                            emergencyContactName = emergencyContactName,
                            emergencyContactNumber = emergencyContactNumber
                        )
                    }
                    SettingsTab.DISPLAY -> {
                        displaySettingsItems(
                            viewModel = viewModel,
                            searchQuery = searchQuery,
                            fontSize = fontSize,
                            buttonSize = buttonSize,
                            highContrastEnabled = highContrastEnabled,
                            darkModeEnabled = darkModeEnabled,
                            screenTimeout = screenTimeout,
                            activity = activity
                        )
                    }
                    SettingsTab.VOICE -> {
                        voiceSettingsItems(
                            viewModel = viewModel,
                            searchQuery = searchQuery,
                            voiceFeedbackEnabled = voiceFeedbackEnabled,
                            speechRate = speechRate,
                            voiceVolume = voiceVolume
                        )
                    }
                    SettingsTab.SECURITY -> {
                        securitySettingsItems(
                            viewModel = viewModel,
                            searchQuery = searchQuery,
                            autoStartKioskEnabled = autoStartKioskEnabled,
                            kioskExitTimeout = kioskExitTimeout,
                            pinEnabled = pinEnabled,
                            volumeKeysDisabled = volumeKeysDisabled,
                            onShowPINSetupDialog = { showPINSetupDialog = true }
                        )
                    }
                    SettingsTab.ADVANCED -> {
                        advancedSettingsItems(
                            viewModel = viewModel,
                            searchQuery = searchQuery,
                            activity = activity,
                            onShowExitKioskDialog = { showExitKioskDialog = true }
                        )
                    }
                }
            }
        }
    }

    // PIN Setup Dialog
    if (showPINSetupDialog) {
        AlertDialog(
            onDismissRequest = { showPINSetupDialog = false },
            title = { Text("Setup PIN Authentication") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Enter a 4-digit PIN code for authentication:")

                    OutlinedTextField(
                        value = pinCode,
                        onValueChange = {
                            if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                pinCode = it
                            }
                        },
                        label = { Text("PIN Code") },
                        placeholder = { Text("Enter 4 digits") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmPinCode,
                        onValueChange = {
                            if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                confirmPinCode = it
                            }
                        },
                        label = { Text("Confirm PIN Code") },
                        placeholder = { Text("Re-enter 4 digits") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (pinCode.isNotEmpty() && confirmPinCode.isNotEmpty()) {
                        if (pinCode.length != 4) {
                            Text(
                                "PIN must be 4 digits",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else if (pinCode != confirmPinCode) {
                            Text(
                                "PIN codes do not match",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            Text(
                                "PIN codes match ✓",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (pinCode.length == 4 && pinCode == confirmPinCode) {
                            viewModel.setPINCode(pinCode)
                            viewModel.setPINEnabled(true)
                            showPINSetupDialog = false
                            pinCode = ""
                            confirmPinCode = ""
                        }
                    },
                    enabled = pinCode.length == 4 && pinCode == confirmPinCode
                ) {
                    Text("Set PIN")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPINSetupDialog = false
                        pinCode = ""
                        confirmPinCode = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Tab-specific composables
private fun LazyListScope.generalSettingsItems(
    viewModel: SettingsViewModel,
    searchQuery: String,
    whatsappIntegrationEnabled: Boolean,
    emergencyButtonEnabled: Boolean,
    emergencyContactName: String,
    emergencyContactNumber: String
) {
    val items = listOf(
        "WhatsApp Integration" to "Show WhatsApp video call button on main screen",
        "Emergency Button" to "Show emergency call button on main screen",
        "Emergency Contact Name" to "Name for emergency contact",
        "Emergency Contact Number" to "Phone number for emergency contact"
    ).filter { (title, _) ->
        searchQuery.isEmpty() || title.contains(searchQuery, ignoreCase = true)
    }

    if (items.isNotEmpty() || searchQuery.isEmpty()) {
        item {
            SettingsSectionHeader("Communication", "External app integrations and emergency contacts")
        }
    }

    if (searchQuery.isEmpty() || "WhatsApp Integration".contains(searchQuery, ignoreCase = true)) {
        item {
            SwitchSetting(
                title = "WhatsApp Integration",
                subtitle = "Show WhatsApp video call button on main screen",
                checked = whatsappIntegrationEnabled,
                onCheckedChange = { viewModel.setWhatsAppIntegrationEnabled(it) }
            )
        }
    }

    if (searchQuery.isEmpty() || "Emergency Button".contains(searchQuery, ignoreCase = true)) {
        item {
            SwitchSetting(
                title = "Emergency Button",
                subtitle = "Show emergency call button on main screen",
                checked = emergencyButtonEnabled,
                onCheckedChange = { viewModel.setEmergencyButtonEnabled(it) }
            )
        }
    }

    if (searchQuery.isEmpty() || "Emergency Contact Name".contains(searchQuery, ignoreCase = true)) {
        item {
            TextFieldSetting(
                title = "Emergency Contact Name",
                value = emergencyContactName,
                onValueChange = { viewModel.setEmergencyContactName(it) },
                placeholder = "Enter contact name",
                enabled = emergencyButtonEnabled
            )
        }
    }

    if (searchQuery.isEmpty() || "Emergency Contact Number".contains(searchQuery, ignoreCase = true)) {
        item {
            TextFieldSetting(
                title = "Emergency Contact Number",
                value = emergencyContactNumber,
                onValueChange = { viewModel.setEmergencyContactNumber(it) },
                placeholder = "Enter phone number",
                enabled = emergencyButtonEnabled
            )
        }
    }
}

private fun LazyListScope.displaySettingsItems(
    viewModel: SettingsViewModel,
    searchQuery: String,
    fontSize: com.family.grandparentlauncher.util.FontSize,
    buttonSize: com.family.grandparentlauncher.util.ButtonSize,
    highContrastEnabled: Boolean,
    darkModeEnabled: Boolean,
    screenTimeout: com.family.grandparentlauncher.util.ScreenTimeout,
    activity: android.app.Activity?
) {
    if (searchQuery.isEmpty() || "Font Size".contains(searchQuery, ignoreCase = true) ||
        "Button Size".contains(searchQuery, ignoreCase = true) ||
        "High Contrast".contains(searchQuery, ignoreCase = true)) {
        item {
            SettingsSectionHeader("Appearance", "Customize visual elements and accessibility")
        }
    }

    if (searchQuery.isEmpty() || "Font Size".contains(searchQuery, ignoreCase = true)) {
        item {
            DropdownSetting(
                title = "Font Size",
                selectedValue = fontSize,
                options = com.family.grandparentlauncher.util.FontSize.values().toList(),
                onValueChange = { viewModel.setFontSize(it, activity) },
                displayText = { it.name.replace("_", " ").lowercase().replaceFirstChar { char -> char.uppercase() } }
            )
        }
    }

    if (searchQuery.isEmpty() || "Button Size".contains(searchQuery, ignoreCase = true)) {
        item {
            DropdownSetting(
                title = "Button Size",
                selectedValue = buttonSize,
                options = com.family.grandparentlauncher.util.ButtonSize.values().toList(),
                onValueChange = { viewModel.setButtonSize(it, activity) },
                displayText = { it.name.replace("_", " ").lowercase().replaceFirstChar { char -> char.uppercase() } }
            )
        }
    }

    if (searchQuery.isEmpty() || "High Contrast".contains(searchQuery, ignoreCase = true)) {
        item {
            SwitchSetting(
                title = "High Contrast Mode",
                subtitle = "Increase contrast for better visibility",
                checked = highContrastEnabled,
                onCheckedChange = { viewModel.setHighContrastEnabled(it, activity) }
            )
        }
    }

    if (searchQuery.isEmpty() || "Dark Mode".contains(searchQuery, ignoreCase = true) ||
        "Screen Timeout".contains(searchQuery, ignoreCase = true)) {
        item {
            SettingsSectionHeader("System", "Device-level settings and preferences")
        }
    }

    if (searchQuery.isEmpty() || "Dark Mode".contains(searchQuery, ignoreCase = true)) {
        item {
            SwitchSetting(
                title = "Dark Mode",
                subtitle = "Switch between light and dark themes",
                checked = darkModeEnabled,
                onCheckedChange = { viewModel.setDarkModeEnabled(it, activity) }
            )
        }
    }

    if (searchQuery.isEmpty() || "Screen Timeout".contains(searchQuery, ignoreCase = true)) {
        item {
            DropdownSetting(
                title = "Screen Timeout",
                selectedValue = screenTimeout,
                options = com.family.grandparentlauncher.util.ScreenTimeout.values().toList(),
                onValueChange = { viewModel.setScreenTimeout(it, activity) },
                displayText = {
                    when (it) {
                        com.family.grandparentlauncher.util.ScreenTimeout.ONE_MINUTE -> "1 minute"
                        com.family.grandparentlauncher.util.ScreenTimeout.FIVE_MINUTES -> "5 minutes"
                        com.family.grandparentlauncher.util.ScreenTimeout.TEN_MINUTES -> "10 minutes"
                        com.family.grandparentlauncher.util.ScreenTimeout.THIRTY_MINUTES -> "30 minutes"
                        com.family.grandparentlauncher.util.ScreenTimeout.NEVER -> "Never"
                        else -> it.name
                    }
                }
            )
        }
    }
}

private fun LazyListScope.voiceSettingsItems(
    viewModel: SettingsViewModel,
    searchQuery: String,
    voiceFeedbackEnabled: Boolean,
    speechRate: Float,
    voiceVolume: Int
) {
    if (searchQuery.isEmpty() || "Voice Feedback".contains(searchQuery, ignoreCase = true) ||
        "Speech Rate".contains(searchQuery, ignoreCase = true) ||
        "Voice Volume".contains(searchQuery, ignoreCase = true)) {
        item {
            SettingsSectionHeader("Voice & Audio", "Text-to-speech and audio feedback settings")
        }
    }

    if (searchQuery.isEmpty() || "Voice Feedback".contains(searchQuery, ignoreCase = true)) {
            item {
                SwitchSetting(
                    title = "Voice Feedback",
                    subtitle = "Enable spoken feedback for actions",
                    checked = voiceFeedbackEnabled,
                    onCheckedChange = { viewModel.setVoiceFeedbackEnabled(it) }
                )
        }
            }

    if (searchQuery.isEmpty() || "Speech Rate".contains(searchQuery, ignoreCase = true)) {
            item {
                SliderSetting(
                    title = "Speech Rate",
                    value = speechRate * 100,
                    valueRange = 25f..400f,
                    onValueChange = { viewModel.setSpeechRate(it.toInt()) },
                    enabled = voiceFeedbackEnabled
                )
        }
            }

    if (searchQuery.isEmpty() || "Voice Volume".contains(searchQuery, ignoreCase = true)) {
            item {
                SliderSetting(
                    title = "Voice Volume",
                    value = voiceVolume.toFloat(),
                    valueRange = 0f..100f,
                    onValueChange = { viewModel.setVoiceVolume(it.toInt()) },
                    enabled = voiceFeedbackEnabled
                )
        }
            }

    if (searchQuery.isEmpty() || "Voice Feedback".contains(searchQuery, ignoreCase = true)) {
            item {
            OutlinedButton(
                onClick = { viewModel.testVoiceFeedback() },
                modifier = Modifier.fillMaxWidth(),
                enabled = voiceFeedbackEnabled
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Test Voice Feedback")
            }
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private fun LazyListScope.securitySettingsItems(
    viewModel: SettingsViewModel,
    searchQuery: String,
    autoStartKioskEnabled: Boolean,
    kioskExitTimeout: Int,
    pinEnabled: Boolean,
    volumeKeysDisabled: Boolean,
    onShowPINSetupDialog: () -> Unit
) {
    if (searchQuery.isEmpty() || "PIN".contains(searchQuery, ignoreCase = true) ||
        "Volume Keys".contains(searchQuery, ignoreCase = true)) {
            item {
            SettingsSectionHeader("Authentication", "Security and access control settings")
        }
            }

    if (searchQuery.isEmpty() || "PIN".contains(searchQuery, ignoreCase = true)) {
            item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (!pinEnabled) {
                        onShowPINSetupDialog()
                    } else {
                        viewModel.setPINEnabled(false)
                    }
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "PIN Authentication", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (pinEnabled) "PIN authentication is enabled" else "Use PIN code instead of biometric authentication",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (pinEnabled) {
                            Text(
                                text = "Enabled",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = {
                                if (!pinEnabled) {
                                    onShowPINSetupDialog()
                                } else {
                                    viewModel.setPINEnabled(false)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (pinEnabled) Icons.Default.CheckCircle else Icons.Default.Add,
                                contentDescription = if (pinEnabled) "Disable PIN" else "Setup PIN",
                                tint = if (pinEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (searchQuery.isEmpty() || "Volume Keys".contains(searchQuery, ignoreCase = true)) {
            item {
                SwitchSetting(
                title = "Disable Volume Keys",
                subtitle = "Prevent accidental volume changes",
                checked = volumeKeysDisabled,
                onCheckedChange = { viewModel.setVolumeKeysDisabled(it) }
            )
        }
    }

    if (searchQuery.isEmpty() || "Auto-start Kiosk".contains(searchQuery, ignoreCase = true) ||
        "Kiosk Exit Timeout".contains(searchQuery, ignoreCase = true)) {
            item {
            SettingsSectionHeader("Kiosk Mode", "App restriction and security settings")
        }
            }

    if (searchQuery.isEmpty() || "Auto-start Kiosk".contains(searchQuery, ignoreCase = true)) {
            item {
                SwitchSetting(
                    title = "Auto-start Kiosk Mode",
                    subtitle = "Automatically enable kiosk mode on app launch",
                    checked = autoStartKioskEnabled,
                    onCheckedChange = { viewModel.setAutoStartKioskEnabled(it) }
                )
        }
            }

    if (searchQuery.isEmpty() || "Kiosk Exit Timeout".contains(searchQuery, ignoreCase = true)) {
            item {
                SliderSetting(
                    title = "Kiosk Exit Timeout",
                    subtitle = "Minutes before requiring authentication to exit",
                    value = kioskExitTimeout.toFloat(),
                    valueRange = 1f..120f,
                    onValueChange = { viewModel.setKioskExitTimeout(it.toInt()) }
                )
            }
    }
}

private fun LazyListScope.advancedSettingsItems(
    viewModel: SettingsViewModel,
    searchQuery: String,
    activity: android.app.Activity?,
    onShowExitKioskDialog: () -> Unit
) {
            item {
        SettingsSectionHeader("Advanced Options", "Developer and maintenance settings")
            }

            item {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Exit Kiosk Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Exit kiosk mode and restore normal device functionality. Requires administrator privileges.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { onShowExitKioskDialog() },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Text("Exit Kiosk Mode")
                }
            }
        }
            }

            item {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Reset All Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This will reset all settings to their default values. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { /* TODO: Implement reset functionality */ },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset Settings")
                }
            }
        }
            }

            item {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Export Settings",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Export your current settings configuration for backup or transfer to another device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { /* TODO: Implement export functionality */ }
                ) {
                    Text("Export Settings")
                }
            }
        }
            }

            item {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "App Information",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Grandparent Launcher v1.0\nDesigned for simplified smartphone usage",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String, subtitle: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        subtitle?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SwitchSetting(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SliderSetting(
    title: String,
    subtitle: String? = null,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    enabled: Boolean = true
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                       else MaterialTheme.colorScheme.onSurfaceVariant
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = value.toInt().toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun <T> DropdownSetting(
    title: String,
    selectedValue: T,
    options: List<T>,
    onValueChange: (T) -> Unit,
    displayText: (T) -> String
) {
    var showDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDialog = true }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = displayText(selectedValue),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { showDialog = true }) {
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = "Select option"
                )
            }
        }
    }

    // Selection dialog
    if (showDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(title) },
            text = {
                Column {
                    options.forEach { option ->
                        androidx.compose.material3.TextButton(
                            onClick = {
                                onValueChange(option)
                                showDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = displayText(option),
                                color = if (option == selectedValue)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TextFieldSetting(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean = true
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                       else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder) },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
