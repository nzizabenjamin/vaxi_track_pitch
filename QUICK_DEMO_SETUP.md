# 🚀 VaxiTrack Quick Demo Setup Guide

## ⚡ Quick Start (5 Minutes)

### Prerequisites
- Android Studio (latest version)
- Android device/emulator (API 24+)
- Internet connection (for first build only)

### Step 1: Build the App
```bash
# In Android Studio Terminal or Command Prompt
cd "C:\Users\LENOVO\AndroidStudioProjects\project of mobile prog(with correct colors)"
gradlew assembleDebug
```

Or simply click **Run** in Android Studio.

### Step 2: Install & Launch
1. Install the generated APK: `app/build/outputs/apk/debug/app-debug.apk`
2. Launch the app on your device/emulator

### Step 3: Login
Use these pre-configured accounts:

**Admin Account:**
- Username: `admin`
- Password: `admin123`
- Role: Admin

**CHW Account (Community Health Worker):**
- Username: `ruth.gwiza`
- Password: `26082`
- Role: User

### Step 4: Load Demo Data
1. After logging in, tap the **menu (⋮)** in the top-right
2. Select **"Load Sample Data"**
3. Wait 2-3 seconds for data to populate
4. You'll see 5 sample children with complete vaccination schedules

## 📱 Demo Features to Test

### ✅ Patient Registration
1. Tap menu → **"Register New Child"**
2. Fill in child information:
   - First Name: "Test"
   - Last Name: "Child"
   - Date of Birth: (select any date)
   - Gender: Select one
   - Guardian Name: "Test Guardian"
   - Guardian Phone: "+250788123456"
   - Village: "Demo Village"
   - District: "Demo District"
3. Tap **"Register Child"**
4. A vaccination schedule is automatically generated!

### ✅ Record Vaccination
1. Tap menu → **"Record Vaccination"**
2. Select a patient from the dropdown
3. Select a scheduled dose
4. Enter vaccination details:
   - Date Administered: (select date)
   - Lot Number: "LOT123456"
   - Route: "intramuscular"
   - Site: "left arm"
5. Tap **"Record Vaccination"**
6. The scheduled dose is marked as completed!

### ✅ View Schedule
1. Navigate to **Schedule** tab (bottom navigation)
2. See all upcoming vaccinations for the next 30 days
3. View patient names, vaccine types, dates, and status

### ✅ View Dashboard
1. Navigate to **Dashboard** tab
2. See coverage statistics
3. View due and overdue vaccinations

### ✅ Notifications
- Notifications are automatically scheduled when:
  - A new child is registered
  - A vaccination schedule is generated
- Reminders are set for 7, 3, and 1 day before due dates
- Test notifications by adjusting device time (advanced)

## 🎯 Demo Data Included

### Sample Patients (Auto-loaded)
1. **Aisha Uwera** - 3 months old, female
2. **Jean Mugabo** - 6 months old, male
3. **Grace Uwase** - 1 year 2 months, female
4. **David Nkusi** - 1 month old, male
5. **Hope Mutesi** - 2 years old, female

### Vaccine Definitions (Pre-loaded)
- BCG
- DTP (Diphtheria, Tetanus, Pertussis)
- Polio
- Measles
- Hepatitis B
- And more...

### Vaccination Schedules
- Each patient has a complete vaccination schedule
- Schedules are based on birth date and age
- Statuses: Scheduled, Due, Overdue, Completed

## 🔧 Troubleshooting

### App Crashes on Launch
- Clear app data: Settings → Apps → VaxiTrack → Clear Data
- Reinstall the app

### No Data Showing
- Make sure you tapped "Load Sample Data" from the menu
- Check that you're logged in as Admin or CHW (not parent role)

### Schedule is Empty
- Load sample data first
- Check that patients were created successfully
- Navigate to Home tab to see patient list

### Notifications Not Working
- Grant notification permissions when prompted
- Check device notification settings
- Notifications are scheduled for future dates (may not appear immediately)

## 📦 Build Variants

### Debug Build (Recommended for Demo)
```bash
gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release Build
```bash
gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk`

## 🌐 FHIR Server Setup (Optional)

The app is configured to sync with HAPI FHIR test server:
- Base URL: `http://hapi.fhir.org/baseR4`
- Can be changed in `Constants.java`

**Note:** For demo purposes, the app works completely offline. FHIR sync is optional.

## 📝 Quick Demo Script

### 5-Minute Demo Flow:
1. **Login** (30 sec)
   - Use admin account
   - Show login screen

2. **Load Sample Data** (30 sec)
   - Tap menu → Load Sample Data
   - Show data being populated

3. **View Dashboard** (1 min)
   - Show patient count
   - Show due vaccinations
   - Show coverage stats

4. **Register New Child** (1 min)
   - Fill registration form
   - Show schedule generation

5. **Record Vaccination** (1 min)
   - Select patient
   - Record a vaccination
   - Show status update

6. **View Schedule** (1 min)
   - Show upcoming appointments
   - Show different statuses (due, overdue, scheduled)

## 🎓 For School Presentation

### Key Points to Highlight:
1. **Offline-First Design** - Works without internet
2. **Automatic Schedule Generation** - Based on birth date
3. **Smart Notifications** - Reminders before due dates
4. **FHIR Integration** - Ready for health system integration
5. **CHW-Friendly** - Simple interface for field workers
6. **Data Sync** - Background sync when online

### Demo Tips:
- Start with empty app, then load sample data to show the transformation
- Register a new child to show the complete workflow
- Record a vaccination to show status updates
- Show the schedule view to demonstrate upcoming appointments
- Mention that notifications are scheduled automatically

## 📞 Support

For issues or questions:
- Check the README.md for detailed documentation
- Review the SRS.md for system requirements
- Check build logs in `build_log.txt`

---

**Ready to Demo! 🎉**

Build the app, install it, load sample data, and you're ready to present!


