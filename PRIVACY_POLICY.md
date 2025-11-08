# Privacy Policy for Grandparent Launcher

**Effective Date:** November 8, 2025

## Introduction

Grandparent Launcher ("we", "our", or "the App") is committed to protecting your privacy. This Privacy Policy explains how we collect, use, store, and protect your information when you use our Android application.

## Information We Collect

### Data Stored Locally on Your Device

The App stores the following information locally on your device only:

#### Contact Information
- **Contact Names**: Names of contacts you manually add for calling purposes
- **Phone Numbers**: Phone numbers associated with your contacts
- **Contact Photos**: Optional photos you select for contacts (stored as files on device)
- **Storage**: Contact data is stored in a local Room database on your device

#### Authentication Data
- **PIN Code**: Encrypted PIN for app administration (stored using Android's EncryptedSharedPreferences)
- **Biometric Data**: Not stored by the app - biometric authentication is handled by Android's system biometric framework

#### Application Settings
- **App Preferences**: Settings for kiosk mode, auto-start, voice feedback, etc.
- **Storage**: Settings are stored in EncryptedSharedPreferences

#### Call History and Missed Calls
- **Missed Call Records**: Information about missed incoming calls (caller ID, timestamp)
- **Storage**: Stored in local Room database

### Data Collection and Usage

We do **not** collect, transmit, or share any personal information with third parties. All data remains on your device.

#### Permissions and Their Purpose

The App requests the following Android permissions, each serving specific accessibility and functionality purposes:

- **CALL_PHONE**: Allows the app to initiate phone calls to your stored contacts. This permission is essential for the core functionality of calling saved contacts with large, easy-to-tap buttons.

- **SYSTEM_ALERT_WINDOW** (Overlay Permission): Enables the app to display overlay controls for kiosk mode management. This is required to provide accessibility controls for elderly users and caregivers to manage the device's restricted mode.

- **Device Admin Access**: Grants the app device administrator privileges to enable kiosk mode, which prevents users from exiting the app and accessing other device functions. This is crucial for creating a safe, simplified environment for elderly users.

- **Other Permissions**: Additional permissions (camera, storage, etc.) are used solely for local functionality like contact photos and do not involve data transmission.

## Data Retention

- **Contact Data**: Retained until manually deleted by the user through the app's admin interface
- **Authentication Data**: Retained until PIN is reset or app is uninstalled
- **Settings**: Retained until changed by user or app is uninstalled
- **Call History**: Retained until manually cleared or app is uninstalled

All data is stored locally on your device. We do not have access to this data and cannot retrieve it.

## Data Security

- **Encryption**: Sensitive data (PIN codes, settings) is encrypted using Android's EncryptedSharedPreferences with AES256-GCM encryption
- **Local Storage Only**: No data is transmitted to external servers
- **No Cloud Sync**: Data remains exclusively on your device
- **Device Admin Controls**: When enabled, provides additional security through Android's device management framework

## Third-Party Services

The App does not integrate with third-party services or transmit data to external servers. All functionality is performed locally on your device.

## Children's Privacy

This app is designed specifically for elderly users and their caregivers. We do not knowingly collect information from children under 13.

## Changes to This Privacy Policy

We may update this Privacy Policy from time to time. We will notify users of any changes by updating the "Effective Date" at the top of this policy.

## Contact Us

If you have questions about this Privacy Policy, please contact the developer through the app's GitHub repository.

## Data Deletion

To delete all data stored by the app:
1. Open the app's admin interface (long-press bottom-right corner)
2. Navigate to contact management and delete all contacts
3. Reset PIN if desired
4. Uninstall the app to remove all remaining data

## Device Permissions and Data Access

The app requires certain Android permissions to function. Granting these permissions allows the app to:
- Make phone calls to stored contacts
- Display overlay controls for accessibility
- Manage device restrictions for kiosk mode
- Access camera for contact photos (optional)

All permission usage is local to your device and does not involve data transmission.

## Compliance

This app complies with Google Play Store policies regarding data collection and privacy. As the app stores no data on external servers and collects no personal information, it meets the requirements for apps with minimal data collection.
