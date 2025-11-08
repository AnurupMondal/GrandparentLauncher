# Grandparent Launcher - Kiosk Mode Setup Instructions

## 🚨 IMPORTANT: Device Owner Setup Required

To enable true kiosk mode functionality, you **MUST** set this app as a **Device Owner** using ADB (Android Debug Bridge). This is a one-time setup that cannot be done through the app itself.

### Prerequisites

1. **ADB installed** on your computer
2. **USB debugging enabled** on the Android device
3. **Device connected** via USB cable

### Step-by-Step Setup

#### 1. Install the App
```bash
# Build and install the app via Android Studio or ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

#### 2. Set as Device Owner
Run this **exact** ADB command (replace `com.family.grandparentlauncher` with your actual package name if different):

```bash
adb shell dpm set-device-owner com.family.grandparentlauncher/.receiver.DeviceAdminReceiver
```

You should see:
```
Success: Device owner set to package com.family.grandparentlauncher
```

#### 3. Verify Device Owner Status
Check if device owner was set correctly:

```bash
adb shell dpm list-owners
```

You should see:
```
Device Owner: com.family.grandparentlauncher
```

#### 4. Reboot Device
```bash
adb reboot
```

### What Device Owner Mode Enables

✅ **Full Kiosk Lockdown** - App cannot be exited via Recents, Home, or Back buttons
✅ **Status Bar Blocking** - Notification tray completely disabled
✅ **System UI Control** - Navigation buttons hidden and blocked
✅ **App Switching Prevention** - Only your launcher accessible
✅ **Persistent Restrictions** - Kiosk mode survives reboots

### Troubleshooting

#### Command fails with "java.lang.IllegalStateException"
- Device already has a device owner
- Remove existing device owner first:
```bash
adb shell dpm remove-active-admin com.existing.package/.AdminReceiver
```

#### Command fails with "java.lang.SecurityException"
- USB debugging not enabled
- Developer options not accessible
- Try different USB cable/port

#### App not launching after reboot
- Check if app is set as default launcher
- Verify device owner status
- Check logcat for errors

### Kiosk Mode Features

Once device owner is set up, kiosk mode provides:

🔒 **Complete App Isolation**
- Only Grandparent Launcher accessible
- All other apps hidden/blocked

🚫 **System UI Blocking**
- Notification tray disabled
- Recents button disabled
- Home button returns to launcher
- Back button works within app only

🛡️ **Security Features**
- Volume keys can be disabled
- PIN authentication available
- Emergency contact access maintained

⚙️ **Admin Controls**
- Exit kiosk mode via Settings > Advanced
- Persistent settings across reboots
- Automatic reactivation after reboot

### Emergency Exit

If you need to exit kiosk mode without access to settings:

1. **Via Settings App** (if accessible):
   - Settings > Advanced > Exit Kiosk Mode

2. **Via ADB** (emergency method):
```bash
# Remove device admin
adb shell pm disable-user com.family.grandparentlauncher

# Or remove device owner
adb shell dpm remove-active-admin com.family.grandparentlauncher/.receiver.DeviceAdminReceiver
```

### Testing Kiosk Mode

1. Set app as default launcher
2. Enable device admin in Settings > Security > Device administrators
3. Restart the app
4. Try accessing:
   - Notification tray (should be blocked)
   - Recents button (should do nothing)
   - Home button (should return to app)
   - Back button (should work within app)

### Security Considerations

- Device owner mode gives extensive privileges
- Only install trusted kiosk apps
- Keep device physically secure
- Regular backups recommended
- Emergency contact information should be configured

---

## 📱 Alternative: Device Admin Only Mode

If device owner setup is not possible, the app still provides limited kiosk functionality through Device Admin mode:

❌ No lock task mode (can exit via Recents)
❌ Limited system UI control
✅ Status bar overlay blocking
✅ Navigation gesture blocking
✅ Settings restrictions

Device admin setup is done through the app UI (Settings > Security > Device administrators).
