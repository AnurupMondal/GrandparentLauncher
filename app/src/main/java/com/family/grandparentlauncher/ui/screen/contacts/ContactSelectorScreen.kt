package com.family.grandparentlauncher.ui.screen.contacts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.family.grandparentlauncher.ui.screen.contacts.DeviceContact

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ContactSelectorScreen(
    onNavigateBack: () -> Unit,
    viewModel: ManageContactsViewModel = hiltViewModel()
) {
    val deviceContacts by viewModel.deviceContacts.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Contacts to Import") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.cancelContactSelection()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Select All button
                    TextButton(
                        onClick = { viewModel.selectAllContacts() }
                    ) {
                        val allSelected = deviceContacts.all { it.isSelected }
                        val noneSelected = deviceContacts.none { it.isSelected }
                        Text(if (allSelected) "Deselect All" else if (noneSelected) "Select All" else "Toggle All")
                    }

                    // Import button
                    val selectedCount = deviceContacts.count { it.isSelected }
                    TextButton(
                        onClick = {
                            viewModel.importSelectedContacts(
                                onSuccess = {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Successfully imported $selectedCount contacts!",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                    onNavigateBack()
                                },
                                onError = { error ->
                                    android.widget.Toast.makeText(
                                        context,
                                        "Error: $error",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                }
                            )
                        },
                        enabled = selectedCount > 0 && uiState != UiState.Loading
                    ) {
                        if (uiState == UiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Text("Import ($selectedCount)")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        when (uiState) {
            UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(deviceContacts) { deviceContact ->
                        ContactSelectionItem(
                            deviceContact = deviceContact,
                            onToggleSelection = { viewModel.toggleContactSelection(deviceContact.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactSelectionItem(
    deviceContact: DeviceContact,
    onToggleSelection: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleSelection),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Contact photo
            AsyncImage(
                model = deviceContact.photoUri,
                contentDescription = deviceContact.name,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Contact info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deviceContact.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = deviceContact.phoneNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            // Selection checkbox
            Checkbox(
                checked = deviceContact.isSelected,
                onCheckedChange = { onToggleSelection() }
            )
        }
    }
}
