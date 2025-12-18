<<<<<<< HEAD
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
- [Features](#features)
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
- ✅ **Multi-User Support**: Admin and User roles with appropriate permissions
- ✅ **Dark Mode**: Modern UI with light/dark theme support
- ✅ **Comprehensive Tracking**: Complete immunization history and scheduling

## ✨ Features

### Core Features

1. **Home Dashboard**
   - Priority child list with vaccine due dates
   - Status badges (due, overdue, completed, defaulter)
   - Quick access to child details and schedules

2. **Child Management**
   - Detailed child profiles with caregiver information
   - Immunization timeline and history
   - Village and location tracking

3. **Smart Scheduling**
   - Auto-generated visit plans per village
   - Facility vs. outreach session coordination
   - Appointment management with FHIR integration

4. **Reminder System**
   - Multi-channel reminders (SMS, Push, WhatsApp)
   - FHIR Communication resource mapping
   - Reminder queue management

5. **Coverage Dashboard**
   - Aggregated statistics (due, overdue, completed)
   - Outreach session tracking
   - Real-time data synchronization

6. **User Authentication**
   - Secure login/signup system
   - Role-based access (Admin/User)
   - Session management

7. **Settings**
   - Dark/Light mode toggle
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
git clone <repository-url>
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
│   │       │   │   └── AuthManager.java  # Authentication manager
│   │       │   ├── ui/
│   │       │   │   ├── adapters/         # RecyclerView adapters
│   │       │   │   └── *Fragment.java    # UI fragments
│   │       │   ├── utils/
│   │       │   │   └── ThemeManager.java # Theme management
│   │       │   └── *Activity.java        # Activities
│   │       ├── res/
│   │       │   ├── layout/               # XML layouts
│   │       │   ├── values/                # Strings, colors, themes
│   │       │   ├── values-night/          # Dark theme resources
│   │       │   ├── drawable/              # Drawable resources
│   │       │   └── menu/                  # Menu definitions
│   │       └── AndroidManifest.xml
│   └── build.gradle
├── Docs/
│   ├── ClassDiagram.md                   # Detailed class diagram
│   ├── SRS.md                            # Software Requirements Specification
│   └── screens/                           # UI mockups
├── gradle/
│   └── wrapper/                           # Gradle wrapper
├── build.gradle                           # Project-level build config
├── settings.gradle                        # Project settings
├── gradle.properties                      # Gradle properties
├── README.md                              # This file
└── TROUBLESHOOTING.md                     # Troubleshooting guide
```

## 🔌 FHIR Integration

### Supported FHIR Resources

| FHIR Resource | Purpose | Implementation |
|--------------|---------|----------------|
| `Patient` | Child/patient profiles | `FhirPatient`, `ChildEntity` |
| `Immunization` | Vaccine administration records | `FhirImmunization`, `ImmunizationEntity` |
| `Appointment` | Scheduled visits and sessions | `FhirAppointment`, `AppointmentEntity` |
| `Communication` | Reminders and notifications | `FhirCommunication`, `ReminderEntity` |
| `Bundle` | Batch operations | `FhirBundle` |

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

### FHIR Resource Mapping

```
ChildEntity          ↔  FhirPatient
ImmunizationEntity   ↔  FhirImmunization
AppointmentEntity    ↔  FhirAppointment
ReminderEntity       ↔  FhirCommunication
```

## 📱 Screens

| Screen | Description | Features |
|--------|-------------|----------|
| **Login** | User authentication | Role selection (Admin/User), secure login |
| **Home** | Priority child roster | Status badges, quick actions, hero card |
| **Child Detail** | Individual child profile | Timeline, care plan, contact info |
| **Schedule** | Upcoming appointments | Facility/outreach sessions, dates, locations |
| **Reminders** | Reminder queue | Multi-channel reminders, status tracking |
| **Dashboard** | Coverage statistics | Aggregated data, filters, quick actions |
| **Settings** | App preferences | Theme selection, user settings |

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

- Ruth Gwiza (26082)
- Nziza Benjamin (26240)
- Cyubahiro Eddy Prince (24881)
- Baraka Johnson Bright (25583)
- Tonkuba Decon (25713)
- Manira Theoneste (26078)
- Kidda Vinah (25231)
- Munezero Eugene (26506)
- Serge Dukuziyaremye (26084)
- Ineza 74 (25948)

## 🙏 Acknowledgments

- HL7 FHIR for healthcare interoperability standards
- Android Jetpack team for Room, Navigation, and other libraries
- Material Design team for the design system
- HAPI FHIR for the sandbox server

---

**Last Updated**: 2024  
**Version**: 1.0  
**Status**: Active Development

For questions or issues, please refer to the documentation or contact the development team.
=======
🩺 VaxiTrack — Smart Immunization Planner & Tracker



🧩 SECTION 1 — Project Overview (Ruth Ishimwe Gwiza, ID: 26082)


📘 Summary
VaxiTrack is a mobile-based solution that helps parents and community health workers (CHWs) monitor and manage child immunization schedules. It ensures that every child receives their vaccines on time and that caregivers are reminded automatically before each dose.

🎯 Objectives

Provide digital immunization tracking
Reduce missed vaccination appointments
Centralize child health data using FHIR APIs
Improve CHW efficiency through reminders and reports


💡 Problem Statement
Many children miss vaccines due to poor follow-up and manual tracking. VaxiTrack solves this by providing automated reminders, access to vaccination history, and real-time data synchronization.


⚙️ SECTION 2 — Technical Architecture (Baraka Johnson Bright, ID: 25583)


🛠️ Tools & Frameworks



Component
Technology




Mobile Platform
Android (Java/Kotlin)


API Standard
HL7 FHIR R4 (HAPI FHIR Test Server)


Database
SQLite (for local storage)


Networking
Retrofit2 / OkHttp


UI Design
XML + Material Design


Notifications
AlarmManager / Firebase Cloud Messaging




🔗 System Layers


UI Layer — Screens for vaccines, reminders, and profiles.

### 🔔 *SECTION 7 — Notifications & Reminders (Habamenshi Ineza Darryl 25948)

#### ⏰ Reminder System

* Android AlarmManager triggers notifications before vaccine due dates
* Firebase Cloud Messaging used for real-time alerts if connected to server

#### 🔄 Notification Flow

1. Retrieve vaccine due dates from CarePlan
2. Schedule local notifications using AlarmManager
3. Log each reminder via Communication resource

#### 📨 Example Use Case

> “John (Age 1) is due for Polio Vaccine tomorrow.”
> Parents receive push notification 24h before and on the day of vaccination.

---


Data Layer — Local database and API sync.

Integration Layer — FHIR RESTful APIs for Patient, Immunization, Appointment, CarePlan, Communication.

>>>>>>> 40ac1f14b2ad163cf38ccc93943a10cc930d3cb8
