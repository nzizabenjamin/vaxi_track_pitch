# 🔨 VaxiTrack Build Instructions

## Quick Build (Recommended)

### Option 1: Android Studio (Easiest)
1. Open Android Studio
2. File → Open → Select project folder
3. Wait for Gradle sync to complete
4. Click **Run** (green play button) or press `Shift+F10`
5. Select your device/emulator
6. App will build and install automatically

### Option 2: Command Line
```bash
# Windows
gradlew.bat assembleDebug

# Linux/Mac
./gradlew assembleDebug
```

APK Location: `app/build/outputs/apk/debug/app-debug.apk`

## Build Requirements

- **JDK**: 17 or higher
- **Android SDK**: API 24+ (Android 7.0+)
- **Gradle**: 8.0+ (included in project)
- **Android Studio**: Latest stable version

## Build Variants

### Debug Build (Default)
- Includes debug symbols
- Not optimized
- Can be installed directly
- **Use this for demo**

### Release Build
```bash
gradlew assembleRelease
```
- Optimized and signed
- Requires signing configuration
- APK Location: `app/build/outputs/apk/release/app-release.apk`

## Troubleshooting Build Issues

### Gradle Sync Failed
```bash
# Clean and rebuild
gradlew clean
gradlew build
```

### Out of Memory Error
Add to `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx2048m -XX:MaxPermSize=512m
```

### Dependency Download Issues
- Check internet connection
- Try: File → Invalidate Caches / Restart
- Delete `.gradle` folder and rebuild

### Room Database Errors
- Clean build: `gradlew clean`
- Rebuild: `gradlew build`
- If persists, delete `app/build` folder

## Pre-built APK

If you need a pre-built APK immediately:
1. Build using instructions above
2. APK will be in: `app/build/outputs/apk/debug/app-debug.apk`
3. Transfer to device and install

## Installation on Device

### Via USB (Debugging Enabled)
1. Enable USB Debugging on device
2. Connect via USB
3. Run from Android Studio or use `adb install app-debug.apk`

### Via File Transfer
1. Copy `app-debug.apk` to device
2. Open file manager on device
3. Tap APK file
4. Allow installation from unknown sources if prompted
5. Install

## Verification

After installation:
1. Open VaxiTrack app
2. Login with: `admin` / `admin123`
3. Tap menu → "🚀 Load Demo Data"
4. Verify data loads successfully

## Build Time Estimates

- First build: 3-5 minutes (downloads dependencies)
- Subsequent builds: 30-60 seconds
- Clean build: 1-2 minutes

---

**Ready to build! 🚀**


