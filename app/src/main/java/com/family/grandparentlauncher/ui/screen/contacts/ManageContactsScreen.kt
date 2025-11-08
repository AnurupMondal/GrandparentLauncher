package com.family.grandparentlauncher.ui.screen.contacts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.ui.components.ContactCard
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import android.widget.Toast
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import coil.compose.AsyncImage

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

@Composable
fun ManageContactsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAddContact: () -> Unit,
    onNavigateToEditContact: (Int) -> Unit,
    viewModel: ManageContactsViewModel = hiltViewModel()
) {
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val filteredDeviceContacts by viewModel.filteredDeviceContacts.collectAsStateWithLifecycle()
    val showContactSelector by viewModel.showContactSelector.collectAsStateWithLifecycle()
    val bulkSelectionMode by viewModel.bulkSelectionMode.collectAsStateWithLifecycle()
    val selectedContactsForDeletion by viewModel.selectedContactsForDeletion.collectAsStateWithLifecycle()
    var contactToDelete by remember { mutableStateOf<Contact?>(null) }
    var showBulkDeleteDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (bulkSelectionMode) {
                        Text("${selectedContactsForDeletion.size} selected")
                    } else {
                        Text("Manage Contacts")
                    }
                },
                navigationIcon = {
                    if (bulkSelectionMode) {
                        IconButton(onClick = { viewModel.toggleBulkSelectionMode() }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel selection")
                        }
                    } else {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (bulkSelectionMode) {
                        // Bulk selection actions
                        IconButton(
                            onClick = {
                                if (selectedContactsForDeletion.size == contacts.size) {
                                    viewModel.deselectAllContactsForDeletion()
                                } else {
                                    viewModel.selectAllContactsForDeletion()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = if (selectedContactsForDeletion.size == contacts.size)
                                    "Deselect all" else "Select all",
                                tint = if (selectedContactsForDeletion.size == contacts.size)
                                    MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        IconButton(
                            onClick = { showBulkDeleteDialog = true },
                            enabled = selectedContactsForDeletion.isNotEmpty()
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete selected",
                                tint = if (selectedContactsForDeletion.isNotEmpty())
                                    MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                    } else {
                        // Normal mode actions
                        TextButton(onClick = { viewModel.toggleBulkSelectionMode() }) {
                            Text("Select")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Import contacts button
                FloatingActionButton(
                    onClick = {
                        // Check contacts permission
                        if (ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.READ_CONTACTS
                            ) == PackageManager.PERMISSION_GRANTED) {
                            // Permission granted, load contacts for selection
                            viewModel.loadDeviceContactsForSelection(
                                onSuccess = {
                                    // Dialog will show automatically due to showContactSelector state
                                },
                                onError = { error ->
                                    Toast.makeText(context, "Error loading contacts: $error", Toast.LENGTH_LONG).show()
                                }
                            )
                        } else {
                            // Request permission
                            if (context is androidx.fragment.app.FragmentActivity) {
                                ActivityCompat.requestPermissions(
                                    context,
                                    arrayOf(android.Manifest.permission.READ_CONTACTS),
                                    1003
                                )
                            }
                            Toast.makeText(context, "Please grant contacts permission to import", Toast.LENGTH_LONG).show()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.secondary
                ) {
                    Text("📥")
                }

                // Add contact button
                FloatingActionButton(onClick = onNavigateToAddContact) {
                    Icon(Icons.Default.Add, contentDescription = "Add Contact")
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(contacts) { contact ->
                ContactListItem(
                    contact = contact,
                    isInBulkMode = bulkSelectionMode,
                    isSelected = selectedContactsForDeletion.contains(contact.id),
                    onEditClick = { onNavigateToEditContact(contact.id) },
                    onDeleteClick = { contactToDelete = contact },
                    onSelectionToggle = { viewModel.toggleContactSelectionForDeletion(contact.id) }
                )
            }
        }
    }
    
    // Single delete confirmation dialog
    contactToDelete?.let { contact ->
        AlertDialog(
            onDismissRequest = { contactToDelete = null },
            title = { Text("Delete Contact") },
            text = { Text("Are you sure you want to delete ${contact.name}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteContact(contact)
                        contactToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { contactToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Bulk delete confirmation dialog
    if (showBulkDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteDialog = false },
            title = { Text("Delete Contacts") },
            text = {
                Text("Are you sure you want to delete ${selectedContactsForDeletion.size} selected contact(s)? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.bulkDeleteContacts(
                            onSuccess = {
                                Toast.makeText(context, "Successfully deleted ${selectedContactsForDeletion.size} contacts", Toast.LENGTH_SHORT).show()
                                showBulkDeleteDialog = false
                            },
                            onError = { error ->
                                Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
                                showBulkDeleteDialog = false
                            }
                        )
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Contact selector dialog
    if (showContactSelector) {
        ContactSelectorDialog(
            deviceContacts = filteredDeviceContacts,
            searchQuery = viewModel.searchQuery.collectAsStateWithLifecycle().value,
            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
            onToggleSelection = { contactId -> viewModel.toggleContactSelection(contactId) },
            onSelectAll = { viewModel.selectAllContacts() },
            onImport = {
                val selectedCount = filteredDeviceContacts.count { it.isSelected }
                viewModel.importSelectedContacts(
                    onSuccess = {
                        Toast.makeText(context, "Successfully imported $selectedCount contacts!", Toast.LENGTH_SHORT).show()
                    },
                    onError = { error ->
                        Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
                    }
                )
            },
            onDismiss = { viewModel.cancelContactSelection() }
        )
    }
}

@Composable
private fun ContactListItem(
    contact: Contact,
    isInBulkMode: Boolean,
    isSelected: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onSelectionToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = isInBulkMode, onClick = onSelectionToggle)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isInBulkMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onSelectionToggle() },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            AsyncImage(
                model = contact.photoUri,
                contentDescription = contact.name,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (!isInBulkMode) {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }

                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
private fun ContactSelectorDialog(
    deviceContacts: List<DeviceContact>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onImport: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Contacts to Import") },
        text = {
            Column {
                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = { Text("Search contacts") },
                    placeholder = { Text("Type name or phone number") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Select All button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val allSelected = deviceContacts.all { it.isSelected }
                    val noneSelected = deviceContacts.none { it.isSelected }
                    TextButton(onClick = onSelectAll) {
                        Text(if (allSelected) "Deselect All" else if (noneSelected) "Select All" else "Toggle All")
                    }

                    val selectedCount = deviceContacts.count { it.isSelected }
                    Text("$selectedCount selected", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Contact list
                LazyColumn(
                    modifier = Modifier.height(300.dp)
                ) {
                    items(deviceContacts) { deviceContact ->
                        ContactSelectionItem(
                            deviceContact = deviceContact,
                            onToggleSelection = { onToggleSelection(deviceContact.id) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            val selectedCount = deviceContacts.count { it.isSelected }
            TextButton(
                onClick = onImport,
                enabled = selectedCount > 0
            ) {
                Text("Import ($selectedCount)")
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
private fun ContactSelectionItem(
    deviceContact: DeviceContact,
    onToggleSelection: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleSelection)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Contact photo
        AsyncImage(
            model = deviceContact.photoUri,
            contentDescription = deviceContact.name,
            modifier = Modifier.size(40.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Contact info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = deviceContact.name,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = deviceContact.phoneNumber,
                style = MaterialTheme.typography.bodySmall,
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

