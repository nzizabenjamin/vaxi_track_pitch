# Setup Guide - API Configuration

This guide explains how to configure the APIs used in the Immunization Tracker app.

## 🔥 Firebase Cloud Database Setup (Optional but Recommended)

Firebase provides cloud storage so all users can access the same data in real-time.

### Quick Setup:

1. **Create Firebase Project**
   - Go to https://console.firebase.google.com
   - Click "Add project"
   - Name: `immunization-tracker`
   - Create project

2. **Add Android App**
   - Click "Add app" → Android
   - Package name: `com.finalprojectgroupae.immunization`
   - Download `google-services.json`

3. **Replace Configuration File**
   - Copy downloaded `google-services.json` to: `app/google-services.json`
   - Replace the placeholder file

4. **Enable Firestore**
   - In Firebase Console → Build → Firestore Database
   - Click "Create database"
   - Start in test mode
   - Choose location (e.g., `eur3` for Africa)

### Note:
- The app works **without Firebase** (uses local Room database only)
- Firebase is **optional** - the app will log warnings if not configured
- For production, Firebase ensures all devices have synchronized data

---

## 📱 Africa's Talking SMS API Setup (Optional)

SMS API allows sending real SMS messages to parents and CHWs.

### Quick Setup:

1. **Create Account** (Free)
   - Go to https://africastalking.com
   - Sign up for free account
   - Verify email

2. **Get API Key**
   - Login to dashboard
   - Settings → API Key
   - Copy your **Sandbox API Key** (for testing)

3. **Configure in App**
   - Login as **Admin** (`admin` / `admin123`)
   - Go to **Settings** → **SMS Configuration**
   - Enter:
     - **API Key**: (paste your sandbox key)
     - **Username**: `sandbox`
     - **Use Sandbox**: ✅ ON
   - Click **Save Settings**
   - Test with a phone number

### Note:
- **Sandbox mode**: Free, SMS won't actually be delivered (for testing)
- **Production mode**: Requires credits (~2 RWF per SMS in Rwanda)
- The app works **without SMS API** (messages saved locally only)

---

## 🔗 FHIR API Setup (Already Configured)

The app uses the public HAPI FHIR server for testing:
- **URL**: `https://hapi.fhir.org/baseR4/`
- **Status**: Already configured, no setup needed
- **Note**: For production, replace with your organization's FHIR server

---

## 📊 Current Status Check

### Check Firebase Status:
The app will log in Logcat:
- ✅ `Firebase Cloud Sync initialized` - Working
- ⚠️ `Firebase initialization failed` - Not configured (app still works)

### Check SMS Status:
- Go to Settings → SMS Configuration
- Status shows: "Configured: true/false"

---

## ⚠️ Troubleshooting

### "Firebase not configured" warning:
- **Solution**: Download real `google-services.json` from Firebase Console
- **Alternative**: App works fine without Firebase (local storage only)

### "SMS not configured" error:
- **Solution**: Configure in Settings → SMS Configuration
- **Alternative**: Messages saved locally, not actually sent

### Network errors:
- Check internet connection
- Verify API URLs are accessible
- Check firewall settings

---

## 💡 Recommendation

For **development/testing**:
- ✅ Use local Room database (works offline)
- ✅ Use SMS sandbox (free testing)
- ⚠️ Firebase optional (can add later)

For **production**:
- ✅ Set up Firebase for cloud sync
- ✅ Configure production SMS API
- ✅ Replace FHIR URL with production server

