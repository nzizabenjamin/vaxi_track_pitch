# Troubleshooting: App Not Starting

## Issue: Java Version Mismatch

Your system is using **Java 22**, but the project is configured for **Java 17**.

### Solution Options:

#### Option 1: Use Java 17 (Recommended for Android Development)
1. Download and install Java 17 from: https://adoptium.net/temurin/releases/?version=17
2. Set JAVA_HOME environment variable to point to Java 17:
   - Windows: `setx JAVA_HOME "C:\Program Files\Java\jdk-17"`
   - Or in Android Studio: File → Project Structure → SDK Location → JDK Location
3. Restart your terminal/IDE
4. Verify: `java -version` should show Java 17

#### Option 2: Use Android Studio's Embedded JDK
1. Open Android Studio
2. Go to File → Settings → Build, Execution, Deployment → Build Tools → Gradle
3. Set "Gradle JDK" to "Embedded JDK" or "jbr-17" (if available)
4. Sync project

#### Option 3: Continue with Java 22 (Updated Configuration)
The project has been updated to use:
- Gradle 8.9 (supports Java 22)
- Android Gradle Plugin 8.7.3 (better Java 22 support)

Try building again. If issues persist, use Option 1.

### Build the Project:
```bash
.\gradlew.bat clean
.\gradlew.bat assembleDebug
```

### Run the App:
```bash
.\gradlew.bat installDebug
```

Or use Android Studio:
1. Click the "Sync Project with Gradle Files" button
2. Click "Run" (green play button)

## Common Runtime Issues:

### If the app crashes on startup:
1. Check Logcat in Android Studio for error messages
2. Common causes:
   - Missing layout files
   - Database initialization errors
   - Missing permissions

### If you see "App keeps stopping":
1. Check the error message in Logcat
2. Common fixes:
   - Clear app data: Settings → Apps → Your App → Clear Data
   - Uninstall and reinstall the app
   - Check if all required layout files exist



