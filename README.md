# Immunization Planner & Tracker

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-orange.svg)](https://developer.android.com/)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-34-blue.svg)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Java-17-red.svg)](https://www.oracle.com/java/)
[![Gradle](https://img.shields.io/badge/Gradle-8.9-blue.svg)](https://gradle.org/)
[![FHIR](https://img.shields.io/badge/FHIR-R4-green.svg)](https://www.hl7.org/fhir/)

A comprehensive mobile-first system for managing child immunization schedules, tracking vaccine administration, and coordinating outreach activities through HL7® FHIR® integration.

## 📋 Table of Contents

- [Overview](#overview)
- [User Guide](#-user-guide)
- [Features](#features)
- [User Roles](#user-roles)
- [Languages Supported](#languages-supported)
- [Test Accounts](#test-accounts)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Building the Project](#building-the-project)
- [Project Structure](#project-structure)
- [FHIR Integration](#fhir-integration)
- [Screens](#screens)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [Troubleshooting](#troubleshooting)
- [License](#license)

## 🎯 Overview

### Problem Statement

Community health workers (CHWs) and caregivers often rely on paper registers or disconnected apps to decide which child needs which vaccine and when. Missed doses translate to low coverage, delayed disease protection, and high operational costs.

### Solution

A collaborative mobile-first system that ingests and shares immunization data through HL7® FHIR® services so that CHWs, parents, and district supervisors always have synchronized schedules, reminders, and coverage analytics.

### Key Benefits

- ✅ **Offline-First**: Works without internet connectivity, syncs when online
- ✅ **FHIR Compliant**: Integrates with national health information systems
- ✅ **Real-Time Sync**: Automatic synchronization with FHIR servers
- ✅ **Multi-Role Support**: Admin, CHW, Parent, and Health Officer roles
- ✅ **Multi-Language**: English, French, and Kinyarwanda support
- ✅ **Dark Mode**: Modern UI with light/dark theme support
- ✅ **Direct Communication**: SMS, WhatsApp, and Push notification channels
- ✅ **Comprehensive Tracking**: Complete immunization history and scheduling

---

## 📖 User Guide

This section provides step-by-step instructions for using the Immunization Planner & Tracker application.

### Getting Started

#### Step 1: Launch the App
When you open the app, you'll see the **Welcome Page** with three role options:
- 👨‍💼 **Administrator** - System management & oversight
- 🏥 **Community Health Worker (CHW)** - Register children & track immunizations
- 👨‍👩‍👧 **Parent/Guardian** - View child's immunization records

#### Step 2: Select Your Role
Tap on the card that matches your role. This will take you to the login page.

#### Step 3: Login
Enter your credentials:
- **Username**: Your assigned username (lowercase)
- **Password**: Your password
- Tap **Login**

> 💡 **Tip**: You can change the language on the Welcome page or Login page before logging in.

---

### 👨‍💼 Administrator Guide

As an Administrator, you have full access to manage the system.

#### Home Dashboard
After login, you'll see:
- List of all registered children
- Search bar to find specific children
- Status indicators (Due, Overdue, Completed)

#### Register a CHW
1. Tap the **menu icon** (☰) in the top-right corner
2. Select **Register CHW**
3. Fill in the CHW details:
   - Full Name
   - Username (for login)
   - Password
   - Phone Number (select country code)
   - Village
   - Email (optional)
4. Tap **Register CHW**
5. The new CHW account is created immediately

#### Send Notifications to CHWs
1. Tap the **menu icon** (☰)
2. Select **Notify CHW**
3. Choose a CHW from the dropdown (or send to all)
4. Select notification channel: SMS, Push, or WhatsApp
5. Choose message type: Reminder, Alert, or General
6. Select a message template or write custom message
7. Tap **Send to Selected** or **Send to All CHWs**

#### View Reports
1. Navigate to **Dashboard** from bottom navigation
2. View coverage statistics:
   - Children due for vaccines
   - Overdue count
   - Completed immunizations
   - Outreach sessions

---

### 🏥 Community Health Worker (CHW) Guide

As a CHW, you manage child registrations and immunizations in your area.

#### Home Screen
- View children in your assigned area
- Use the **search bar** to find children by name
- Children are sorted by most recently registered

#### Register a New Child
1. Tap the **menu icon** (☰)
2. Select **Register Child**
3. Enter **Child Information**:
   - Full Name
   - Date of Birth (select from calendar - no future dates allowed)
   - Village/Location
4. Enter **Guardian Information**:
   - Guardian Name
   - Phone Number (with country code)
   - Email (optional)
   - Address (optional)
5. Create **Guardian Login Account**:
   - Username (for parent to login)
   - Password
6. Tap **Register Child & Create Guardian Account**

> 💡 The system automatically generates the child's immunization schedule based on WHO guidelines.

#### View Child Details
1. Tap on a child from the list
2. View:
   - Child's profile
   - Immunization status
   - Next due vaccine
   - Guardian information
3. Tap **Track Immunization Doses** to:
   - Check/uncheck administered vaccines
   - View progress percentage
   - Filter by Given/Not Given/Overdue

#### Record Immunization
1. From child detail, tap **Track Immunization Doses**
2. Check the checkbox ☑️ for each vaccine administered
3. The card turns green with "GIVEN" badge
4. Tap **Save Immunization Record**
5. Progress bar updates automatically

#### Create Care Plans
1. Navigate to **Schedule** from bottom navigation
2. Tap **Care Plans** from menu
3. Select a child
4. Tap **Auto-Generate from WHO Schedule**
5. Review the generated schedule
6. Tap **Create Care Plan**

#### Send Communication to Parents
1. Tap menu icon (☰)
2. Select **Send Communication**
3. Select the child
4. Parent info auto-fills
5. Choose channel: SMS, WhatsApp, Push, or USSD
6. Select notification type
7. Write or select message
8. Tap **Send**

---

### 👨‍👩‍👧 Parent/Guardian Guide

As a Parent, you can view your child's immunization status and receive notifications.

#### Parent Dashboard
After login, you'll see:
- **Welcome message** with your name
- **My Child** card showing:
  - Child's name
  - Immunization status
  - Next due vaccine
- **Notifications** from your CHW
- **Contact CHW** buttons

#### View Child Information
1. Tap on **My Child** card
2. View detailed information:
   - Child's age and village
   - Immunization status (Fully Immunized / Due / Overdue)
   - Next vaccine and due date
   - Immunization schedule
3. Tap **Track Immunization Doses** to see:
   - All vaccines in the WHO schedule
   - Which vaccines are given ✅
   - Which are pending ⏳
   - Which are overdue ⚠️

#### Contact Your CHW
From the Parent Dashboard:
- **📞 Call** - Tap to call your CHW directly
- **💬 WhatsApp** - Opens WhatsApp chat with CHW

#### View Notifications
1. Navigate to **Notifications** from bottom navigation
2. View all reminders and messages from CHW/Admin
3. Notifications show:
   - Message content
   - Channel (SMS, Push, WhatsApp)
   - Date received

---

### ⚙️ Settings Guide

All users can access Settings to customize the app.

#### Change Language
1. Tap **Settings** from menu
2. Select **Language**
3. Choose from:
   - 🇺🇸 English
   - 🇫🇷 Français (French)
   - 🇷🇼 Ikinyarwanda
4. App will restart with new language

#### Change Theme
1. Tap **Settings**
2. Toggle **Dark Mode**
3. Choose:
   - Light Mode ☀️
   - Dark Mode 🌙
   - System Default 📱

#### Logout
1. Tap **Settings**
2. Tap **Logout**
3. You'll return to the Welcome page

---

### 📱 Phone Number Entry

When entering phone numbers (registration, contacts):

1. **Select Country** from dropdown
   - 🇷🇼 Rwanda (+250)
   - 🇺🇬 Uganda (+256)
   - 🇰🇪 Kenya (+254)
   - And 40+ more countries

2. **Enter Digits** (without country code)
   - The system shows expected digit count
   - Counter shows digits entered vs. maximum
   - Validation prevents incorrect entries

3. **Examples**:
   - Rwanda: Enter 9 digits (e.g., 781234567)
   - USA: Enter 10 digits (e.g., 5551234567)
   - Kenya: Enter 9-10 digits

---

### 📅 WHO Immunization Schedule

The app follows World Health Organization (WHO) guidelines:

| Age | Vaccines |
|-----|----------|
| **At Birth** | BCG, Hepatitis B, OPV-0 |
| **6 Weeks** | Pentavalent-1, OPV-1, PCV-1, Rotavirus-1 |
| **10 Weeks** | Pentavalent-2, OPV-2, PCV-2, Rotavirus-2 |
| **14 Weeks** | Pentavalent-3, OPV-3, PCV-3, Rotavirus-3, IPV |
| **9 Months** | Measles-1, Yellow Fever, Vitamin A |
| **15-18 Months** | Measles-2, DTP Booster, Vitamin A |

---

### ❓ Frequently Asked Questions

**Q: How do I reset my password?**
A: On the login page, tap "Forgot Password?" and follow the instructions.

**Q: Can I use the app offline?**
A: Yes! The app works offline. Data syncs automatically when you reconnect to the internet.

**Q: How do I know when my child's next vaccine is due?**
A: Check the "Next Immunization" section on the Child Detail page or Parent Dashboard.

**Q: What do the status colors mean?**
- 🟢 **Green/Completed**: Vaccine has been administered
- 🟡 **Yellow/Due**: Vaccine is due soon
- 🔴 **Red/Overdue**: Vaccine is past due date

**Q: How do I contact my assigned CHW?**
A: From the Parent Dashboard, use the "Call" or "WhatsApp" buttons.

**Q: Can I register my own child?**
A: Child registration is done by CHWs. Contact your local CHW to register your child.

---

## 👥 User Roles

| Role | Description | Key Features |
|------|-------------|--------------|
| **Admin** | System Administrator | Register CHW, Send notifications to CHW, Full access to all features, Reports |
| **CHW** | Community Health Worker | Register children, Record immunizations, Send communications, Manage appointments |
| **Parent/Guardian** | Child's caregiver | View child info, Receive notifications, Contact CHW directly, View immunization status |
| **Health Officer** | District Supervisor | Supervision, Reporting, Coverage analytics |

### Role-Based Navigation

```
Admin/CHW View:
┌─────────────────────────────────────────────────────┐
│  🏠 Home  │  🔔 Notifications  │  📅 Schedule  │  📋 Reminders  │  📊 Dashboard  │
└─────────────────────────────────────────────────────┘

Parent View:
┌───────────────────────────────────────┐
│  🏠 Home  │  🔔 Notifications  │  📋 Reminders  │
└───────────────────────────────────────┘
```

## 🌐 Languages Supported

| Language | Code | Status |
|----------|------|--------|
| 🇺🇸 English | `en` | ✅ Default |
| 🇫🇷 Français (French) | `fr` | ✅ Supported |
| 🇷🇼 Ikinyarwanda | `rw` | ✅ Supported |

Language can be changed:
- On the **Login screen** (before entering the app)
- In **Settings** (after login)

## 🔑 Test Accounts

### Admin Account
| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin123` | System Admin |

### CHW Accounts
| Username | Password | Role |
|----------|----------|------|
| `chwruth` | `chw123` | CHW - Ruth Gwiza |
| `chwnziza` | `chw123` | CHW - Nziza Benjamin |
| `testchw` | `test123` | Test CHW |

### Parent Accounts
| Username | Password | Child |
|----------|----------|-------|
| `cyubahiro` | `parent123` | Cyubahiro Eddy Prince |
| `ruthgwiza` | `parent123` | Gwiza Ruth |
| `nzizabenjamin` | `parent123` | Nziza Benjamin Jr |
| `barakajohnson` | `parent123` | Baraka Joy |
| `testparent` | `test123` | Test Child |

### Health Officer Accounts
| Username | Password | Role |
|----------|----------|------|
| `healthofficer` | `health123` | Health Officer |
| `supervisor` | `super123` | Health Officer - Supervisor |

## ✨ Features

### Core Features

1. **Home Dashboard**
   - Priority child list with vaccine due dates
   - Status badges (due, overdue, completed, defaulter)
   - Banner image display
   - Quick access to child details and schedules

2. **Parent Dashboard**
   - Personalized welcome with parent name
   - Child count and upcoming immunizations
   - Notifications from CHW/Admin
   - Direct CHW contact (Call, WhatsApp, SMS)
   - Child information card with immunization status

3. **Child Management**
   - Detailed child profiles with caregiver information
   - Immunization timeline and history
   - Village and location tracking
   - Parent-child linking via guardianId

4. **Admin Features**
   - **Register CHW**: Create accounts for Community Health Workers
   - **Notify CHW**: Send SMS/Push/WhatsApp notifications to selected or all CHWs
   - Quick message templates for common notifications
   - View list of registered CHWs

5. **Smart Scheduling**
   - Auto-generated visit plans per village
   - Facility vs. outreach session coordination
   - Appointment management with FHIR integration

6. **Reminder System**
   - Multi-channel reminders (SMS, Push, WhatsApp, USSD)
   - FHIR Communication resource mapping
   - Reminder queue management
   - Notification type categories

7. **Coverage Dashboard**
   - Aggregated statistics (due, overdue, completed)
   - Outreach session tracking
   - Real-time data synchronization

8. **User Authentication**
   - Welcome page with role selection
   - Secure login system
   - Role-based access control
   - Session management
   - Forgot password functionality
   - Accounts created by CHW/Admin only (no public signup)

9. **Settings**
   - Dark/Light mode toggle
   - Language selection
   - System theme support
   - User preferences

## 🛠 Tech Stack

### Core Technologies

- **Language**: Java 17
- **Platform**: Android (API 24+)
- **UI Framework**: Android View System with Material Design 3
- **Architecture**: MVVM with Repository Pattern
- **Database**: Room Database (SQLite)
- **Networking**: Retrofit 2.9.0 + OkHttp
- **JSON Parsing**: Gson 2.10.1
- **Dependency Injection**: Manual (Repository Pattern)

### Key Libraries

```gradle
// UI & Material Design
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.12.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

// Database
implementation 'androidx.room:room-runtime:2.6.1'
annotationProcessor 'androidx.room:room-compiler:2.6.1'

// Networking
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
implementation 'com.squareup.okhttp3:okhttp:4.12.0'

// Preferences
implementation 'androidx.preference:preference:1.2.1'
```

### Build Tools

- **Gradle**: 8.9
- **Android Gradle Plugin**: 8.7.3
- **Kotlin**: 1.9.24 (for build scripts only)
- **Compile SDK**: 34
- **Target SDK**: 34
- **Min SDK**: 24

## 🏗 Architecture

### Design Patterns

- **Repository Pattern**: Abstracts data sources (local DB + remote API)
- **MVVM Architecture**: Separation of concerns between UI and business logic
- **DAO Pattern**: Type-safe database queries with Room
- **Offline-First**: Local database as primary source, background sync

### Architecture Layers

```
┌─────────────────────────────────────┐
│         UI Layer                    │
│  (Activities, Fragments, Adapters)  │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│      Repository Layer               │
│  (Data abstraction & sync logic)    │
└──────────────┬──────────────────────┘
               │
    ┌──────────┴──────────┐
    │                     │
┌───▼──────┐      ┌──────▼──────┐
│  Local   │      │   Remote    │
│ Database │      │  FHIR API   │
│  (Room)  │      │  (Retrofit) │
└──────────┘      └─────────────┘
```

For detailed architecture documentation, see [Docs/ClassDiagram.md](Docs/ClassDiagram.md).

## 📦 Prerequisites

Before you begin, ensure you have:

- **Java Development Kit (JDK)**: Version 17 or higher
  - Download from [Adoptium](https://adoptium.net/) or use Android Studio's embedded JDK
- **Android Studio**: Latest version (Hedgehog or newer recommended)
- **Android SDK**: API Level 24+ installed
- **Git**: For version control

### System Requirements

- **Operating System**: Windows 10+, macOS 10.15+, or Linux
- **RAM**: Minimum 8GB (16GB recommended)
- **Disk Space**: At least 2GB free space

## 🚀 Installation

### 1. Clone the Repository

```bash
git clone https://gitlab.com/nzizabenjamin/final-project-group-ae.git
cd "project of mobile prog"
```

### 2. Open in Android Studio

1. Launch Android Studio
2. Select **File → Open**
3. Navigate to the project directory
4. Click **OK**

### 3. Configure JDK

1. Go to **File → Project Structure → SDK Location**
2. Set **JDK Location** to Java 17 (or use Android Studio's embedded JDK)
3. Click **Apply** and **OK**

### 4. Sync Project

1. Click **Sync Project with Gradle Files** (elephant icon)
2. Wait for Gradle sync to complete

## 🔨 Building the Project

### Using Android Studio

1. Click the **Run** button (green play icon) or press `Shift + F10`
2. Select a device/emulator
3. Wait for the app to build and launch

### Using Command Line

#### Build Debug APK

```bash
# Windows
.\gradlew.bat assembleDebug

# Linux/macOS
./gradlew assembleDebug
```

The APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

#### Install on Connected Device

```bash
# Windows
.\gradlew.bat installDebug

# Linux/macOS
./gradlew installDebug
```

#### Clean Build

```bash
.\gradlew.bat clean
.\gradlew.bat assembleDebug
```

## 📁 Project Structure

```
project-of-mobile-prog/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/finalprojectgroupae/immunization/
│   │       │   ├── data/
│   │       │   │   ├── api/              # FHIR API integration
│   │       │   │   ├── database/         # Room database (entities, DAOs)
│   │       │   │   ├── model/            # UI models
│   │       │   │   ├── repository/       # Repository pattern implementation
│   │       │   │   ├── AuthManager.java  # Authentication manager
│   │       │   │   └── ChildDataSeeder.java  # Seeds child data for parents
│   │       │   ├── ui/
│   │       │   │   ├── adapters/         # RecyclerView adapters
│   │       │   │   ├── ParentDashboardFragment.java  # Parent-specific dashboard
│   │       │   │   └── *Fragment.java    # UI fragments
│   │       │   ├── utils/
│   │       │   │   ├── ThemeManager.java    # Theme management
│   │       │   │   └── LanguageManager.java # Multi-language support
│   │       │   ├── RegisterCHWActivity.java    # Admin: Register CHW
│   │       │   ├── NotifyCHWActivity.java      # Admin: Notify CHW
│   │       │   ├── ChildDetailActivity.java    # Child information view
│   │       │   └── *Activity.java              # Other activities
│   │       ├── res/
│   │       │   ├── layout/               # XML layouts
│   │       │   ├── values/               # Strings (English), colors, themes
│   │       │   ├── values-fr/            # French translations
│   │       │   ├── values-rw/            # Kinyarwanda translations
│   │       │   ├── values-night/         # Dark theme resources
│   │       │   ├── drawable/             # Drawable resources & icons
│   │       │   └── menu/                 # Menu definitions
│   │       └── AndroidManifest.xml
│   └── build.gradle
├── Docs/
│   ├── ClassDiagram.md                   # Detailed class diagram
│   ├── SRS.md                            # Software Requirements Specification
│   └── screens/                          # UI mockups
├── photos/                               # Banner images
├── gradle/
│   └── wrapper/                          # Gradle wrapper
├── build.gradle                          # Project-level build config
├── settings.gradle                       # Project settings
├── gradle.properties                     # Gradle properties
├── README.md                             # This file
└── TROUBLESHOOTING.md                    # Troubleshooting guide
```

## 🔌 FHIR Integration

**FHIR is the key resource for all health information in this application.** The system follows HL7 FHIR R4 standards for interoperability with national health information systems.

### Supported FHIR Resources

| FHIR Resource | Purpose | Implementation |
|--------------|---------|----------------|
| `Patient` | Child/patient profiles | `FhirPatient`, `ChildEntity` |
| `Immunization` | Vaccine administration records | `FhirImmunization`, `ImmunizationEntity` |
| `Appointment` | Scheduled visits and sessions | `FhirAppointment`, `AppointmentEntity` |
| `Communication` | Reminders and notifications | `FhirCommunication`, `ReminderEntity` |
| `CarePlan` | WHO Immunization schedules | `FhirCarePlan`, `CarePlanEntity` |
| `Bundle` | Batch operations | `FhirBundle` |
| `ImmunizationRecommendation` | Vaccine forecasting | Via API |

### WHO Immunization Schedule

Care plans are automatically generated based on **WHO International Immunization Guidelines**:

| Age | Vaccines |
|-----|----------|
| **At Birth** | BCG, Hepatitis B (birth dose), OPV-0 |
| **6 weeks** | Pentavalent-1 (DTP-HepB-Hib), OPV-1, PCV-1, Rotavirus-1 |
| **10 weeks** | Pentavalent-2, OPV-2, PCV-2, Rotavirus-2 |
| **14 weeks** | Pentavalent-3, OPV-3, PCV-3, Rotavirus-3, IPV-1 |
| **9 months** | Measles-1, Yellow Fever, Vitamin A |
| **15-18 months** | Measles-2, DTP Booster, Vitamin A-2 |

The `ImmunizationScheduleManager` class automatically:
- Calculates due dates based on child's birth date
- Determines vaccine status (due, overdue, upcoming, completed)
- Generates care plans with WHO-recommended vaccines
- Syncs care plans to FHIR servers for national reporting

### API Configuration

The default FHIR server endpoint is configured in `ApiClient.java`:

```java
private static final String BASE_URL = "https://hapi.fhir.org/baseR4/";
```

To change the FHIR server:

1. Update `BASE_URL` in `app/src/main/java/.../data/api/ApiClient.java`
2. Ensure the server supports FHIR R4
3. Configure authentication if required (OAuth2/SMART-on-FHIR)

### Synchronization

- **Offline-First**: All data is stored locally in Room database
- **Background Sync**: Unsynced entities are synchronized when online
- **Conflict Resolution**: Last-write-wins strategy
- **Status Tracking**: `synced` flag tracks synchronization status

## 📱 Screens

| Screen | Description | Access |
|--------|-------------|--------|
| **Welcome** | Role selection page with Admin/CHW/Parent cards | All users (first screen) |
| **Login** | User authentication (role pre-selected) | All users |
| **Forgot Password** | Reset password | All users |
| **Home** | Priority child roster with search and banner | Admin, CHW |
| **Parent Dashboard** | Personalized view with child info, notifications, CHW contact | Parents |
| **Child Detail** | Individual child immunization status | All users |
| **Immunization Tracking** | Checkbox-based vaccine tracking with progress | Admin, CHW |
| **Schedule** | Upcoming appointments | Admin, CHW |
| **Notifications** | Reminders from CHW/Admin | All users |
| **Care Plans** | WHO-based immunization schedules | Admin, CHW |
| **Dashboard** | Coverage statistics | Admin, CHW |
| **Register Child** | Register new child with guardian account | Admin, CHW |
| **Register CHW** | Create CHW accounts | Admin only |
| **Notify CHW** | Send messages to CHWs | Admin only |
| **Send Communication** | Send reminders to parents | CHW |
| **Settings** | Theme & language preferences | All users |

UI mockups are available in `Docs/screens/`.

## 📚 Documentation

- **[Software Requirements Specification](Docs/SRS.md)**: Complete SRS with use cases, class diagrams, and data flow
- **[Class Diagram](Docs/ClassDiagram.md)**: Detailed system architecture and class relationships
- **[Troubleshooting Guide](TROUBLESHOOTING.md)**: Common issues and solutions

## 🤝 Contributing

### Branch Naming Convention

Work on branches named after your student ID:

```
26082-ruth.gwiza
26240-nzizabenjamin
24881-cyubahiroeddyprince
...
```

### Workflow

1. **Create a branch** from `main`
   ```bash
   git checkout -b your-student-id
   ```

2. **Make your changes** and commit
   ```bash
   git add .
   git commit -m "Description of changes"
   ```

3. **Push to remote**
   ```bash
   git push origin your-student-id
   ```

4. **Create a Pull Request** to `main` for peer review

5. **After approval**, merge the PR

### Code Style

- Follow Android Java coding conventions
- Use meaningful variable and method names
- Add comments for complex logic
- Keep methods focused and small
- Use View Binding for all layouts

### Documentation

- Update `Docs/SRS.md` for requirement changes
- Update `Docs/ClassDiagram.md` for architecture changes
- Update this README for new features or setup changes

## 🔧 Troubleshooting

### Common Issues

#### Build Errors

**Java Version Mismatch**
- **Error**: "Unsupported class file major version 66"
- **Solution**: Use Java 17 or configure Android Studio to use embedded JDK

**Resource Linking Failed**
- **Error**: "error: failed linking file resources"
- **Solution**: Check XML resources for syntax errors, ensure all referenced resources exist

#### Runtime Errors

**App Crashes on Startup**
- Check Logcat for error messages
- Verify all layout files exist
- Check database initialization

**Database Errors**
- Clear app data: Settings → Apps → Your App → Clear Data
- Uninstall and reinstall the app

**Invalid Credentials on Login**
- Wait a moment after app launch for user seeding
- Ensure username is lowercase
- Check the Test Accounts section for valid credentials

### Getting Help

1. Check [TROUBLESHOOTING.md](TROUBLESHOOTING.md) for detailed solutions
2. Review Logcat output in Android Studio
3. Check GitHub Issues (if applicable)
4. Consult team members

## 🔐 Security Notes

- **API Keys**: Never commit API keys or credentials to Git
- **PHI (Protected Health Information)**: Follow HIPAA guidelines for production
- **Authentication**: Use OAuth2/SMART-on-FHIR for production FHIR servers
- **Local Storage**: Room database is encrypted at rest on Android 10+

## 📝 License

This project is developed for educational purposes as part of a group project.

## 👥 Team Members

| Name | Student ID | Branch |
|------|------------|--------|
| Ruth Gwiza | 26082 | 26082 |
| Nziza Benjamin | 26240 | 26240 |
| Cyubahiro Eddy Prince | 24881 | 24881 |
| Baraka Johnson Bright | 25583 | 25583 |
| Tonkuba Decon | 25713 | 25713 |
| Manira Theoneste | 26078 | 26078 |
| Kidda Vinah | 25231 | 25231 |
| Munezero Eugene | 26509 | 26509 |
| Serge Dukuziyaremye | 26084 | 26084 |
| Ineza 74 | 25948 | 25948 |

## 🙏 Acknowledgments

- HL7 FHIR for healthcare interoperability standards
- Android Jetpack team for Room, Navigation, and other libraries
- Material Design team for the design system
- HAPI FHIR for the sandbox server

---

**Last Updated**: December 18, 2024  
**Version**: 2.1  
**Status**: Active Development

For questions or issues, please refer to the documentation or contact the development team.
