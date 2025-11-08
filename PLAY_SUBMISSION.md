# Google Play Store Submission Guide

This document provides step-by-step instructions and justifications for submitting Grandparent Launcher to the Google Play Store.

## Content Rating Questionnaire

### Age Rating: Everyone

**Rationale:**
- The app is designed for elderly users and provides simplified phone calling functionality
- No mature content, violence, or inappropriate material
- All features are family-friendly and accessibility-focused

**Questionnaire Responses:**
- **Cartoon Violence**: None
- **Realistic Violence**: None
- **Sexual Content**: None
- **Profanity**: None
- **Drugs/Alcohol**: None
- **Gambling**: None
- **Horror/Fear**: None
- **Medical/Treatment Info**: None
- **Dating**: None
- **Social Networking**: None
- **Location Services**: No location data collected
- **Personal Information**: No personal data collected or shared

## App Access Instructions

### Demo Account Information
**Username/Email:** N/A (no account system)
**Password:** N/A (no account system)

### Access Instructions for Reviewers

1. **Install the App**
   - Install Grandparent Launcher from Play Store
   - When prompted, set it as the default launcher

2. **Initial Setup**
   - Grant CALL_PHONE permission when requested
   - Grant SYSTEM_ALERT_WINDOW (overlay) permission when requested
   - Enable Device Admin when prompted (Settings > Security > Device Administrators)

3. **Add Test Contacts**
   - Long-press bottom-right corner of screen for 3 seconds
   - Authenticate with device PIN (default: no PIN set initially)
   - Navigate to "Manage Contacts"
   - Add a test contact with name and phone number

4. **Test Core Functionality**
   - Return to main screen
   - Tap contact to initiate call
   - Test voice feedback (TTS announcements)

5. **Test Kiosk Mode**
   - Long-press bottom-right corner again
   - Navigate to settings and enable kiosk mode
   - Verify app prevents exiting to other apps

6. **Exit Kiosk Mode for Review**
   - Long-press bottom-right corner
   - Navigate to "Exit Kiosk Mode"
   - Confirm exit

### Special Access Justifications

## Ads Declaration

**Ads in App:** No

**Rationale:**
- This app does not contain any advertising
- It is a utility app focused on accessibility for elderly users
- No monetization through advertisements

## Data Safety Form

### Data Collection and Sharing
**Does your app collect or share any user data?** No

**Rationale:**
- All data is stored locally on the device
- No data transmission to external servers
- No user accounts or cloud sync

### Data Types Collected
**None selected** (app collects no data types listed in the form)

**Rationale:**
- Contact information is manually entered and stored locally
- No browsing history, location data, or personal identifiers collected
- No third-party data sharing

### Data Usage and Handling
**Not applicable** (no data collection)

### Data Deletion
**Users can delete their data:**
- Through the app's admin interface (delete contacts)
- By uninstalling the app (removes all local data)

## Special App Access Declarations

### Draw Over Other Apps (SYSTEM_ALERT_WINDOW)

**Required for:** Yes

**Justification:**
This permission is required for the app's core kiosk mode functionality, which displays overlay controls to manage device restrictions for elderly users. The overlays provide accessibility features and allow caregivers to manage the device's simplified interface. Without this permission, the app cannot provide its primary safety and usability features for elderly users who need restricted device access.

**User Guidance:**
- The app explains during onboarding that overlay permission is needed for kiosk mode
- Users are guided to Settings > Apps > Special Access > Display over other apps
- Permission is only requested when enabling kiosk features

### Device Admin Access (BIND_DEVICE_ADMIN)

**Required for:** Yes

**Justification:**
Device admin access enables kiosk mode, which is essential for creating a safe computing environment for elderly users. This prevents accidental access to complex device functions and ensures users stay within the simplified interface designed for their needs. The app uses device admin APIs responsibly, only for:
- Enabling/disabling kiosk mode
- Managing system UI restrictions
- Providing caregiver controls

**User Guidance:**
- Device admin activation is clearly explained during setup
- Users can deactivate device admin in Android Settings > Security > Device Administrators
- The app provides clear instructions for both enabling and disabling admin access

### Usage Instructions for Reviewers

**To test special access features:**

1. **Overlay Permission:**
   - Enable kiosk mode in app settings
   - Verify overlay controls appear for managing restrictions
   - Confirm overlays don't interfere with normal app usage

2. **Device Admin:**
   - Enable device admin during initial setup
   - Test kiosk mode activation/deactivation
   - Verify system UI restrictions work properly
   - Confirm admin can be safely removed

## Additional Submission Notes

### Target Audience
- **Primary:** Elderly users (65+)
- **Secondary:** Caregivers and family members managing devices for elderly users

### Key Safety Features
- Simplified interface prevents accidental complex operations
- Large, accessible buttons for core functions
- Kiosk mode prevents access to other apps
- Emergency contact functionality
- Caregiver admin controls with biometric/PIN authentication

### Privacy and Security
- All data stored locally on device
- No internet permissions or data transmission
- Encrypted storage for sensitive settings
- No user accounts or cloud services

### Accessibility Compliance
- Large touch targets (minimum 48dp)
- High contrast colors
- Text-to-speech feedback
- Simplified navigation
- Support for screen readers

## Review Process Checklist

- [ ] Content rating completed (Everyone)
- [ ] Demo instructions provided
- [ ] Ads declaration: No ads
- [ ] Data safety form: No data collection
- [ ] Special access justifications provided
- [ ] Privacy policy linked in store listing
- [ ] App description mentions target audience
- [ ] Screenshots show accessibility features
- [ ] Test APK/Bundle signed with release keys
