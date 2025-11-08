package com.family.grandparentlauncher

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.family.grandparentlauncher.ui.navigation.SetupNavGraph
import com.family.grandparentlauncher.ui.screen.dashboard.ContactDashboardScreen
import com.family.grandparentlauncher.ui.screen.dashboard.ContactDashboardViewModel
import com.family.grandparentlauncher.ui.theme.GrandparentLauncherTheme
import com.family.grandparentlauncher.util.KioskModeManager
import com.family.grandparentlauncher.util.SettingsApplierService
import com.family.grandparentlauncher.util.SettingsDataStore
import com.family.grandparentlauncher.view.StatusBarBlockerView
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var kioskModeManager: KioskModeManager

    @Inject
    lateinit var settingsApplierService: SettingsApplierService

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    private var statusBarBlockerView: StatusBarBlockerView? = null
    private var secondaryBlockerView: StatusBarBlockerView? = null
    private var windowManager: android.view.WindowManager? = null
    private var blockingRunnable: Runnable? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var doubleBlockadeMode = false
    private lateinit var gestureDetector: android.view.GestureDetector

    // Kiosk mode monitoring
    private var kioskMonitorHandler: android.os.Handler? = null
    private val kioskMonitorRunnable = object : Runnable {
        override fun run() {
            // Periodically check and reapply kiosk restrictions
            if (kioskModeManager.isDeviceAdminEnabled() && !isKioskModeExited() && isDefaultLauncher()) {
                try {
                    addStatusBarBlocker()
                    configureSystemUI()
                    android.util.Log.d("MainActivity", "Kiosk restrictions reapplied by periodic monitor")
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Failed to reapply kiosk restrictions in periodic monitor", e)
                }
            }
            // Schedule next check in 30 seconds
            kioskMonitorHandler?.postDelayed(this, 30000)
        }
    }

    // Use SharedPreferences to persist kiosk exit state across activity recreations
    private val prefs by lazy {
        getSharedPreferences("kiosk_prefs", android.content.Context.MODE_PRIVATE)
    }

    private fun isKioskModeExited(): Boolean {
        return prefs.getBoolean("kiosk_mode_exited", false)
    }

    private fun setKioskModeExited(exited: Boolean) {
        prefs.edit().putBoolean("kiosk_mode_exited", exited).apply()
    }

    /**
     * Checks if this app is currently set as the default launcher
     */
    private fun isDefaultLauncher(): Boolean {
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
        intent.addCategory(android.content.Intent.CATEGORY_HOME)
        val resolveInfo = packageManager.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == packageName
    }

    private val deviceAdminLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Check if device admin was enabled after the user returned
        if (kioskModeManager.isDeviceAdminEnabled()) {
            // Mark kiosk setup as completed
            getSharedPreferences("kiosk_setup_prefs", android.content.Context.MODE_PRIVATE)
                .edit()
                .putBoolean("kiosk_setup_completed", true)
                .apply()

            android.widget.Toast.makeText(
                this,
                "Device Administrator enabled! Kiosk protection is now active.",
                android.widget.Toast.LENGTH_LONG
            ).show()

            try {
                // Device admin was enabled, start kiosk mode
                kioskModeManager.startLockTask(this)
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Failed to start lock task mode after device admin enabled", e)
            }

            // Show device owner info if not set
            if (!kioskModeManager.isDeviceOwner()) {
                showDeviceOwnerInfoDialog()
            }
        } else {
            android.widget.Toast.makeText(
                this,
                "Device Administrator not enabled. Kiosk mode requires this permission.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Prompts the user to enable device admin for this app
     * This is required for kiosk mode functionality
     */
    private fun checkAndShowKioskSetup() {
        val prefs = getSharedPreferences("kiosk_setup_prefs", android.content.Context.MODE_PRIVATE)
        val setupCompleted = prefs.getBoolean("kiosk_setup_completed", false)

        if (!setupCompleted && !kioskModeManager.isDeviceAdminEnabled()) {
            // Show kiosk setup dialog on first launch
            showKioskSetupDialog()
        }
    }

    private fun showKioskSetupDialog() {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Enable Kiosk Mode")
            .setMessage(
                "To protect elderly users and prevent accidental access to other apps, " +
                "this launcher needs special permissions.\n\n" +
                "Please enable Device Administrator access for full protection."
            )
            .setPositiveButton("Enable Now") { _, _ ->
                promptEnableDeviceAdmin()
            }
            .setNegativeButton("Later") { dialog, _ ->
                dialog.dismiss()
                // Mark as shown but not completed
                getSharedPreferences("kiosk_setup_prefs", android.content.Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("kiosk_setup_shown", true)
                    .apply()
            }
            .setCancelable(false)
            .create()

        dialog.show()
    }

    private fun showDeviceOwnerInfoDialog() {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Device Owner Setup (Optional)")
            .setMessage(
                "For maximum protection, this app should be set as Device Owner. " +
                "This provides complete kiosk lockdown.\n\n" +
                "⚠️ Note: Device Owner setup requires removing all accounts from your device first.\n\n" +
                "With Device Admin (current): Basic protection with overlays\n" +
                "With Device Owner: Complete lockdown, survives reboots\n\n" +
                "Would you like instructions for Device Owner setup?"
            )
            .setPositiveButton("Show Instructions") { _, _ ->
                showDeviceOwnerInstructions()
            }
            .setNegativeButton("Use Device Admin Only") { dialog, _ ->
                dialog.dismiss()
                android.widget.Toast.makeText(
                    this,
                    "Using Device Admin mode. Some features may be limited.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
            .setNeutralButton("Later") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun showDeviceOwnerInstructions() {
        val instructions = """
        To enable Device Owner mode:

        1. Back up your contacts and data
        2. Go to Settings → Accounts
        3. Remove all Google/other accounts
        4. Restart device
        5. Run this command via ADB:
           adb shell dpm set-device-owner com.family.grandparentlauncher/.receiver.DeviceAdminReceiver

        ⚠️ This will erase contacts from the device.
        Consider using contact sync or manual backup.

        Alternative: Set up contacts within the app instead of using device contacts.
        """.trimIndent()

        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Device Owner Setup Instructions")
            .setMessage(instructions)
            .setPositiveButton("Copy ADB Command") { _, _ ->
                // Copy ADB command to clipboard
                val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("ADB Command",
                    "adb shell dpm set-device-owner com.family.grandparentlauncher/.receiver.DeviceAdminReceiver")
                clipboard.setPrimaryClip(clip)
                android.widget.Toast.makeText(this, "ADB command copied to clipboard", android.widget.Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun showDefaultLauncherPrompt() {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Set as Default Launcher")
            .setMessage(
                "To maintain kiosk mode protection, this app needs to be set as your default launcher.\n\n" +
                "This ensures the app automatically starts when you press the Home button and provides the security features for elderly users.\n\n" +
                "Would you like to set Grandparent Launcher as your default launcher now?"
            )
            .setPositiveButton("Set as Default") { _, _ ->
                promptSetAsDefaultLauncher()
            }
            .setNegativeButton("Later") { dialog, _ ->
                dialog.dismiss()
                android.widget.Toast.makeText(
                    this,
                    "Kiosk mode features may not work properly without setting as default launcher",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
            .setCancelable(false)
            .create()

        dialog.show()
    }

    private fun promptEnableDeviceAdmin() {
        try {
            val intent = android.content.Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            intent.putExtra(
                android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                kioskModeManager.getDeviceAdminComponent()
            )
            intent.putExtra(
                android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Device Administrator access enables kiosk mode to protect users by preventing access to other apps and system settings. This is required for the elderly safety features."
            )
            deviceAdminLauncher.launch(intent)
            android.util.Log.d("MainActivity", "Prompted user to enable device admin")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to prompt for device admin", e)
            // Fallback: show a toast with instructions
            android.widget.Toast.makeText(
                this,
                "Please enable device admin for Grandparent Launcher in Settings > Security > Device administrators",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun startKioskMonitoring() {
        // Stop any existing monitoring
        stopKioskMonitoring()

        // Start new monitoring
        kioskMonitorHandler = android.os.Handler(android.os.Looper.getMainLooper())
        kioskMonitorHandler?.postDelayed(kioskMonitorRunnable, 30000) // Start after 30 seconds
        android.util.Log.d("MainActivity", "Kiosk monitoring started")
    }

    private fun stopKioskMonitoring() {
        kioskMonitorHandler?.removeCallbacks(kioskMonitorRunnable)
        kioskMonitorHandler = null
        android.util.Log.d("MainActivity", "Kiosk monitoring stopped")
    }

    /**
     * Prompts the user to set this app as the default launcher
     * This is called when kiosk mode was previously exited and user wants to re-enter,
     * or when the user changed the default launcher while kiosk mode was supposed to be active
     */
    private fun promptSetAsDefaultLauncher() {
        try {
            val intent = android.content.Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            android.util.Log.d("MainActivity", "Opened home settings for user to set default launcher")

            // Show a helpful toast message
            val message = if (isKioskModeExited()) {
                "Kiosk mode was previously exited. Please select 'Grandparent Launcher' as your default launcher to re-enable kiosk mode."
            } else {
                "Kiosk mode requires this app to be your default launcher. Please select 'Grandparent Launcher' to continue in kiosk mode."
            }
            android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to open home settings", e)
            // Fallback: show a toast with instructions
            android.widget.Toast.makeText(
                this,
                "Please go to Settings > Apps > Default apps > Home app and select Grandparent Launcher",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if this app is currently set as the default launcher
        // If it is, and user previously exited kiosk mode, we should re-enable kiosk mode
        // because the user has explicitly chosen our app as their launcher
        if (isDefaultLauncher() && isKioskModeExited()) {
            android.util.Log.d("MainActivity", "App is default launcher but kiosk mode was exited - clearing exit flag to re-enable kiosk mode")
            setKioskModeExited(false) // Clear the exit flag since user chose our app as launcher
        }

        // Check if this is first launch and show kiosk setup if needed
        checkAndShowKioskSetup()

        // Configure window flags to hide system UI only if in kiosk mode
        // For now, let's not hide system UI immediately to see if the app works
        // configureSystemUI()

        // Check if user has exited kiosk mode previously
        // Don't auto-enter kiosk mode if user explicitly exited

        // Start PhoneStateService for speakerphone functionality regardless of kiosk mode
        // Speakerphone works independently of full kiosk lockdown
        startPhoneStateService()
        android.util.Log.d("MainActivity", "PhoneStateService started for automatic speakerphone")

        // Check kiosk mode activation conditions
        if (kioskModeManager.isDeviceAdminEnabled()) {
            val deviceAdminEnabled = kioskModeManager.isDeviceAdminEnabled()
            val isDeviceOwner = kioskModeManager.isDeviceOwner()
            val kioskExited = isKioskModeExited()
            val isDefault = isDefaultLauncher()

            android.util.Log.d("MainActivity", "Kiosk mode check: DeviceAdmin=$deviceAdminEnabled, DeviceOwner=$isDeviceOwner, KioskExited=$kioskExited, IsDefaultLauncher=$isDefault")

            // Set up lock task packages if we're device owner
            if (isDeviceOwner) {
                val lockTaskSetup = kioskModeManager.setupLockTaskPackages()
                android.util.Log.d("MainActivity", "Lock task packages setup: $lockTaskSetup")
            }

            if (!isKioskModeExited() && isDefaultLauncher()) {
                // Kiosk mode was never exited and app is default launcher - activate immediately
                android.util.Log.d("MainActivity", "Activating kiosk mode - app is default launcher and was never exited")
                try {
                    // Apply kiosk mode restrictions (overlay blocking and system UI)
                    addStatusBarBlocker()
                    configureSystemUI()
                    startKioskMonitoring()

                    // Start lock task mode for full kiosk lockdown
                    if (isDeviceOwner) {
                        kioskModeManager.startLockTask(this)
                        android.util.Log.d("MainActivity", "Lock task mode started for device owner")
                    }

                    android.util.Log.d("MainActivity", "Kiosk mode activated with overlay protection, system UI restrictions, and lock task mode")
                } catch (e: Exception) {
                    // Log error but don't crash the app
                    android.util.Log.e("MainActivity", "Failed to start kiosk mode", e)
                    // Speakerphone service is still running even if kiosk fails
                    android.util.Log.i("MainActivity", "Speakerphone service remains active even without kiosk mode")
                }
            } else if (isKioskModeExited()) {
                // Kiosk mode was previously exited - prompt user to set as default launcher
                // This ensures re-entering kiosk mode requires explicit user consent
                android.util.Log.i("MainActivity", "Kiosk mode was previously exited - prompting user to set as default launcher")
                promptSetAsDefaultLauncher()
            } else {
                // App is not default launcher but kiosk mode was supposed to be active
                // This means user changed default launcher while kiosk mode was active
                // Prompt them to set it back to maintain kiosk mode
                android.util.Log.w("MainActivity", "App is not default launcher but kiosk mode should be active - prompting user to restore it")
                promptSetAsDefaultLauncher()
            }
        } else {
            // Device admin not enabled - speakerphone still works, but no kiosk mode
            android.util.Log.i("MainActivity", "Device admin not enabled - speakerphone active but no kiosk lockdown")
            android.widget.Toast.makeText(
                this,
                "Device admin not enabled. Enable it in Settings > Security > Device administrators for full kiosk mode.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        setContent {
            GrandparentLauncherTheme(
                darkTheme = settingsDataStore.isDarkModeEnabled()
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SetupNavGraph()
                }
            }
        }

        // Initialize gesture detector for activity-level blocking
        gestureDetector = android.view.GestureDetector(this, ActivityGestureListener())

        // Apply all saved settings when the app starts
        settingsApplierService.applyAllSettings(this)
    }

    private fun requestDeviceAdminModern() {
        val intent = Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                ComponentName(this@MainActivity, com.family.grandparentlauncher.receiver.DeviceAdminReceiver::class.java))
            putExtra(android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Device admin access is required to enable kiosk mode and prevent users from exiting the app.")
        }
        deviceAdminLauncher.launch(intent)
    }

    /**
     * Adds a comprehensive overlay view that completely blocks status bar interaction.
     * This creates multiple layers of protection to ensure the status bar cannot be pulled down.
     */
    private fun addStatusBarBlocker() {
        try {
            // Remove existing blocker if present
            removeStatusBarBlocker()

            windowManager = getSystemService(android.content.Context.WINDOW_SERVICE) as android.view.WindowManager

            // Get status bar height dynamically
            val statusBarHeight = getStatusBarHeight()

            val layoutParams = android.view.WindowManager.LayoutParams().apply {
                // Use the most privileged overlay type available for maximum blocking
                type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Try TYPE_SYSTEM_ALERT first (most privileged)
                    try {
                        android.view.WindowManager.LayoutParams::class.java.getDeclaredField("TYPE_SYSTEM_ALERT").getInt(null)
                    } catch (e: Exception) {
                        // Fallback to TYPE_APPLICATION_OVERLAY if TYPE_SYSTEM_ALERT not available
                        android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    }
                } else {
                    @Suppress("DEPRECATION")
                    android.view.WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
                }

                gravity = android.view.Gravity.TOP or android.view.Gravity.START

                // Comprehensive flags to ensure the overlay blocks everything
                flags = (android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                        android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or
                        android.view.WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH)

                // Only cover the status bar area to avoid blocking other touches
                width = android.view.WindowManager.LayoutParams.MATCH_PARENT
                height = (statusBarHeight + 100).coerceAtLeast(150) // Status bar + buffer
                format = android.graphics.PixelFormat.TRANSPARENT

                // Ensure highest priority
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }

            // Set maximum priority outside the apply block
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Try to set system overlay priority
                try {
                    val priorityField = android.view.WindowManager.LayoutParams::class.java.getDeclaredField("privateFlags")
                    priorityField.isAccessible = true
                    val currentFlags = priorityField.getInt(layoutParams)
                    priorityField.setInt(layoutParams, currentFlags or 0x00000010) // SYSTEM_FLAG_HIDE_NON_SYSTEM_OVERLAY_WINDOWS
                } catch (e: Exception) {
                    // Ignore if we can't set priority
                }
            }

            statusBarBlockerView = StatusBarBlockerView(this).apply {
                blockadeCallback = object : StatusBarBlockerView.BlockadeCallback {
                    override fun onMultipleAttemptsDetected() {
                        // Activate double blockade when multiple attempts are detected
                        handler.post { activateDoubleBlockade() }
                    }
                }
            }
            windowManager?.addView(statusBarBlockerView, layoutParams)

            // Force the view to the front and ensure it's active
            statusBarBlockerView?.bringToFront()
            statusBarBlockerView?.requestFocus()

            android.util.Log.d("MainActivity", "Status bar blocker added successfully (height: ${layoutParams.height}px)")
            android.util.Log.w("MainActivity", "🚨 STATUS BAR BLOCKER ACTIVE - Multiple pull attempts will be blocked!")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to add status bar blocker: ${e.message}", e)
        }
    }

    /**
     * Gets the actual status bar height from system resources.
     */
    private fun getStatusBarHeight(): Int {
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resourceId > 0) {
            resources.getDimensionPixelSize(resourceId)
        } else {
            (24 * resources.displayMetrics.density).toInt() // Fallback: 24dp
        }
    }

    /**
     * Activates double blockade mode with a secondary overlay.
     */
    private fun activateDoubleBlockade() {
        if (!doubleBlockadeMode) {
            doubleBlockadeMode = true
            android.util.Log.e("MainActivity", "🚨🚨 DOUBLE BLOCKADE MODE ACTIVATED!")

            // Create secondary blocker with different positioning
            try {
                val statusBarHeight = getStatusBarHeight()
                windowManager = getSystemService(android.content.Context.WINDOW_SERVICE) as android.view.WindowManager

                val layoutParams = android.view.WindowManager.LayoutParams().apply {
                    type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    } else {
                        @Suppress("DEPRECATION")
                        android.view.WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
                    }

                    gravity = android.view.Gravity.TOP or android.view.Gravity.START
                    flags = (android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                            android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)

                    width = android.view.WindowManager.LayoutParams.MATCH_PARENT
                    height = (statusBarHeight + 50).coerceAtLeast(120) // Slightly smaller than primary
                    format = android.graphics.PixelFormat.TRANSPARENT

                    // Different priority to layer on top
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }

                secondaryBlockerView = StatusBarBlockerView(this)
                windowManager?.addView(secondaryBlockerView, layoutParams)

                secondaryBlockerView?.bringToFront()
                secondaryBlockerView?.requestFocus()

                android.util.Log.e("MainActivity", "🚨 Secondary blocker deployed - DOUBLE PROTECTION ACTIVE!")

            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Failed to create secondary blocker: ${e.message}", e)
            }
        }
    }

    /**
     * Removes the status bar blocker view.
     */
    private fun removeStatusBarBlocker() {
        try {
            statusBarBlockerView?.let { view ->
                windowManager?.removeView(view)
                statusBarBlockerView = null
            }
            secondaryBlockerView?.let { view ->
                windowManager?.removeView(view)
                secondaryBlockerView = null
            }
            doubleBlockadeMode = false
            android.util.Log.d("MainActivity", "All status bar blockers removed")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to remove status bar blockers: ${e.message}", e)
        }
    }

    private fun configureSystemUI() {
        // Clear any existing fullscreen flags first
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController?.let { controller ->
            // Keep navigation bars visible to show home button for user access
            // Don't hide navigation bars - users need to see and use the home button
            controller.systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // Window flags to prevent status bar interaction and disable recents
        window.addFlags(
            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
            android.view.WindowManager.LayoutParams.FLAG_SECURE  // Prevent screenshots and recent apps preview
        )

        // Apply aggressive system UI visibility flags
        applyAggressiveSystemUIFlags()

        // Disable notification tray expansion completely
        disableNotificationTray()

        // Force status bar to stay visible but blocked
        ensureStatusBarBlocked()

        // Start periodic re-blocking to ensure it stays active
        startPeriodicReblocking()
    }

    /**
     * Starts the phone state service to monitor calls and enable speakerphone.
     */
    private fun startPhoneStateService() {
        try {
            val serviceIntent = Intent(this, com.family.grandparentlauncher.service.PhoneStateService::class.java)
            startService(serviceIntent)
            android.util.Log.d("MainActivity", "PhoneStateService started")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to start PhoneStateService: ${e.message}", e)
        }
    }

    /**
     * Stops the phone state service.
     */
    private fun stopPhoneStateService() {
        try {
            val serviceIntent = Intent(this, com.family.grandparentlauncher.service.PhoneStateService::class.java)
            stopService(serviceIntent)
            android.util.Log.d("MainActivity", "PhoneStateService stopped")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to stop PhoneStateService: ${e.message}", e)
        }
    }

    /**
     * Starts periodic re-application of blocking measures to ensure they stay active.
     */
    private fun startPeriodicReblocking() {
        blockingRunnable?.let { handler.removeCallbacks(it) }

        blockingRunnable = Runnable {
            if (kioskModeManager.isDeviceAdminEnabled()) {
                ensureStatusBarBlocked()
                // Re-schedule for next execution (every 10 seconds)
                handler.postDelayed(blockingRunnable!!, 10000)
            }
        }

        // Start the periodic blocking
        handler.postDelayed(blockingRunnable!!, 5000) // First execution after 5 seconds
    }

    /**
     * Stops the periodic re-blocking.
     */
    private fun stopPeriodicReblocking() {
        blockingRunnable?.let { handler.removeCallbacks(it) }
        blockingRunnable = null
    }

    /**
     * Applies the most aggressive system UI flags to prevent status bar interaction.
     */
    private fun applyAggressiveSystemUIFlags() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            // Keep navigation bar visible for home button access
            // Removed SYSTEM_UI_FLAG_IMMERSIVE_STICKY as it can hide navigation
            android.view.View.SYSTEM_UI_FLAG_LOW_PROFILE or
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
            // Removed immersive flags that hide navigation bar
        )
    }

    private fun ensureStatusBarBlocked() {
        // Ensure all blocking measures are in place
        applyAggressiveSystemUIFlags()

        // Re-apply critical window flags
        window.addFlags(
            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        // Re-add blocker overlay if needed
        if (statusBarBlockerView == null && kioskModeManager.isDeviceAdminEnabled()) {
            addStatusBarBlocker()
        } else if (statusBarBlockerView != null) {
            // Reset touch count and re-establish dominance
            statusBarBlockerView?.resetTouchCount()
            statusBarBlockerView?.bringToFront()
            statusBarBlockerView?.requestFocus()
            android.util.Log.d("MainActivity", "Status bar blocker refreshed and touch count reset")
        }
    }

    override fun onBackPressed() {
        // Prevent back button from exiting the app in kiosk mode
        if (kioskModeManager.isDeviceAdminEnabled()) {
            // Do nothing - stay in app
        } else {
            super.onBackPressed()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            // Re-hide system UI if it reappears
            configureSystemUI()

            // Reapply kiosk restrictions if needed
            if (kioskModeManager.isDeviceAdminEnabled() && !isKioskModeExited() && isDefaultLauncher()) {
                activateKioskMode()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val prefs = getSharedPreferences("kiosk_setup_prefs", android.content.Context.MODE_PRIVATE)
        val kioskSetupCompleted = prefs.getBoolean("kiosk_setup_completed", false)

        // Check if this app became the default launcher while user was away
        // This happens when user was prompted to set default launcher to re-enter kiosk mode
        if (isDefaultLauncher() && isKioskModeExited()) {
            android.util.Log.d("MainActivity", "User set app as default launcher after kiosk mode exit - reactivating kiosk mode")
            setKioskModeExited(false) // Clear the exit flag since user explicitly chose to re-enter kiosk mode
            android.widget.Toast.makeText(this, "Kiosk mode reactivated!", android.widget.Toast.LENGTH_SHORT).show()

            // Force kiosk activation immediately
            activateKioskMode()
            return
        }

        // Check if user previously exited kiosk mode and app is no longer default launcher
        // This happens when user changed default launcher after exiting kiosk mode
        if (kioskSetupCompleted && isKioskModeExited() && !isDefaultLauncher()) {
            android.util.Log.d("MainActivity", "Kiosk mode was exited but app is no longer default launcher - prompting user to restore")
            showDefaultLauncherPrompt()
            return // Don't proceed with kiosk activation
        }

        // Check if kiosk mode should be active but might have timing issues with default launcher detection
        if (kioskModeManager.isDeviceAdminEnabled() && !isKioskModeExited()) {
            if (isDefaultLauncher()) {
                // Normal case - activate kiosk mode
                activateKioskMode()
            } else {
                // App should be in kiosk mode but is not default launcher
                // This might be a timing issue, check again after a delay
                android.util.Log.w("MainActivity", "Kiosk mode should be active but app is not default launcher - checking again in 2 seconds")
                handler.postDelayed({
                    if (!isKioskModeExited() && isDefaultLauncher()) {
                        android.util.Log.d("MainActivity", "Delayed check: App is now default launcher, activating kiosk mode")
                        activateKioskMode()
                    } else {
                        android.util.Log.w("MainActivity", "Delayed check: Still not default launcher, kiosk mode not activated")
                    }
                }, 2000)
            }
        }
    }

    private fun activateKioskMode() {
        try {
            // Apply kiosk mode restrictions (overlay blocking and system UI)
            addStatusBarBlocker()
            startPhoneStateService()
            configureSystemUI()
            startKioskMonitoring()

            // For selective button control, use device admin only (not device owner)
            // This allows navigation bar to be visible while blocking recents via key events
            if (kioskModeManager.isDeviceAdminEnabled()) {
                android.widget.Toast.makeText(this, "Kiosk protection activated - home button enabled, recents blocked", android.widget.Toast.LENGTH_SHORT).show()
            }

            android.util.Log.d("MainActivity", "Kiosk mode activated successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to activate kiosk mode", e)
            android.widget.Toast.makeText(this, "Failed to activate kiosk mode", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun disableNotificationTray() {
        // Additional flags to prevent status bar expansion while keeping it visible
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)

        // Try to disable status bar expansion using reflection (works on some Android versions)
        try {
            val view = window.decorView
            val field = view::class.java.getDeclaredField("mWindowAttributes")
            field.isAccessible = true
            val windowAttributes = field.get(view) as android.view.WindowManager.LayoutParams
            @Suppress("WrongConstant")
            windowAttributes.flags = windowAttributes.flags or 0x08000000 // FLAG_LAYOUT_IN_OVERSCAN equivalent
            window.setAttributes(windowAttributes)
        } catch (e: Exception) {
            // Fallback: use alternative method if reflection fails
            android.util.Log.d("MainActivity", "Could not disable status bar expansion via reflection: ${e.message}")
        }

        // Try additional aggressive blocking via reflection
        try {
            val view = window.decorView
            val method = view::class.java.getDeclaredMethod("setSystemUiVisibility", Int::class.javaPrimitiveType)
            method.isAccessible = true
            // Try to force disable status bar expansion
            method.invoke(view, 0x00002000 or 0x00001000) // Additional flags that might disable expansion
        } catch (e: Exception) {
            android.util.Log.d("MainActivity", "Could not apply additional system UI flags: ${e.message}")
        }

        // Set system UI visibility flags to prevent status bar expansion
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE  // More aggressive
        )

        // Additional attempt to block status bar expansion
        try {
            // Try to set window to not allow system gestures
            window.setFlags(
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            )
        } catch (e: Exception) {
            android.util.Log.d("MainActivity", "Could not set additional window flags: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop kiosk monitoring
        stopKioskMonitoring()
        // Stop periodic blocking
        stopPeriodicReblocking()
        // Stop phone state service
        stopPhoneStateService()
        // Clean up overlay when activity is destroyed
        removeStatusBarBlocker()
    }

    override fun startActivity(intent: android.content.Intent?) {
        // Prevent access to system settings in kiosk mode
        if (kioskModeManager.isDeviceAdminEnabled() && intent != null) {
            val component = intent.component
            val action = intent.action

            // Block access to Settings app
            if (component?.packageName == "com.android.settings" ||
                action == android.provider.Settings.ACTION_SETTINGS ||
                action == android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS ||
                action == android.provider.Settings.ACTION_WIFI_SETTINGS ||
                action == android.provider.Settings.ACTION_BLUETOOTH_SETTINGS) {

                android.widget.Toast.makeText(
                    this,
                    "Settings access is restricted in kiosk mode. Use the Adjust Settings button in setup mode.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
        }

        super.startActivity(intent)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Log all key events for debugging
        android.util.Log.d("MainActivity", "Key pressed: $keyCode (action=${event?.action})")

        // Handle volume keys for emergency dialing
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN -> {
                // Check if volume keys are disabled
                if (settingsDataStore.isVolumeKeysDisabled()) {
                    android.util.Log.d("MainActivity", "Volume key press blocked")
                    true // Consume the event
                } else {
                    // Let volume keys work normally
                    super.onKeyDown(keyCode, event)
                }
            }
            KeyEvent.KEYCODE_BACK -> {
                // Disable back button in kiosk mode
                android.util.Log.d("MainActivity", "Back button press blocked")
                true // Consume the event
            }
            KeyEvent.KEYCODE_HOME -> {
                // Allow home button in kiosk mode - let it work normally to return to launcher
                android.util.Log.d("MainActivity", "Home button allowed in kiosk mode")
                super.onKeyDown(keyCode, event)
            }
            KeyEvent.KEYCODE_APP_SWITCH, KeyEvent.KEYCODE_MENU -> {
                // Disable recents/overview button completely
                android.util.Log.d("MainActivity", "Recents button press blocked (keyCode: $keyCode)")
                true // Consume the event
            }
            else -> {
                android.util.Log.d("MainActivity", "Other key allowed: $keyCode")
                super.onKeyDown(keyCode, event)
            }
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        // Intercept touch events at activity level for maximum blocking
        ev?.let { motionEvent ->
            val x = motionEvent.x.toInt()
            val y = motionEvent.y.toInt()

            // Check if touch is in setup area (bottom-right corner)
            val displayMetrics = resources.displayMetrics
            val screenWidth = displayMetrics.widthPixels
            val screenHeight = displayMetrics.heightPixels
            val setupAreaSize = 150 // 150dp area for setup access
            val setupAreaSizePx = (setupAreaSize * displayMetrics.density).toInt()

            val setupXMin = screenWidth - setupAreaSizePx
            val setupYMin = screenHeight - setupAreaSizePx
            val isInSetupArea = x > setupXMin && y > setupYMin

            android.util.Log.d("MainActivity", "Activity dispatchTouchEvent: Touch at ($x,$y) - Setup area: >${setupXMin}x>${setupYMin}, InSetupArea: $isInSetupArea")

            // Only process gesture detection for non-setup area touches
            if (!isInSetupArea) {
                gestureDetector.onTouchEvent(motionEvent)
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private inner class ActivityGestureListener : android.view.GestureDetector.SimpleOnGestureListener() {
        override fun onFling(
            e1: android.view.MotionEvent?,
            e2: android.view.MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 != null && kioskModeManager.isDeviceAdminEnabled()) {
                val deltaY = e2.y - e1.y
                // Detect swipe down gesture from top of screen
                if (deltaY > 100 && Math.abs(velocityY) > 500 && e1.y < 200) {
                    android.util.Log.e("MainActivity", "🚨🚨 ACTIVITY LEVEL: SWIPE DOWN FROM TOP BLOCKED! deltaY=$deltaY, velocity=$velocityY")
                    return true // Consume the gesture
                }
            }
            return false
        }

        override fun onScroll(
            e1: android.view.MotionEvent?,
            e2: android.view.MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            if (e1 != null && kioskModeManager.isDeviceAdminEnabled()) {
                // Block scrolling down from top area
                if (distanceY > 50 && e1.y < 200) {
                    android.util.Log.w("MainActivity", "🚨 ACTIVITY LEVEL: SCROLL DOWN FROM TOP BLOCKED! distanceY=$distanceY")
                    return true // Consume the scroll
                }
            }
            return false
        }
    }
}
