# Troubleshooting: App Not Starting

## Common Issues and Solutions

### 1. App Crashes on Launch

**Symptoms:**
- App opens and immediately closes
- "App has stopped" error message
- Black screen on launch

**Solutions:**

#### Check Logcat for Errors
```bash
# Connect device/emulator
adb logcat | grep -i "error\|exception\|fatal\|crash"
```

#### Common Causes:

**A. Database Initialization Error**
- **Fix Applied:** Added error handling in `AppDatabase.getInstance()`
- **Check:** Look for "Database initialization failed" in logcat

**B. Missing Resources**
- **Check:** Ensure all string resources exist in `strings.xml`
- **Fix:** Run `./gradlew clean assembleDebug` to rebuild

**C. Context Issues**
- **Fix Applied:** Added null checks in `LanguageManager.updateContext()`
- **Check:** Look for "Context is null" in logcat

**D. Glide Initialization**
- **Fix Applied:** Added Glide annotation processor
- **Check:** Ensure `annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'` is in build.gradle

### 2. App Builds But Won't Install

**Solutions:**
```bash
# Uninstall existing app
adb uninstall com.finalprojectgroupae.immunization

# Clean and rebuild
./gradlew clean
./gradlew assembleDebug

# Install
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 3. App Installs But Doesn't Open

**Solutions:**

#### Check if LoginActivity is Launcher
- Verify in `AndroidManifest.xml` that `LoginActivity` has:
  ```xml
  <intent-filter>
      <action android:name="android.intent.action.MAIN" />
      <category android:name="android.intent.category.LAUNCHER" />
  </intent-filter>
  ```

#### Check Permissions
- Ensure `INTERNET` and `ACCESS_NETWORK_STATE` permissions are declared

### 4. Database Errors

**Symptoms:**
- "Room cannot access database" errors
- "IllegalStateException" on database access

**Solutions:**
- Database operations are now on background threads
- Added error handling in `AuthManager.ensureSeedUsers()`
- Check logcat for specific database errors

### 5. Resource Not Found Errors

**Check:**
- All referenced strings exist in `strings.xml`
- All drawable resources exist
- All color resources exist in `colors.xml`

**Fix:**
```bash
# Clean build
./gradlew clean
./gradlew assembleDebug
```

### 6. ViewBinding Issues

**Symptoms:**
- "Cannot find binding class" errors
- NullPointerException on views

**Solutions:**
- Ensure `viewBinding true` in `build.gradle`
- Clean and rebuild project
- Check that layout files match activity names

## Debugging Steps

### Step 1: Check Build Status
```bash
./gradlew clean assembleDebug
```
Should show: `BUILD SUCCESSFUL`

### Step 2: Check Logcat
```bash
adb logcat -c  # Clear logcat
adb logcat | grep -i "immunization\|error\|exception"
```
Then launch the app and watch for errors.

### Step 3: Verify Installation
```bash
adb shell pm list packages | grep immunization
```
Should show: `package:com.finalprojectgroupae.immunization`

### Step 4: Check App Data
```bash
adb shell run-as com.finalprojectgroupae.immunization ls -la databases/
```
Should show database files if app has run at least once.

## Recent Fixes Applied

1. ✅ Added Glide annotation processor
2. ✅ Added error handling in `AppDatabase.getInstance()`
3. ✅ Added null checks in `LanguageManager.updateContext()`
4. ✅ Added error handling in `AuthManager.ensureSeedUsers()`
5. ✅ Added error handling in `LoginActivity.onCreate()`
6. ✅ Added null checks in `attachBaseContext()` methods

## If App Still Won't Start

1. **Check Android Studio Logcat:**
   - Open Android Studio
   - Connect device/emulator
   - View → Tool Windows → Logcat
   - Filter by "Error" or "Exception"
   - Launch app and check for specific error messages

2. **Try Fresh Install:**
   ```bash
   adb uninstall com.finalprojectgroupae.immunization
   ./gradlew clean assembleDebug
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Check Device Compatibility:**
   - Minimum SDK: 24 (Android 7.0)
   - Target SDK: 34 (Android 14)
   - Ensure device/emulator meets requirements

4. **Verify Dependencies:**
   - All dependencies should be resolved
   - Check `./gradlew dependencies` for conflicts

## Contact for Help

If the app still won't start after trying these solutions:
1. Copy the full error message from Logcat
2. Note the Android version of your device/emulator
3. Check if it's a debug or release build issue



