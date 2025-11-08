package com.family.grandparentlauncher.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.family.grandparentlauncher.ui.screen.contacts.AddEditContactScreen
import com.family.grandparentlauncher.ui.screen.contacts.ManageContactsScreen
import com.family.grandparentlauncher.ui.screen.dashboard.ContactDashboardScreen
import com.family.grandparentlauncher.ui.screen.settings.SettingsScreen
import com.family.grandparentlauncher.ui.screen.setup.SetupModeScreen

sealed class Screen(val route: String) {
    object ContactDashboard : Screen("contact_dashboard")
    object SetupMode : Screen("setup_mode")
    object ManageContacts : Screen("manage_contacts")
    object Settings : Screen("settings")
    object AddEditContact : Screen("add_edit_contact/{contactId}") {
        fun createRoute(contactId: Int? = null) = if (contactId != null) {
            "add_edit_contact/$contactId"
        } else {
            "add_edit_contact/0"
        }
    }
}

@Composable
fun SetupNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.ContactDashboard.route
    ) {
        composable(Screen.ContactDashboard.route) {
            ContactDashboardScreen(
                onNavigateToSetup = {
                    navController.navigate(Screen.SetupMode.route)
                }
            )
        }

        composable(Screen.SetupMode.route) {
            SetupModeScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToManageContacts = {
                    navController.navigate(Screen.ManageContacts.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.ManageContacts.route) {
            ManageContactsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddContact = {
                    navController.navigate(Screen.AddEditContact.createRoute())
                },
                onNavigateToEditContact = { contactId ->
                    navController.navigate(Screen.AddEditContact.createRoute(contactId))
                }
            )
        }

        composable(Screen.AddEditContact.route) { backStackEntry ->
            val contactIdArg = backStackEntry.arguments?.getString("contactId")?.toIntOrNull() ?: 0
            AddEditContactScreen(
                contactId = if (contactIdArg > 0) contactIdArg else null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}