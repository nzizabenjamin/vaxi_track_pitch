# Simple Detailed Class Diagram - Immunization Planner & Tracker

This document provides a clear, well-explained class diagram of the entire Immunization Planner & Tracker application, organized by architectural layers.

## 📊 Complete Class Diagram

```mermaid
classDiagram
    %% ============================================
    %% PRESENTATION LAYER (UI)
    %% ============================================
    
    class LoginActivity {
        <<Activity>>
        -ActivityLoginBinding binding
        -AuthManager authManager
        +onCreate(Bundle)
        -attemptLogin()
        -navigateToDashboard()
        -getSelectedRole() String
        -clearErrors()
    }
    
    class SignUpActivity {
        <<Activity>>
        -ActivitySignUpBinding binding
        -AuthManager authManager
        +onCreate(Bundle)
        -attemptSignUp()
        -getSelectedRole() String
    }
    
    class MainActivity {
        <<Activity>>
        -ActivityMainBinding binding
        -AuthManager authManager
        +onCreate(Bundle)
        +navigateToTab(int)
        -openFragment(Fragment, String)
        -navigateToLogin()
    }
    
    class SettingsActivity {
        <<Activity>>
        -ActivitySettingsBinding binding
        +onCreate(Bundle)
    }
    
    class HomeFragment {
        <<Fragment>>
        -FragmentHomeBinding binding
        -ChildRosterAdapter adapter
        +onCreateView() View
        -setupRecyclerView()
        -populateHeroCard()
    }
    
    class ChildDetailFragment {
        <<Fragment>>
        -FragmentChildDetailBinding binding
        +onCreateView() View
        -populateTimeline()
    }
    
    class ScheduleFragment {
        <<Fragment>>
        -FragmentScheduleBinding binding
        -AppointmentAdapter adapter
        +onCreateView() View
    }
    
    class RemindersFragment {
        <<Fragment>>
        -FragmentRemindersBinding binding
        -ReminderAdapter adapter
        +onCreateView() View
    }
    
    class DashboardFragment {
        <<Fragment>>
        -FragmentDashboardBinding binding
        +onCreateView() View
        -populateStats()
    }
    
    class SettingsFragment {
        <<PreferenceFragment>>
        +onCreatePreferences(Bundle, String)
    }
    
    class ChildRosterAdapter {
        <<RecyclerView.Adapter>>
        -List~Child~ items
        +submitList(List~Child~)
        +onCreateViewHolder() ChildViewHolder
        +onBindViewHolder(ChildViewHolder, int)
    }
    
    class AppointmentAdapter {
        <<RecyclerView.Adapter>>
        -List~Appointment~ items
        +submitList(List~Appointment~)
    }
    
    class ReminderAdapter {
        <<RecyclerView.Adapter>>
        -List~Reminder~ items
        +submitList(List~Reminder~)
    }
    
    %% ============================================
    %% DOMAIN LAYER (Business Models)
    %% ============================================
    
    class Child {
        <<Model>>
        -String id
        -String name
        -String caregiver
        -String village
        -String dueVaccine
        -String dueDate
        -String status
        -int months
        +getId() String
        +getName() String
        +getStatus() String
    }
    
    class Appointment {
        <<Model>>
        -String title
        -String location
        -String date
        -String time
        -String mode
        +getTitle() String
        +getLocation() String
    }
    
    class Reminder {
        <<Model>>
        -String channel
        -String recipient
        -String message
        -String status
        +getChannel() String
        +getStatus() String
    }
    
    class DashboardStat {
        <<Model>>
        -String label
        -String value
        -String subtitle
        +getLabel() String
        +getValue() String
    }
    
    %% ============================================
    %% DATA LAYER - DATABASE (Room)
    %% ============================================
    
    class AppDatabase {
        <<Room Database>>
        -static AppDatabase INSTANCE
        +getInstance(Context) AppDatabase
        +userDao() UserDao
        +childDao() ChildDao
        +appointmentDao() AppointmentDao
        +reminderDao() ReminderDao
        +immunizationDao() ImmunizationDao
    }
    
    class UserEntity {
        <<Entity>>
        +String username
        +String name
        +String password
        +String role
        +long createdAt
        +long lastLoginAt
    }
    
    class ChildEntity {
        <<Entity>>
        +String id
        +String name
        +String caregiver
        +String village
        +String dueVaccine
        +String status
        +String fhirPatientId
        +boolean synced
        +long createdAt
    }
    
    class AppointmentEntity {
        <<Entity>>
        +String id
        +String childId
        +String title
        +String location
        +long dateTime
        +String mode
        +String fhirAppointmentId
        +boolean synced
    }
    
    class ReminderEntity {
        <<Entity>>
        +String id
        +String childId
        +String channel
        +String message
        +String status
        +String fhirCommunicationId
        +boolean synced
    }
    
    class ImmunizationEntity {
        <<Entity>>
        +String id
        +String childId
        +String vaccineCode
        +String vaccineName
        +long administeredOn
        +String lotNumber
        +boolean adverseEvent
        +String fhirImmunizationId
        +boolean synced
    }
    
    class UserDao {
        <<DAO Interface>>
        +insertUser(UserEntity)
        +getUserByUsername(String) UserEntity
        +authenticateUser(String, String, String) UserEntity
        +updateLastLogin(String, long)
    }
    
    class ChildDao {
        <<DAO Interface>>
        +insertChild(ChildEntity)
        +getAllChildren() List~ChildEntity~
        +getChildById(String) ChildEntity
        +getUnsyncedChildren() List~ChildEntity~
        +markChildAsSynced(String, String)
    }
    
    class AppointmentDao {
        <<DAO Interface>>
        +insertAppointment(AppointmentEntity)
        +getAllAppointments() List~AppointmentEntity~
        +getAppointmentsByChildId(String) List~AppointmentEntity~
        +getUnsyncedAppointments() List~AppointmentEntity~
    }
    
    class ReminderDao {
        <<DAO Interface>>
        +insertReminder(ReminderEntity)
        +getAllReminders() List~ReminderEntity~
        +getRemindersByChildId(String) List~ReminderEntity~
    }
    
    class ImmunizationDao {
        <<DAO Interface>>
        +insertImmunization(ImmunizationEntity)
        +getAllImmunizations() List~ImmunizationEntity~
        +getImmunizationsByChildId(String) List~ImmunizationEntity~
    }
    
    %% ============================================
    %% DATA LAYER - REPOSITORIES
    %% ============================================
    
    class UserRepository {
        <<Repository>>
        -UserDao userDao
        -ExecutorService executor
        +insertUser(UserEntity, RepositoryCallback)
        +authenticateUser(String, String, String, RepositoryCallback)
        +getUserByUsername(String, RepositoryCallback)
    }
    
    class ChildRepository {
        <<Repository>>
        -ChildDao childDao
        -FhirApiService apiService
        -ExecutorService executor
        +getAllChildren(RepositoryCallback)
        +insertChild(ChildEntity, RepositoryCallback)
        +updateChild(ChildEntity, RepositoryCallback)
        +syncUnsyncedChildren()
        -syncChildToFhir(ChildEntity, RepositoryCallback)
    }
    
    class AppointmentRepository {
        <<Repository>>
        -AppointmentDao appointmentDao
        -FhirApiService apiService
        +getAllAppointments(RepositoryCallback)
        +insertAppointment(AppointmentEntity, RepositoryCallback)
        +syncUnsyncedAppointments()
    }
    
    class ReminderRepository {
        <<Repository>>
        -ReminderDao reminderDao
        -FhirApiService apiService
        +getAllReminders(RepositoryCallback)
        +insertReminder(ReminderEntity, RepositoryCallback)
        +syncUnsyncedReminders()
    }
    
    class ImmunizationRepository {
        <<Repository>>
        -ImmunizationDao immunizationDao
        -FhirApiService apiService
        +getAllImmunizations(RepositoryCallback)
        +insertImmunization(ImmunizationEntity, RepositoryCallback)
        +syncUnsyncedImmunizations()
    }
    
    %% ============================================
    %% DATA LAYER - API (FHIR Integration)
    %% ============================================
    
    class ApiClient {
        <<Retrofit Client>>
        -static Retrofit retrofit
        -static FhirApiService apiService
        +getRetrofitInstance() Retrofit
        +getApiService() FhirApiService
    }
    
    class FhirApiService {
        <<Retrofit Interface>>
        +createPatient(FhirPatient) Call~FhirPatient~
        +getPatient(String) Call~FhirPatient~
        +createImmunization(FhirImmunization) Call~FhirImmunization~
        +createAppointment(FhirAppointment) Call~FhirAppointment~
        +createCommunication(FhirCommunication) Call~FhirCommunication~
    }
    
    class FhirPatient {
        <<FHIR Model>>
        +String resourceType
        +String id
        +List~Name~ name
        +String birthDate
        +List~Identifier~ identifier
    }
    
    class FhirImmunization {
        <<FHIR Model>>
        +String resourceType
        +String id
        +Reference patient
        +VaccineCode vaccineCode
        +String occurrenceDateTime
        +String lotNumber
    }
    
    class FhirAppointment {
        <<FHIR Model>>
        +String resourceType
        +String id
        +Reference patient
        +String start
        +String status
    }
    
    class FhirCommunication {
        <<FHIR Model>>
        +String resourceType
        +String id
        +Reference subject
        +CodeableConcept medium
        +List~Payload~ payload
    }
    
    %% ============================================
    %% UTILITY LAYER
    %% ============================================
    
    class AuthManager {
        <<Utility>>
        -SharedPreferences prefs
        -UserRepository userRepository
        -UserDao userDao
        +static String ROLE_ADMIN
        +static String ROLE_USER
        +ensureSeedUsers()
        +login(String, String, String) boolean
        +signUp(String, String, String, String) boolean
        +logout()
        +isLoggedIn() boolean
    }
    
    class ThemeManager {
        <<Utility>>
        +static int THEME_LIGHT
        +static int THEME_DARK
        +static int THEME_SYSTEM
        +applyTheme(Context)
        +setThemeMode(Context, int)
        +getThemeMode(Context) int
    }
    
    class DemoDataProvider {
        <<Utility>>
        +getPriorityChildren() List~Child~
        +getFeaturedChild() Child
        +getUpcomingAppointments() List~Appointment~
        +getReminderQueue() List~Reminder~
        +getDashboardStats() List~DashboardStat~
    }
    
    class Converters {
        <<Room TypeConverter>>
        +dateToTimestamp(Date) Long
        +timestampToDate(Long) Date
    }
    
    %% ============================================
    %% RELATIONSHIPS - UI LAYER
    %% ============================================
    MainActivity --> HomeFragment : contains
    MainActivity --> ChildDetailFragment : contains
    MainActivity --> ScheduleFragment : contains
    MainActivity --> RemindersFragment : contains
    MainActivity --> DashboardFragment : contains
    SettingsActivity --> SettingsFragment : contains
    
    LoginActivity --> AuthManager : uses
    SignUpActivity --> AuthManager : uses
    MainActivity --> AuthManager : uses
    MainActivity --> ThemeManager : uses
    LoginActivity --> ThemeManager : uses
    SettingsActivity --> ThemeManager : uses
    
    HomeFragment --> ChildRosterAdapter : uses
    ScheduleFragment --> AppointmentAdapter : uses
    RemindersFragment --> ReminderAdapter : uses
    
    ChildRosterAdapter --> Child : displays
    AppointmentAdapter --> Appointment : displays
    ReminderAdapter --> Reminder : displays
    
    HomeFragment --> DemoDataProvider : uses
    DashboardFragment --> DemoDataProvider : uses
    
    %% ============================================
    %% RELATIONSHIPS - DATA LAYER
    %% ============================================
    AppDatabase --> UserDao : provides
    AppDatabase --> ChildDao : provides
    AppDatabase --> AppointmentDao : provides
    AppDatabase --> ReminderDao : provides
    AppDatabase --> ImmunizationDao : provides
    
    AppDatabase --> UserEntity : stores
    AppDatabase --> ChildEntity : stores
    AppDatabase --> AppointmentEntity : stores
    AppDatabase --> ReminderEntity : stores
    AppDatabase --> ImmunizationEntity : stores
    
    UserDao --> UserEntity : manages
    ChildDao --> ChildEntity : manages
    AppointmentDao --> AppointmentEntity : manages
    ReminderDao --> ReminderEntity : manages
    ImmunizationDao --> ImmunizationEntity : manages
    
    AppointmentEntity --> ChildEntity : childId FK
    ReminderEntity --> ChildEntity : childId FK
    ImmunizationEntity --> ChildEntity : childId FK
    
    UserRepository --> UserDao : uses
    ChildRepository --> ChildDao : uses
    AppointmentRepository --> AppointmentDao : uses
    ReminderRepository --> ReminderDao : uses
    ImmunizationRepository --> ImmunizationDao : uses
    
    ChildRepository --> FhirApiService : uses
    AppointmentRepository --> FhirApiService : uses
    ReminderRepository --> FhirApiService : uses
    ImmunizationRepository --> FhirApiService : uses
    
    ApiClient --> FhirApiService : creates
    FhirApiService --> FhirPatient : returns
    FhirApiService --> FhirImmunization : returns
    FhirApiService --> FhirAppointment : returns
    FhirApiService --> FhirCommunication : returns
    
    ChildRepository ..> FhirPatient : converts to
    AppointmentRepository ..> FhirAppointment : converts to
    ReminderRepository ..> FhirCommunication : converts to
    ImmunizationRepository ..> FhirImmunization : converts to
    
    AuthManager --> UserRepository : uses
    AuthManager --> UserDao : uses
    AuthManager --> AppDatabase : uses
    
    AppDatabase --> Converters : uses
```

## 📖 Detailed Explanation

### 🎨 **Presentation Layer (UI Components)**

#### **Activities**
- **LoginActivity**: Entry point of the app. Handles user authentication with role selection (Admin/User).
- **SignUpActivity**: Allows new users to create accounts with role assignment.
- **MainActivity**: Main container that hosts all fragments and manages bottom navigation.
- **SettingsActivity**: Manages app settings including theme preferences.

#### **Fragments**
- **HomeFragment**: Displays priority children list with vaccine due dates and status badges.
- **ChildDetailFragment**: Shows detailed child profile with immunization timeline.
- **ScheduleFragment**: Lists upcoming appointments (facility/outreach sessions).
- **RemindersFragment**: Displays reminder queue with multi-channel support.
- **DashboardFragment**: Shows aggregated statistics and coverage metrics.
- **SettingsFragment**: Preference fragment for app settings.

#### **Adapters**
- **ChildRosterAdapter**: RecyclerView adapter for displaying child cards.
- **AppointmentAdapter**: RecyclerView adapter for appointment list.
- **ReminderAdapter**: RecyclerView adapter for reminder list.

### 📦 **Domain Layer (Business Models)**

These are simple data classes used by the UI layer:
- **Child**: Represents a child with immunization status and details.
- **Appointment**: Represents a scheduled visit or session.
- **Reminder**: Represents a notification/reminder message.
- **DashboardStat**: Represents a statistic card on the dashboard.

### 💾 **Data Layer - Database (Room)**

#### **AppDatabase**
- Singleton Room database instance.
- Provides access to all DAOs.
- Manages database versioning and migrations.

#### **Entities (Database Tables)**
- **UserEntity**: Stores user accounts (username, password, role).
- **ChildEntity**: Stores child/patient information with FHIR sync status.
- **AppointmentEntity**: Stores appointment records linked to children.
- **ReminderEntity**: Stores reminder records linked to children.
- **ImmunizationEntity**: Stores vaccine administration records.

#### **DAOs (Data Access Objects)**
- **UserDao**: Database operations for users (CRUD).
- **ChildDao**: Database operations for children with sync tracking.
- **AppointmentDao**: Database operations for appointments.
- **ReminderDao**: Database operations for reminders.
- **ImmunizationDao**: Database operations for immunizations.

### 🔄 **Data Layer - Repositories**

Repositories abstract data sources and handle synchronization:
- **UserRepository**: Manages user data operations.
- **ChildRepository**: Manages child data with FHIR synchronization.
- **AppointmentRepository**: Manages appointments with FHIR sync.
- **ReminderRepository**: Manages reminders with FHIR sync.
- **ImmunizationRepository**: Manages immunization records with FHIR sync.

**Key Features:**
- Offline-first: Data stored locally in Room database.
- Background sync: Unsynced entities synced to FHIR server when online.
- Callback pattern: Async operations with success/error callbacks.

### 🌐 **Data Layer - API (FHIR Integration)**

#### **ApiClient**
- Retrofit client singleton.
- Configures HTTP client with logging and headers.
- Provides FHIR API service instance.

#### **FhirApiService**
- Retrofit interface defining FHIR REST endpoints.
- Methods for Patient, Immunization, Appointment, Communication resources.

#### **FHIR Models**
- **FhirPatient**: FHIR Patient resource model.
- **FhirImmunization**: FHIR Immunization resource model.
- **FhirAppointment**: FHIR Appointment resource model.
- **FhirCommunication**: FHIR Communication resource model.

### 🛠 **Utility Layer**

#### **AuthManager**
- Manages user authentication and session.
- Uses Room database for user storage.
- Uses SharedPreferences for active session.
- Seeds default demo users.

#### **ThemeManager**
- Manages app theme (Light/Dark/System).
- Persists theme preference.
- Applies theme on app startup.

#### **DemoDataProvider**
- Provides sample data for UI testing.
- Returns mock children, appointments, reminders, and stats.

#### **Converters**
- Room type converters for Date ↔ Long conversion.

## 🔗 **Key Relationships Explained**

### **UI to Data Flow**
1. **Fragments** request data from **Repositories**.
2. **Repositories** query **DAOs** for local data.
3. **DAOs** access **AppDatabase** which stores **Entities**.
4. **Repositories** sync unsynced entities to **FHIR API** via **FhirApiService**.

### **Entity Relationships**
- **AppointmentEntity**, **ReminderEntity**, and **ImmunizationEntity** all reference **ChildEntity** via `childId` (foreign key).
- This creates a one-to-many relationship: one child can have many appointments, reminders, and immunizations.

### **Synchronization Flow**
1. User creates/updates data → Saved to local database (Entity with `synced = false`).
2. Repository detects unsynced entities.
3. Repository converts Entity to FHIR model.
4. Repository calls FhirApiService to sync.
5. On success, Entity is marked as `synced = true` with FHIR resource ID.

## 🏗 **Architecture Patterns**

### **Repository Pattern**
- Abstracts data sources (local DB + remote API).
- Provides unified interface for data operations.
- Handles synchronization logic.

### **DAO Pattern**
- Type-safe database queries.
- Room generates implementations automatically.
- Separation of database operations from business logic.

### **MVVM (Partial)**
- **View**: Activities and Fragments.
- **ViewModel**: Repositories (data management).
- **Model**: Entities and UI models.

### **Offline-First**
- Local database as primary data source.
- Background synchronization when online.
- Conflict resolution strategy.

## 📊 **Data Flow Summary**

```
User Action
    ↓
Activity/Fragment
    ↓
Repository (getAllChildren)
    ↓
DAO (getAllChildren)
    ↓
AppDatabase → ChildEntity
    ↓
Repository returns to Fragment
    ↓
Adapter displays in RecyclerView
```

**Sync Flow:**
```
Repository (insertChild)
    ↓
DAO (insertChild) → ChildEntity (synced=false)
    ↓
Repository (syncChildToFhir)
    ↓
Convert ChildEntity → FhirPatient
    ↓
FhirApiService (createPatient)
    ↓
On Success: DAO (markChildAsSynced) → synced=true
```

## 🎯 **Key Design Decisions**

1. **Offline-First**: All data stored locally, syncs when online.
2. **Repository Pattern**: Clean separation between UI and data sources.
3. **Room Database**: Type-safe, compile-time checked database operations.
4. **Retrofit**: Type-safe HTTP client for FHIR API integration.
5. **View Binding**: Type-safe view references, no findViewById.
6. **Material Design 3**: Modern UI with dark mode support.

---

This class diagram provides a complete overview of the application structure, making it easy to understand how all components work together to deliver the Immunization Planner & Tracker functionality.



