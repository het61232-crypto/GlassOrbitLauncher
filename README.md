# 🌟 GlassOrbit Launcher

A fully private Android launcher suite with glassmorphic UI design, offline AI features, and zero cloud tracking.

## 📱 Features

### 🏠 Core Launcher
- **Glassmorphic Design**: Beautiful blur effects with neon accents
- **Smart App Drawer**: Grid layout with floating scroll bar
- **App Management**: Hide apps, view permissions, app info dialogs
- **Privacy Dashboard**: Monitor app permissions and usage
- **Search Integration**: Instant app filtering
- **Biometric Security**: Fingerprint authentication for sensitive actions

### 🌐 Private Browser
- **Incognito-Only**: No history, cookies, or cache storage
- **Ad & Tracker Blocking**: Built-in blocking of 100+ ad/tracker domains
- **Privacy-First**: Auto-clear data on exit
- **DuckDuckGo Default**: Privacy-focused search engine
- **Glassmorphic UI**: Beautiful toolbar and controls

### ⚙️ Launcher Settings
- **Privacy Controls**: Hide apps, manage permissions, biometric auth
- **Appearance**: Themes, wallpapers, grid size customization
- **Data Management**: Encrypted storage, auto-clear options
- **Security**: App locks, notification privacy

### 📷 Camera App
- **CameraX Integration**: Modern camera API with photo/video capture
- **Privacy-First**: Local storage only, encrypted folder option
- **Glassmorphic Controls**: Beautiful capture interface
- **Flash & Switch**: Front/back camera switching with flash control

### 🧮 Calculator
- **Scientific Mode**: Advanced mathematical functions
- **Glassmorphic Keypad**: Beautiful button design with neon accents
- **Encrypted History**: Local calculation history with privacy
- **No Internet**: Completely offline functionality

### 🔍 OCR Scanner
- **ML Kit Integration**: Offline text recognition using Google ML Kit
- **Real-time Scanning**: Live camera text detection
- **Gallery Support**: Process images from device storage
- **Privacy-First**: 100% offline processing, no cloud uploads
- **Text Actions**: Copy, share, and clear recognized text

## 🔒 Privacy Features

### 🛡️ Zero Tracking
- No analytics or telemetry
- No cloud data synchronization
- No user behavior tracking
- No advertising networks

### 🔐 Encrypted Storage
- All settings stored in EncryptedSharedPreferences
- Local data encryption using Android Security library
- Secure app usage tracking
- Protected privacy settings

### 🎭 App Privacy
- Hide sensitive apps from drawer
- Biometric app locks
- Permission usage monitoring
- Notification privacy controls

### 🚫 Ad & Tracker Blocking
- 100+ blocked ad domains
- Tracker domain filtering
- Real-time URL analysis
- Privacy-focused browsing

## 🎨 Design System

### Glassmorphic UI
- **Blur Effects**: Frosted glass appearance
- **Neon Accents**: Blue, purple, orange, green highlights
- **Transparency**: Semi-transparent cards and overlays
- **Smooth Animations**: Fluid transitions and interactions

### Color Palette
- **Primary**: Deep space backgrounds (#0A0A0F, #1A1A2E)
- **Neon Blue**: #00D4FF (primary accent)
- **Neon Purple**: #B347D9 (secondary accent)
- **Neon Orange**: #FF6B35 (warning/action)
- **Neon Green**: #39FF14 (success/positive)

## 🏗️ Architecture

### Privacy-First Design
```
┌─────────────────────────────────────┐
│           GlassOrbit Launcher       │
├─────────────────────────────────────┤
│  🔒 PrivacyManager (Encrypted)      │
│  🎨 Glassmorphic UI Components      │
│  📱 Built-in Apps Suite             │
│  🛡️ Ad/Tracker Blocking             │
│  🔐 Biometric Authentication        │
└─────────────────────────────────────┘
```

### Built-in Apps
1. **Launcher** - Main home screen and app drawer
2. **Private Browser** - Ad-blocking incognito browser
3. **Settings** - Privacy controls and customization
4. **Camera** - Photo/video capture with CameraX
5. **Calculator** - Scientific calculator with history
6. **OCR Scanner** - Offline text recognition
7. **Music Player** - Offline audio playback (planned)
8. **Video Player** - MX Player-style video player (planned)
9. **Messages** - SMS messaging app (planned)
10. **Phone Dialer** - Glassmorphic dialer (planned)
11. **Mail Client** - IMAP/SMTP email client (planned)

## 🔧 Technical Details

### Requirements
- **Android 10+** (API level 29+)
- **Camera Permission** - For camera and OCR features
- **Storage Permission** - For media access
- **Phone Permission** - For dialer functionality

### Dependencies
- **AndroidX Libraries**: Core, AppCompat, Material Design
- **CameraX**: Modern camera API
- **ML Kit**: Offline text recognition
- **Security Library**: Encrypted storage
- **Biometric Library**: Fingerprint authentication

### Build Configuration
- **Target SDK**: 34 (Android 14)
- **Min SDK**: 29 (Android 10)
- **Compile SDK**: 34
- **Java Version**: 17
- **Gradle**: 8.0+

## 🚀 Installation

### From Source
1. Clone the repository
2. Open in Android Studio
3. Build and install: `./gradlew assembleDebug`
4. Install APK on device

### APK Installation
1. Enable "Unknown Sources" in device settings
2. Install the generated APK file
3. Set as default launcher in device settings

## 🔐 Security & Privacy

### Data Protection
- All user data stored locally with encryption
- No network requests for analytics or tracking
- Biometric authentication for sensitive operations
- App usage data encrypted and stored locally

### Permissions
- **Camera**: Required for camera app and OCR scanner
- **Storage**: Required for media access and file operations
- **Phone**: Required for dialer functionality
- **SMS**: Required for messaging app
- **Contacts**: Optional for contact integration

### Privacy Compliance
- No data collection or sharing
- No third-party analytics
- No advertising networks
- GDPR and privacy regulation compliant

## 🎯 Roadmap

### Phase 1 ✅ (Completed)
- [x] Core launcher with glassmorphic UI
- [x] Private browser with ad blocking
- [x] Settings app with privacy controls
- [x] Camera app with CameraX
- [x] Scientific calculator
- [x] OCR scanner with ML Kit

### Phase 2 🚧 (In Progress)
- [ ] Music player with offline playback
- [ ] Video player with gesture controls
- [ ] SMS messaging app
- [ ] Phone dialer
- [ ] Mail client (IMAP/SMTP)

### Phase 3 📋 (Planned)
- [ ] Widget support
- [ ] Backup/restore functionality
- [ ] Advanced theming options
- [ ] Gesture customization
- [ ] Performance optimizations

## 🤝 Contributing

This is a privacy-focused project. Contributions should maintain the core principles:
- No tracking or analytics
- Local-only data storage
- Privacy-first design
- Glassmorphic UI consistency

## 📄 License

This project is designed for privacy and security. Please respect user privacy in any modifications or distributions.

## 🙏 Acknowledgments

- **Android Team**: For CameraX and ML Kit
- **Material Design**: For design inspiration
- **Privacy Community**: For privacy-first principles
- **Open Source Community**: For security libraries

---

**Built with ❤️ for privacy and beautiful design**