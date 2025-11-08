package com.family.grandparentlauncher.ui.screen.setup

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class SetupOption(
    val title: String,
    val subtitle: String? = null,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit,
    val category: SetupCategory = SetupCategory.GENERAL
)

enum class SetupCategory {
    GENERAL, KIOSK_MODE, QUICK_ACTIONS
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SetupModeScreen(
    onNavigateBack: () -> Unit,
    onNavigateToManageContacts: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: SetupModeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var showExitDialog by remember { mutableStateOf(false) }
    var showReEnterDialog by remember { mutableStateOf(false) }

    // Check if kiosk mode is currently exited
    val isKioskModeExited = remember {
        val prefs = context.getSharedPreferences("kiosk_prefs", android.content.Context.MODE_PRIVATE)
        prefs.getBoolean("kiosk_mode_exited", false)
    }


    // Animation states
    val scope = rememberCoroutineScope()
    var startAnimation by remember { mutableStateOf(false) }
    var pressedCardIndex by remember { mutableStateOf<Int?>(null) }

    // Quick settings state
    var voiceFeedbackEnabled by remember { mutableStateOf<Boolean>(viewModel.settingsDataStore.isVoiceFeedbackEnabled()) }
    var darkModeEnabled by remember { mutableStateOf<Boolean>(viewModel.settingsDataStore.isDarkModeEnabled()) }
    var emergencyEnabled by remember { mutableStateOf<Boolean>(viewModel.settingsDataStore.isEmergencyButtonEnabled()) }

    // Start animations on launch
    LaunchedEffect(Unit) {
        delay(100)
        startAnimation = true
    }


    // General setup options
    val generalOptions = listOf(
        SetupOption(
            title = "Manage Contacts",
            subtitle = "Add, edit, or remove contact shortcuts",
            icon = Icons.Default.Person,
            onClick = onNavigateToManageContacts,
            category = SetupCategory.GENERAL
        ),
        SetupOption(
            title = "Adjust Settings",
            subtitle = "Customize display, voice, and system preferences",
            icon = Icons.Default.Settings,
            onClick = onNavigateToSettings,
            category = SetupCategory.GENERAL
        )
    )

    // Quick actions
    val quickActions = listOf(
        SetupOption(
            title = "Voice Feedback",
            subtitle = if (voiceFeedbackEnabled) "Enabled" else "Disabled",
            icon = Icons.Default.Settings,
            onClick = {
                voiceFeedbackEnabled = !voiceFeedbackEnabled
                viewModel.settingsDataStore.setVoiceFeedbackEnabled(voiceFeedbackEnabled)
            },
            category = SetupCategory.QUICK_ACTIONS
        ),
        SetupOption(
            title = "Dark Mode",
            subtitle = if (darkModeEnabled) "Enabled" else "Disabled",
            icon = Icons.Default.Settings,
            onClick = {
                darkModeEnabled = !darkModeEnabled
                viewModel.settingsDataStore.setDarkModeEnabled(darkModeEnabled)
                // Restart activity to apply theme
                (context as? android.app.Activity)?.recreate()
            },
            category = SetupCategory.QUICK_ACTIONS
        ),
        SetupOption(
            title = "Emergency Button",
            subtitle = if (emergencyEnabled) "Visible" else "Hidden",
            icon = Icons.Default.Warning,
            onClick = {
                emergencyEnabled = !emergencyEnabled
                viewModel.settingsDataStore.setEmergencyButtonEnabled(emergencyEnabled)
            },
            category = SetupCategory.QUICK_ACTIONS
        )
    )

    // Kiosk mode options
    val kioskOptions = if (isKioskModeExited) {
        listOf(
            SetupOption(
                title = "Re-enter Kiosk Mode",
                subtitle = "Restore full kiosk restrictions",
                icon = Icons.Default.Lock,
                onClick = { showReEnterDialog = true },
                category = SetupCategory.KIOSK_MODE
            )
        )
    } else {
        listOf(
            SetupOption(
                title = "Exit Kiosk Mode",
                subtitle = "Temporarily disable restrictions",
                icon = Icons.Default.ExitToApp,
                onClick = { showExitDialog = true },
                category = SetupCategory.KIOSK_MODE
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Setup Mode") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Animated Welcome Header
            item {
                AnimatedVisibility(
                    visible = startAnimation,
                    enter = fadeIn(animationSpec = tween(600)) +
                            slideInVertically(initialOffsetY = { -50 }, animationSpec = tween(600))
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(20.dp),
                                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                        )
                                    )
                                )
                        ) {
                            Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Setup Mode Active",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Configure your launcher preferences and manage app behavior",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Status indicator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF4CAF50)) // Green indicator
                                )
                                Text(
                                    text = "Ready to configure",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                            }
                        }
                        }
                    }
                }
            }

            // Quick Actions Section
            item {
                AnimatedVisibility(
                    visible = startAnimation,
                    enter = fadeIn(animationSpec = tween(600, delayMillis = 200)) +
                            slideInVertically(initialOffsetY = { 30 }, animationSpec = tween(600, delayMillis = 200))
                ) {
                    SetupSectionHeader("Quick Actions", "Frequently used toggles")
                }
            }

            itemsIndexed(quickActions) { index, option ->
                AnimatedVisibility(
                    visible = startAnimation,
                    enter = fadeIn(animationSpec = tween(500, delayMillis = 300 + index * 100)) +
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = 300 + index * 100))
                ) {
                    QuickActionCard(
                        option = option,
                        isEnabled = when (option.title) {
                            "Voice Feedback" -> voiceFeedbackEnabled
                            "Dark Mode" -> darkModeEnabled
                            "Emergency Button" -> emergencyEnabled
                            else -> false
                        },
                        isPressed = pressedCardIndex == index,
                        onPress = { pressedCardIndex = index },
                        onRelease = { pressedCardIndex = null }
                    )
                }
            }

            // General Setup Section
            item {
                AnimatedVisibility(
                    visible = startAnimation,
                    enter = fadeIn(animationSpec = tween(600, delayMillis = 600)) +
                            slideInVertically(initialOffsetY = { 30 }, animationSpec = tween(600, delayMillis = 600))
                ) {
                    SetupSectionHeader("Setup & Configuration", "Manage contacts and app settings")
                }
            }

            itemsIndexed(generalOptions) { index, option ->
                AnimatedVisibility(
                    visible = startAnimation,
                    enter = fadeIn(animationSpec = tween(500, delayMillis = 700 + index * 100)) +
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = 700 + index * 100))
                ) {
                    SetupCard(
                        option = option,
                        isPressed = pressedCardIndex == quickActions.size + index,
                        onPress = { pressedCardIndex = quickActions.size + index },
                        onRelease = { pressedCardIndex = null }
                    )
                }
            }

            // Kiosk Mode Section
            item {
                AnimatedVisibility(
                    visible = startAnimation,
                    enter = fadeIn(animationSpec = tween(600, delayMillis = 900)) +
                            slideInVertically(initialOffsetY = { 30 }, animationSpec = tween(600, delayMillis = 900))
                ) {
                    SetupSectionHeader("Kiosk Mode", "Control app restrictions and behavior")
                }
            }

            itemsIndexed(kioskOptions) { index, option ->
                AnimatedVisibility(
                    visible = startAnimation,
                    enter = fadeIn(animationSpec = tween(500, delayMillis = 1000 + index * 100)) +
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = 1000 + index * 100))
                ) {
                    SetupCard(
                        option = option,
                        isPressed = pressedCardIndex == quickActions.size + generalOptions.size + index,
                        onPress = { pressedCardIndex = quickActions.size + generalOptions.size + index },
                        onRelease = { pressedCardIndex = null }
                    )
                }
            }

            // Spacer for bottom padding
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
    
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit Kiosk Mode") },
            text = {
                Text(
                    "Are you sure you want to exit kiosk mode?\n\n" +
                    "This will:\n" +
                    "• Disable all kiosk restrictions\n" +
                    "• Re-enable the status bar\n" +
                    "• Open launcher settings so you can choose your default home app\n\n" +
                    "You'll be prompted to select your preferred launcher app."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (context is android.app.Activity) {
                            viewModel.exitKioskMode(context)
                        }
                        showExitDialog = false
                    }
                ) {
                    Text("Exit & Choose Launcher")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showReEnterDialog) {
        AlertDialog(
            onDismissRequest = { showReEnterDialog = false },
            title = { Text("Re-enter Kiosk Mode") },
            text = {
                Text(
                    "Are you sure you want to re-enter kiosk mode?\n\n" +
                    "This will:\n" +
                    "• Restore all kiosk restrictions\n" +
                    "• Disable status bar pull-down\n" +
                    "• Lock the app in fullscreen mode\n" +
                    "• Set this app as the active launcher\n\n" +
                    "You can exit kiosk mode again from the setup menu."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (context is android.app.Activity) {
                            viewModel.reEnterKioskMode(context)
                        }
                        showReEnterDialog = false
                    }
                ) {
                    Text("Re-enter Kiosk Mode")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReEnterDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Helper composables for the improved setup screen

@Composable
private fun SetupSectionHeader(title: String, subtitle: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )
                        )
                    )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        subtitle?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionCard(
    option: SetupOption,
    isEnabled: Boolean,
    isPressed: Boolean = false,
    onPress: () -> Unit = {},
    onRelease: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressedState.value || isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = if (isPressedState.value || isPressed) 12.dp else 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ),
        onClick = option.onClick,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(16.dp),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isEnabled) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                            )
                        )
                    }
                )
        ) {
            Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isEnabled) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                    )
                                )
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = if (isEnabled)
                            MaterialTheme.colorScheme.onPrimary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isEnabled)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                    option.subtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isEnabled)
                                MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Status indicator and switch
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status dot
                AnimatedVisibility(visible = true) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isEnabled) Color(0xFF4CAF50) // Green
                                else Color(0xFF9E9E9E) // Gray
                            )
                    )
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = null, // Handled by card click
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SetupCard(
    option: SetupOption,
    isPressed: Boolean = false,
    onPress: () -> Unit = {},
    onRelease: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressedState.value || isPressed) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = if (isPressedState.value || isPressed) 8.dp else 2.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
            ),
        onClick = option.onClick,
        shape = RoundedCornerShape(16.dp),
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                option.subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Navigate",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

