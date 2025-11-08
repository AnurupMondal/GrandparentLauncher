package com.family.grandparentlauncher.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.family.grandparentlauncher.R
import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.ui.theme.*
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppVideoCallPopup(
    contacts: List<Contact>,
    onDismiss: () -> Unit,
    onVideoCall: (Contact) -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.8f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    GradientSurfaceStart,
                                    GradientSurfaceEnd
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // WhatsApp icon with green background
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            color = Color(0xFF25D366),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    androidx.compose.foundation.Image(
                                        painter = painterResource(id = R.drawable.ic_whatsapp),
                                        contentDescription = "WhatsApp",
                                        modifier = Modifier.size(24.dp),
                                        colorFilter = ColorFilter.tint(Color.White)
                                    )
                                }

                                Column {
                                    Text(
                                        text = "WhatsApp Chat",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Opens contact's WhatsApp chat",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Then tap 📹 in top-right to video call",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // Close button
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    )
                            ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Contact Grid
                        if (contacts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    androidx.compose.foundation.Image(
                                        painter = painterResource(id = R.drawable.ic_person_placeholder),
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        colorFilter = ColorFilter.tint(
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "No contacts available",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Add contacts in setup mode to open WhatsApp chats",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Then tap 📹 to video call",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                contentPadding = PaddingValues(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(contacts) { contact ->
                                    WhatsAppContactCard(
                                        contact = contact,
                                        onClick = {
                                            onVideoCall(contact)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsAppContactCard(
    contact: Contact,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GradientSurfaceStart,
                            GradientSurfaceEnd
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp)
            ) {
                // Contact Photo with WhatsApp video call overlay
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = contact.photoUri,
                        contentDescription = contact.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(id = R.drawable.ic_person_placeholder),
                        error = painterResource(id = R.drawable.ic_person_placeholder),
                        colorFilter = if (contact.photoUri == null) {
                            ColorFilter.tint(MaterialTheme.colorScheme.primary)
                        } else {
                            null
                        }
                    )

                    // Video call icon overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .background(
                                color = Color(0xFF25D366),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Call,
                            contentDescription = "Video Call",
                            modifier = Modifier.size(12.dp),
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Contact Name
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    minLines = 1
                )
            }
        }
    }
}

fun startWhatsAppVideoCall(context: android.content.Context, phoneNumber: String) {
    try {
        // Clean phone number (remove spaces, dashes, etc.)
        val cleanNumber = phoneNumber.replace(Regex("[^\\d+]"), "")

        // Check if WhatsApp is installed (try multiple package names)
        val packageManager = context.packageManager
        val whatsappInstalled = try {
            // Try regular WhatsApp first
            val whatsappInfo = packageManager.getPackageInfo("com.whatsapp", 0)
            android.util.Log.d("WhatsAppCheck", "WhatsApp found: com.whatsapp, version: ${whatsappInfo.versionName}")
            true
        } catch (e: PackageManager.NameNotFoundException) {
            android.util.Log.d("WhatsAppCheck", "com.whatsapp not found: ${e.message}")
            try {
                // Try WhatsApp Business
                val businessInfo = packageManager.getPackageInfo("com.whatsapp.w4b", 0)
                android.util.Log.d("WhatsAppCheck", "WhatsApp Business found: com.whatsapp.w4b, version: ${businessInfo.versionName}")
                true
            } catch (e2: PackageManager.NameNotFoundException) {
                android.util.Log.d("WhatsAppCheck", "com.whatsapp.w4b not found: ${e2.message}")
                // Try to resolve WhatsApp intent as another check
                try {
                    val testIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/1234567890"))
                    val resolved = packageManager.resolveActivity(testIntent, 0)
                    val resolvedResult = resolved != null
                    android.util.Log.d("WhatsAppCheck", "Intent resolution check: $resolvedResult, resolved activity: ${resolved?.activityInfo?.packageName}")
                    resolvedResult
                } catch (e3: Exception) {
                    android.util.Log.d("WhatsAppCheck", "Intent resolution failed: ${e3.message}")
                    false
                }
            }
        } catch (e: Exception) {
            android.util.Log.d("WhatsAppCheck", "Unexpected error during WhatsApp check: ${e.message}")
            // If we get any other exception, try intent resolution as fallback
            try {
                val testIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/1234567890"))
                val resolved = packageManager.resolveActivity(testIntent, 0) != null
                android.util.Log.d("WhatsAppCheck", "Fallback intent resolution check: $resolved")
                resolved
            } catch (fallbackException: Exception) {
                android.util.Log.d("WhatsAppCheck", "Fallback intent resolution failed: ${fallbackException.message}")
                false
            }
        }

        if (whatsappInstalled) {
            // WhatsApp doesn't allow direct video call intents for security reasons
            // The best we can do is open WhatsApp to the contact's chat
            // Then the user can manually tap the video call button

            // Try to determine which WhatsApp package is installed
            val whatsappPackage = try {
                packageManager.getPackageInfo("com.whatsapp", 0)
                "com.whatsapp"
            } catch (e: PackageManager.NameNotFoundException) {
                "com.whatsapp.w4b" // WhatsApp Business
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                // Use the most reliable method to open WhatsApp chat
                data = Uri.parse("https://wa.me/$cleanNumber")
                setPackage(whatsappPackage)
            }

            try {
                context.startActivity(intent)
                Toast.makeText(
                    context,
                    "WhatsApp opened to contact. Tap the video call icon (📹) in the top-right corner to start video call.",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                android.util.Log.d("WhatsAppIntent", "Primary method failed: ${e.message}")
                // If the above fails, try alternative method without setPackage
                try {
                    val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("whatsapp://send?phone=$cleanNumber")
                    }
                    context.startActivity(fallbackIntent)
                    Toast.makeText(
                        context,
                        "WhatsApp opened to contact. Tap the video call icon (📹) in the top-right corner to start video call.",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (fallbackException: Exception) {
                    android.util.Log.d("WhatsAppIntent", "Fallback method failed: ${fallbackException.message}")
                    // If both methods fail, open in browser
                    val browserIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("https://wa.me/$cleanNumber")
                    }
                    context.startActivity(browserIntent)
                    Toast.makeText(
                        context,
                        "Opened WhatsApp Web. Video calls require the WhatsApp app to be installed.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } else {
            // Fallback: Open WhatsApp Web if app not installed
            val browserIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$cleanNumber")
            }
            context.startActivity(browserIntent)

            Toast.makeText(
                context,
                "WhatsApp not installed. Opened WhatsApp Web. Video calls require WhatsApp app.",
                Toast.LENGTH_LONG
            ).show()
        }
    } catch (e: Exception) {
        Toast.makeText(
            context,
            "Unable to open WhatsApp: ${e.message}",
            Toast.LENGTH_LONG
        ).show()
    }
}
