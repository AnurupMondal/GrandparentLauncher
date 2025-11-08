# Grandparent Launcher

A custom Android launcher application designed specifically for elderly users, featuring simplified contact calling, kiosk mode, and accessibility-focused UI.

## Privacy Policy

Please read our [Privacy Policy](PRIVACY_POLICY.md) to understand how we handle data and permissions.

## Features

- **Custom Launcher**: Replaces the default Android launcher with a simplified interface
- **Contact Calling**: Large, easy-to-tap contact cards for making phone calls
- **Kiosk Mode**: Device admin-based kiosk mode prevents users from exiting the app
- **Voice Feedback**: Text-to-speech announcements when calling contacts
- **Accessibility**: High-contrast colors, large fonts, and simplified UI optimized for elderly users
- **Setup Mode**: Hidden admin area with biometric authentication for caregivers to manage contacts and settings
- **Auto-start on Boot**: Automatically launches when device boots (configurable)

## Architecture

The app follows a clean MVVM architecture with the following layers:

- **Data Layer**: Room database for local storage, Repository pattern for data access
- **Domain Layer**: Use cases for business logic separation
- **UI Layer**: Jetpack Compose with Material3 design, ViewModels for state management
- **Dependency Injection**: Hilt for dependency management

## Setup Instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 34 (Android 14)
- Minimum SDK: 26 (Android 8.0)
- Kotlin 1.9.0+

### Building the Project

1. Clone the repository:
```bash
git clone <repository-url>
cd GrandparentLauncher
```

2. Open the project in Android Studio

3. Sync Gradle files and wait for dependencies to download

4. Build the project:
```bash
./gradlew build
```

5. Install on device:
```bash
./gradlew installDebug
```

## Installation Guide for End Users

### Initial Setup

1. **Install the APK** on the Android device

2. **Set as Default Launcher**:
   - Go to Settings > Apps > Default Apps > Home App
   - Select "Grandparent Launcher"

3. **Enable Device Admin**:
   - When prompted, tap "Activate" to enable device admin
   - This is required for kiosk mode functionality

4. **Grant Permissions**:
   - **Call Phone**: Required for making phone calls
   - **Overlay Permission**: Required for system UI control (Android 6.0+)
   - **Battery Optimization**: Grant exemption to prevent background restrictions

5. **Add Contacts**:
   - Long-press the bottom-right corner of the screen for 3 seconds
   - Authenticate with biometric (fingerprint/PIN)
   - Navigate to "Manage Contacts" > Add Contact
   - Fill in name, phone number, and optionally add a photo

## Usage Guide for Caregivers

### Adding Contacts

1. **Enter Setup Mode**:
   - Long-press the bottom-right corner of the dashboard screen
   - Authenticate with biometric or PIN

2. **Add New Contact**:
   - Tap "Manage Contacts"
   - Tap the floating action button (+)
   - Enter contact name and phone number
   - Optionally select a photo
   - Tap "Save"

### Editing Contacts

1. Enter Setup Mode (see above)
2. Tap "Manage Contacts"
3. Tap the edit icon next to the contact
4. Modify the contact information
5. Tap "Save"

### Deleting Contacts

1. Enter Setup Mode
2. Tap "Manage Contacts"
3. Tap the delete icon next to the contact
4. Confirm deletion in the dialog

### Exiting Kiosk Mode

1. Enter Setup Mode
2. Tap "Exit Kiosk Mode"
3. Confirm in the dialog

**Note**: The app will restart as the default launcher after exiting kiosk mode. To re-enable kiosk mode, enable device admin again in Settings.

## Configuration

### Auto-start on Boot

The app automatically launches when the device boots by default. To disable:

1. Enter Setup Mode
2. Navigate to Settings (future implementation)
3. Toggle "Auto-start on Boot"

### Voice Feedback

Voice feedback is enabled by default. To disable:

1. Enter Setup Mode
2. Navigate to Settings (future implementation)
3. Toggle "Voice Feedback"

## Troubleshooting

### App Won't Start After Setting as Default Launcher

- Ensure device admin is enabled
- Check that all required permissions are granted
- Try restarting the device

### Can't Make Calls

- Verify CALL_PHONE permission is granted in Settings > Apps > Grandparent Launcher > Permissions
- Ensure the phone number format is correct (10-15 digits)

### Can't Access Setup Mode

- Ensure you're long-pressing the bottom-right corner for at least 3 seconds
- Verify biometric authentication is set up on the device
- Try using PIN authentication if biometric fails

### Contacts Not Showing

- Ensure contacts have been added through Setup Mode
- Check that the app has storage permissions (for contact photos)
- Try restarting the app

### Kiosk Mode Not Working

- Verify device admin is enabled: Settings > Security > Device Admin Apps
- Ensure the app is set as the default launcher
- Check that lock task mode is active (app should prevent exiting)

## Security Considerations

- Device admin access grants significant control over the device
- Kiosk mode prevents users from accessing other apps
- Admin access requires biometric/PIN authentication
- Use this app only on devices intended for single-user kiosk purposes

## Future Roadmap

- [ ] Settings screen with voice feedback toggle
- [ ] Contact photo picker from gallery
- [ ] Contact import from device contacts
- [ ] Favorites/priority contacts
- [ ] Call history
- [ ] Emergency contact feature
- [ ] Multiple language support
- [ ] Customizable themes
- [ ] Widget support for quick access

## License

[Add your license information here]

## Support

For issues, questions, or feature requests, please [create an issue](link-to-issues) or contact [your contact information].

## Acknowledgments

Built with:
- Jetpack Compose
- Material3 Design
- Room Database
- Hilt Dependency Injection
- Android Device Admin APIs

