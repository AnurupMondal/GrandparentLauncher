package com.family.grandparentlauncher.ui.screen.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.family.grandparentlauncher.ui.components.ContactCard
import com.family.grandparentlauncher.ui.components.ClockBatteryDisplay
import com.family.grandparentlauncher.util.SettingsDataStore
import android.widget.Toast
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.family.grandparentlauncher.R
import com.family.grandparentlauncher.ui.components.WhatsAppVideoCallPopup
import com.family.grandparentlauncher.ui.components.startWhatsAppVideoCall
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState

@OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

@Composable
fun ContactDashboardScreen(
    onNavigateToSetup: () -> Unit,
    viewModel: ContactDashboardViewModel = hiltViewModel()
) {
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // WhatsApp popup state
    val showWhatsAppPopup = remember { mutableStateOf(false) }

    // PIN authentication state
    val showPINAuthDialog = remember { mutableStateOf(false) }
    val pinAuthError = remember { mutableStateOf<String?>(null) }

    // Missed calls state - force recomposition when updated
    var missedCallsUpdateTrigger by remember { mutableStateOf(0) }

    // Observe settings for UI adjustments
    val fontSize by remember { mutableStateOf(viewModel.getFontSize()) }
    val buttonSize by remember { mutableStateOf(viewModel.getButtonSize()) }

    // Calculate scale factors for contact cards only
    val contactFontScale = remember(fontSize) {
        when (fontSize) {
            com.family.grandparentlauncher.util.FontSize.SMALL -> 0.8f
            com.family.grandparentlauncher.util.FontSize.MEDIUM -> 1.0f
            com.family.grandparentlauncher.util.FontSize.LARGE -> 1.2f
            com.family.grandparentlauncher.util.FontSize.EXTRA_LARGE -> 1.4f
        }
    }

    val contactButtonScaleFactor = remember(buttonSize) {
        when (buttonSize) {
            com.family.grandparentlauncher.util.ButtonSize.SMALL -> 0.8f
            com.family.grandparentlauncher.util.ButtonSize.MEDIUM -> 1.0f
            com.family.grandparentlauncher.util.ButtonSize.LARGE -> 1.2f
            com.family.grandparentlauncher.util.ButtonSize.EXTRA_LARGE -> 1.4f
        }
    }

    // Register broadcast receiver for missed call updates
    val currentViewModel = rememberUpdatedState(viewModel)
    val currentTrigger = rememberUpdatedState(missedCallsUpdateTrigger)

    DisposableEffect(Unit) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context, intent: android.content.Intent) {
                if (intent.action == "com.family.grandparentlauncher.MISSED_CALL_UPDATE") {
                    // Force recomposition to update missed call badges
                    missedCallsUpdateTrigger++
                }
            }
        }

        androidx.core.content.ContextCompat.registerReceiver(
            context,
            receiver,
            android.content.IntentFilter("com.family.grandparentlauncher.MISSED_CALL_UPDATE"),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    Scaffold(
            modifier = Modifier.fillMaxSize(),
            floatingActionButton = {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // WhatsApp Video Call Button
                    if (viewModel.isWhatsAppIntegrationEnabled()) {
                        WhatsAppButton(
                            onClick = { showWhatsAppPopup.value = true },
                            scaleFactor = contactButtonScaleFactor
                        )
                    }

                    // Emergency Button
                    if (viewModel.isEmergencyButtonEnabled()) {
                        EmergencyButton(
                            onClick = { viewModel.onEmergencyButtonClicked() },
                            scaleFactor = contactButtonScaleFactor
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Clock and Battery Display - always visible and static at the top (not affected by settings)
                ClockBatteryDisplay()

                // Scrollable content below the clock/battery display
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f) // Take remaining space
                ) {
                    if (contacts.isEmpty()) {
                        // Empty state - centered in the scrollable area
                        Box(
                            modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(buttonScaleFactor = contactButtonScaleFactor)
                    }
                    } else {
                        // Contact Grid - scrollable below the clock/battery
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(12.dp), // Normal padding since clock is above
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(contacts) { contact ->
                                ContactCard(
                                    contact = contact,
                                    onClick = {
                                        // Check if CALL_PHONE permission is granted
                                        val hasPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            android.Manifest.permission.CALL_PHONE
                                        ) == PackageManager.PERMISSION_GRANTED

                                        if (hasPermission) {
                                            viewModel.onContactClicked(contact)
                                        } else {
                                            // Request permission
                                            if (context is androidx.fragment.app.FragmentActivity) {
                                                ActivityCompat.requestPermissions(
                                                    context,
                                                    arrayOf(android.Manifest.permission.CALL_PHONE),
                                                    1002
                                                )
                                            }
                                            Toast.makeText(context, "Please grant call permission to make calls", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    buttonScaleFactor = contactButtonScaleFactor,
                                    fontScale = contactFontScale,
                                    missedCallCount = viewModel.getMissedCallCount(contact)
                                )
                            }
                        }
                    }

                // Hidden admin area (bottom-right corner) for long press
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(100.dp)
                        .combinedClickable(
                            onLongClick = {
                                // Request authentication before navigating to setup
                                if (context is androidx.fragment.app.FragmentActivity) {
                                    // Check if PIN authentication is enabled
                                    val pinEnabled = viewModel.isPINEnabled()
                                    val hasPIN = viewModel.hasPIN()

                                    if (pinEnabled && hasPIN) {
                                        // Show PIN authentication dialog
                                        showPINAuthDialog.value = true
                                        pinAuthError.value = null
                                    } else {
                                        // Use biometric or default authentication
                                        viewModel.requestAdminAccess(
                                            context,
                                            onSuccess = {
                                                onNavigateToSetup()
                                            },
                                            onError = { error ->
                                                // Show error message
                                                android.widget.Toast.makeText(
                                                    context,
                                                    "Authentication failed: $error",
                                                    android.widget.Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        )
                                    }
                                } else {
                                    // Show error if activity doesn't support fragments
                                    android.widget.Toast.makeText(
                                        context,
                                        "Setup mode not available on this device",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        ) {}
                )
            }
        }

        // WhatsApp Video Call Popup
        if (showWhatsAppPopup.value) {
            WhatsAppVideoCallPopup(
                contacts = contacts,
                onDismiss = { showWhatsAppPopup.value = false },
                onVideoCall = { contact ->
                    startWhatsAppVideoCall(context, contact.phoneNumber)
                    showWhatsAppPopup.value = false
                }
            )
        }

        // PIN Authentication Dialog
        if (showPINAuthDialog.value) {
            PINAuthenticationDialog(
                onDismiss = { showPINAuthDialog.value = false },
                onAuthenticate = { enteredPin ->
                    val isValid = viewModel.verifyPIN(enteredPin)
                    if (isValid) {
                        showPINAuthDialog.value = false
                        onNavigateToSetup()
                    } else {
                        pinAuthError.value = "Incorrect PIN"
                    }
                },
                onReset = {
                    showPINAuthDialog.value = false
                    onNavigateToSetup() // Bypass authentication and go directly to setup
                },
                errorMessage = pinAuthError.value
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PINAuthenticationDialog(
    onDismiss: () -> Unit,
    onAuthenticate: (String) -> Unit,
    onReset: () -> Unit,
    errorMessage: String? = null
) {
    val enteredPin = remember { mutableStateOf("") }
    val showResetDialog = remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enter PIN") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Enter your 4-digit PIN to access setup mode:")

                OutlinedTextField(
                    value = enteredPin.value,
                    onValueChange = { newValue ->
                        if (newValue.length <= 4 && newValue.all { char -> char.isDigit() }) {
                            enteredPin.value = newValue
                        }
                    },
                    label = { Text("PIN") },
                    placeholder = { Text("Enter 4 digits") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Forgot PIN? ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Reset PIN",
                        style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            showResetDialog.value = true
                        }
                    )
                }
            }
        },
        confirmButton = {
            // PIN Reset Dialog
            if (showResetDialog.value) {
                AlertDialog(
                    onDismissRequest = { showResetDialog.value = false },
                    title = { Text("PIN Recovery") },
                    text = {
                        Text("PIN authentication has been temporarily disabled. You can now access setup mode without a PIN. Remember to set a new PIN in settings for security.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showResetDialog.value = false
                                onReset() // Bypass authentication and navigate to setup
                            }
                        ) {
                            Text("Continue")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showResetDialog.value = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            TextButton(
                onClick = {
                    if (enteredPin.value.length == 4) {
                        onAuthenticate(enteredPin.value)
                        enteredPin.value = "" // Clear on attempt
                    }
                },
                enabled = enteredPin.value.length == 4
            ) {
                Text("Authenticate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EmptyState(buttonScaleFactor: Float = 1.0f) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No contacts available.\nPlease add contacts in setup mode.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Test button to check if UI is working
        Button(
            onClick = {
                val dpm = context.getSystemService(android.content.Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
                val adminComponent = android.content.ComponentName(context, com.family.grandparentlauncher.receiver.DeviceAdminReceiver::class.java)
                val isAdminEnabled = dpm.isAdminActive(adminComponent)
                Toast.makeText(context, "Button clicked! Device admin enabled: $isAdminEnabled", Toast.LENGTH_LONG).show()
            },
            modifier = Modifier.scale(buttonScaleFactor)
        ) {
            Text("Check Device Admin")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Button to enable device admin
        Button(
            onClick = {
                try {
                    val intent = android.content.Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                        putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                            android.content.ComponentName(context, com.family.grandparentlauncher.receiver.DeviceAdminReceiver::class.java))
                        putExtra(android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                            "Device admin access is required to enable kiosk mode and prevent users from exiting the app.")
                    }
                    (context as? android.app.Activity)?.startActivityForResult(intent, 1001)
                    Toast.makeText(context, "Opening device admin settings...", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.scale(buttonScaleFactor)
        ) {
            Text("Enable Device Admin")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Button to set as default launcher
        Button(
            onClick = {
                try {
                    val intent = android.content.Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
                    context.startActivity(intent)
                    Toast.makeText(context, "Opening home settings to set default launcher...", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Error opening settings: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.scale(buttonScaleFactor)
        ) {
            Text("Set as Default Launcher")
        }
    }
}

@Composable
private fun WhatsAppButton(onClick: () -> Unit, scaleFactor: Float = 1.0f) {
    FloatingActionButton(
        onClick = {
            try {
                onClick()
            } catch (e: Exception) {
                android.util.Log.e("WhatsAppButton", "Error on WhatsApp button click", e)
            }
        },
        containerColor = Color(0xFF25D366), // WhatsApp green
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(8.dp),
        modifier = Modifier.scale(scaleFactor)
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(id = R.drawable.ic_whatsapp),
            contentDescription = "Open WhatsApp Chat",
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun EmergencyButton(onClick: () -> Unit, scaleFactor: Float = 1.0f) {
    FloatingActionButton(
        onClick = {
            try {
                onClick()
            } catch (e: Exception) {
                android.util.Log.e("EmergencyButton", "Error on emergency button click", e)
                // Show error message to user if possible
            }
        },
        containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
        elevation = FloatingActionButtonDefaults.elevation(8.dp),
        modifier = Modifier.scale(scaleFactor)
    ) {
        androidx.compose.material3.Icon(
            Icons.Default.Call,
            contentDescription = "Emergency Call"
        )
    }
}

