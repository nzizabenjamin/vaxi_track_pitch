# Class Diagram - Immunization Planner & Tracker

## Comprehensive System Architecture

This class diagram represents the complete structure of the Immunization Planner & Tracker Android application, including UI components, data layer, API integration, and database entities.

```mermaid
classDiagram
    %% ============================================
    %% UI LAYER - Activities
    %% ============================================
    class LoginActivity {
        -ActivityLoginBinding binding
        -AuthManager authManager
        +onCreate(Bundle)
        -attemptLogin()
        -navigateToDashboard()
        -getSelectedRole() String
        -clearErrors()
    }

    class SignUpActivity {
        -ActivitySignUpBinding binding
        -AuthManager authManager
        +onCreate(Bundle)
        -attemptSignUp()
        -getSelectedRole() String
        -clearErrors()
    }

    class MainActivity {
        -ActivityMainBinding binding
        -AuthManager authManager
        +onCreate(Bundle)
        +onCreateOptionsMenu(Menu) boolean
        +onOptionsItemSelected(MenuItem) boolean
        +navigateToTab(int)
        -openFragment(Fragment, String)
        -navigateToLogin()
    }

    class SettingsActivity {
        -ActivitySettingsBinding binding
        +onCreate(Bundle)
        +onOptionsItemSelected(MenuItem) boolean
    }

    class SettingsFragment {
        +onCreatePreferences(Bundle, String)
    }

    %% ============================================
    %% UI LAYER - Fragments
    %% ============================================
    class HomeFragment {
        -FragmentHomeBinding binding
        -ChildRosterAdapter rosterAdapter
        +onCreateView() View
        +onViewCreated()
        -setupRecyclerView()
        -populateHeroCard()
        -setupListeners()
    }

    class ChildDetailFragment {
        -FragmentChildDetailBinding binding
        +onCreateView() View
        +onViewCreated()
        -populateTimeline()
        -populateCarePlan()
    }

    class ScheduleFragment {
        -FragmentScheduleBinding binding
        -AppointmentAdapter adapter
        +onCreateView() View
        -setupRecyclerView()
    }

    class RemindersFragment {
        -FragmentRemindersBinding binding
        -ReminderAdapter adapter
        +onCreateView() View
        -setupRecyclerView()
    }

    class DashboardFragment {
        -FragmentDashboardBinding binding
        +onCreateView() View
        -populateStats()
        -setupListeners()
    }

    %% ============================================
    %% UI LAYER - Adapters
    %% ============================================
    class ChildRosterAdapter {
        -List~Child~ items
        +submitList(List~Child~)
        +onCreateViewHolder() ChildViewHolder
        +onBindViewHolder(ChildViewHolder, int)
        +getItemCount() int
    }

    class ChildViewHolder {
        -ItemChildCardBinding binding
        +bind(Child)
    }

    class AppointmentAdapter {
        -List~Appointment~ items
        +submitList(List~Appointment~)
        +onCreateViewHolder() AppointmentViewHolder
        +onBindViewHolder(AppointmentViewHolder, int)
    }

    class ReminderAdapter {
        -List~Reminder~ items
        +submitList(List~Reminder~)
        +onCreateViewHolder() ReminderViewHolder
        +onBindViewHolder(ReminderViewHolder, int)
    }

    %% ============================================
    %% DATA LAYER - Models (UI)
    %% ============================================
    class Child {
        -String id
        -String name
        -String caregiver
        -String village
        -String dueVaccine
        -String dueDate
        -String status
        -int months
        -int statusColorRes
        +getId() String
        +getName() String
        +getCaregiver() String
        +getVillage() String
        +getDueVaccine() String
        +getStatus() String
    }

    class Appointment {
        -String title
        -String location
        -String date
        -String time
        -String mode
        -int modeColorRes
        +getTitle() String
        +getLocation() String
        +getDate() String
        +getTime() String
        +getMode() String
    }

    class Reminder {
        -String channel
        -String recipient
        -String message
        -String status
        -int channelColorRes
        +getChannel() String
        +getRecipient() String
        +getMessage() String
        +getStatus() String
    }

    class DashboardStat {
        -String label
        -String value
        -String subtitle
        -int accentColorRes
        +getLabel() String
        +getValue() String
        +getSubtitle() String
    }

    %% ============================================
    %% DATA LAYER - Database Entities
    %% ============================================
    class UserEntity {
        +String username
        +String name
        +String password
        +String role
        +long createdAt
        +long lastLoginAt
    }

    class ChildEntity {
        +String id
        +String name
        +String caregiver
        +String village
        +String dueVaccine
        +String dueDate
        +String status
        +int months
        +String birthDate
        +String locationCode
        +String fhirPatientId
        +long createdAt
        +long updatedAt
        +boolean synced
    }

    class AppointmentEntity {
        +String id
        +String childId
        +String title
        +String location
        +long dateTime
        +String mode
        +int modeColorRes
        +String fhirAppointmentId
        +String status
        +long createdAt
        +long updatedAt
        +boolean synced
    }

    class ReminderEntity {
        +String id
        +String childId
        +String channel
        +String recipient
        +String message
        +String status
        +int channelColorRes
        +long scheduledAt
        +long sentAt
        +String fhirCommunicationId
        +long createdAt
        +long updatedAt
        +boolean synced
    }

    class ImmunizationEntity {
        +String id
        +String childId
        +String vaccineCode
        +String vaccineName
        +long administeredOn
        +String lotNumber
        +boolean adverseEvent
        +String adverseEventDescription
        +String fhirImmunizationId
        +long createdAt
        +long updatedAt
        +boolean synced
    }

    %% ============================================
    %% DATA LAYER - DAOs (Data Access Objects)
    %% ============================================
    class UserDao {
        <<interface>>
        +insertUser(UserEntity)
        +updateUser(UserEntity)
        +getUserByUsername(String) UserEntity
        +authenticateUser(String, String) UserEntity
        +getUserByUsernameAndRole(String, String) UserEntity
        +updateLastLogin(String, long)
        +deleteUser(String)
    }

    class ChildDao {
        <<interface>>
        +insertChild(ChildEntity)
        +insertChildren(List~ChildEntity~)
        +updateChild(ChildEntity)
        +deleteChild(ChildEntity)
        +getAllChildren() List~ChildEntity~
        +getChildById(String) ChildEntity
        +getChildrenByStatus(String) List~ChildEntity~
        +getChildrenByVillage(String) List~ChildEntity~
        +getUnsyncedChildren() List~ChildEntity~
        +markChildAsSynced(String, String)
    }

    class AppointmentDao {
        <<interface>>
        +insertAppointment(AppointmentEntity)
        +insertAppointments(List~AppointmentEntity~)
        +updateAppointment(AppointmentEntity)
        +deleteAppointment(AppointmentEntity)
        +getAllAppointments() List~AppointmentEntity~
        +getAppointmentById(String) AppointmentEntity
        +getAppointmentsByChildId(String) List~AppointmentEntity~
        +getAppointmentsByDateRange(long, long) List~AppointmentEntity~
        +getUnsyncedAppointments() List~AppointmentEntity~
        +markAppointmentAsSynced(String, String)
    }

    class ReminderDao {
        <<interface>>
        +insertReminder(ReminderEntity)
        +insertReminders(List~ReminderEntity~)
        +updateReminder(ReminderEntity)
        +deleteReminder(ReminderEntity)
        +getAllReminders() List~ReminderEntity~
        +getReminderById(String) ReminderEntity
        +getRemindersByChildId(String) List~ReminderEntity~
        +getRemindersByStatus(String) List~ReminderEntity~
        +getUnsyncedReminders() List~ReminderEntity~
        +markReminderAsSynced(String, String, String)
    }

    class ImmunizationDao {
        <<interface>>
        +insertImmunization(ImmunizationEntity)
        +insertImmunizations(List~ImmunizationEntity~)
        +updateImmunization(ImmunizationEntity)
        +deleteImmunization(ImmunizationEntity)
        +getAllImmunizations() List~ImmunizationEntity~
        +getImmunizationById(String) ImmunizationEntity
        +getImmunizationsByChildId(String) List~ImmunizationEntity~
        +getUnsyncedImmunizations() List~ImmunizationEntity~
        +markImmunizationAsSynced(String, String)
    }

    %% ============================================
    %% DATA LAYER - Database
    %% ============================================
    class AppDatabase {
        <<abstract>>
        -static AppDatabase INSTANCE
        -static String DATABASE_NAME
        +userDao() UserDao
        +childDao() ChildDao
        +appointmentDao() AppointmentDao
        +reminderDao() ReminderDao
        +immunizationDao() ImmunizationDao
        +getInstance(Context) AppDatabase
    }

    class Converters {
        <<utility>>
        +fromTimestamp(Long) Long
        +toTimestamp(Long) Long
    }

    %% ============================================
    %% DATA LAYER - Repositories
    %% ============================================
    class UserRepository {
        -UserDao userDao
        -ExecutorService executor
        +UserRepository(Context)
        +insertUser(UserEntity, RepositoryCallback)
        +authenticateUser(String, String, String, RepositoryCallback)
        +getUserByUsername(String, RepositoryCallback)
    }

    class ChildRepository {
        -ChildDao childDao
        -FhirApiService apiService
        -ExecutorService executor
        +ChildRepository(Context)
        +getAllChildren(RepositoryCallback)
        +getChildById(String, RepositoryCallback)
        +insertChild(ChildEntity, RepositoryCallback)
        +updateChild(ChildEntity, RepositoryCallback)
        +syncUnsyncedChildren()
        -syncChildToFhir(ChildEntity, RepositoryCallback)
        -convertToFhirPatient(ChildEntity) FhirPatient
    }

    class AppointmentRepository {
        -AppointmentDao appointmentDao
        -FhirApiService apiService
        -ExecutorService executor
        +AppointmentRepository(Context)
        +getAllAppointments(RepositoryCallback)
        +getAppointmentsByChildId(String, RepositoryCallback)
        +insertAppointment(AppointmentEntity, RepositoryCallback)
        +syncUnsyncedAppointments()
        -syncAppointmentToFhir(AppointmentEntity, RepositoryCallback)
        -convertToFhirAppointment(AppointmentEntity) FhirAppointment
    }

    class ReminderRepository {
        -ReminderDao reminderDao
        -FhirApiService apiService
        -ExecutorService executor
        +ReminderRepository(Context)
        +getAllReminders(RepositoryCallback)
        +getRemindersByChildId(String, RepositoryCallback)
        +insertReminder(ReminderEntity, RepositoryCallback)
        +syncUnsyncedReminders()
        -syncReminderToFhir(ReminderEntity, RepositoryCallback)
        -convertToFhirCommunication(ReminderEntity) FhirCommunication
    }

    class ImmunizationRepository {
        -ImmunizationDao immunizationDao
        -FhirApiService apiService
        -ExecutorService executor
        +ImmunizationRepository(Context)
        +getAllImmunizations(RepositoryCallback)
        +getImmunizationsByChildId(String, RepositoryCallback)
        +insertImmunization(ImmunizationEntity, RepositoryCallback)
        +syncUnsyncedImmunizations()
        -syncImmunizationToFhir(ImmunizationEntity, RepositoryCallback)
        -convertToFhirImmunization(ImmunizationEntity) FhirImmunization
    }

    %% ============================================
    %% API LAYER - FHIR Integration
    %% ============================================
    class FhirApiService {
        <<interface>>
        +createPatient(FhirPatient) Call~FhirPatient~
        +getPatient(String) Call~FhirPatient~
        +updatePatient(String, FhirPatient) Call~FhirPatient~
        +searchPatients(String, String) Call~FhirBundle~
        +createImmunization(FhirImmunization) Call~FhirImmunization~
        +getImmunization(String) Call~FhirImmunization~
        +searchImmunizations(String) Call~FhirBundle~
        +createAppointment(FhirAppointment) Call~FhirAppointment~
        +getAppointment(String) Call~FhirAppointment~
        +updateAppointment(String, FhirAppointment) Call~FhirAppointment~
        +searchAppointments(String, String) Call~FhirBundle~
        +createCommunication(FhirCommunication) Call~FhirCommunication~
        +getCommunication(String) Call~FhirCommunication~
        +searchCommunications(String, String) Call~FhirBundle~
        +createBundle(FhirBundle) Call~FhirBundle~
    }

    class ApiClient {
        -static Retrofit retrofit
        -static FhirApiService apiService
        -static String BASE_URL
        +getRetrofitInstance() Retrofit
        +getApiService() FhirApiService
        +setBaseUrl(String)
    }

    class FhirPatient {
        +String resourceType
        +String id
        +List~Identifier~ identifier
        +List~Name~ name
        +String birthDate
        +String gender
        +List~Address~ address
        +List~Contact~ contact
    }

    class FhirImmunization {
        +String resourceType
        +String id
        +Reference patient
        +VaccineCode vaccineCode
        +String occurrenceDateTime
        +String lotNumber
        +String status
        +boolean primarySource
        +List~Reaction~ reaction
    }

    class FhirAppointment {
        +String resourceType
        +String id
        +List~Identifier~ identifier
        +String status
        +CodeableConcept serviceType
        +Reference patient
        +String start
        +String end
        +List~Participant~ participant
        +String description
    }

    class FhirCommunication {
        +String resourceType
        +String id
        +String status
        +List~Category~ category
        +CodeableConcept medium
        +Reference subject
        +List~Reference~ recipient
        +List~Payload~ payload
        +String sent
    }

    class FhirBundle {
        +String resourceType
        +String type
        +List~Entry~ entry
    }

    %% ============================================
    %% UTILITY LAYER
    %% ============================================
    class AuthManager {
        +static String ROLE_ADMIN
        +static String ROLE_USER
        -SharedPreferences prefs
        -UserRepository userRepository
        -UserDao userDao
        +AuthManager(Context)
        +ensureSeedUsers()
        +signUp(String, String, String, String) boolean
        +login(String, String, String) boolean
        +logout()
        +isLoggedIn() boolean
        +getActiveRole() String
        -normalizeIdentifier(String) String
        -normalizeRole(String) String
    }

    class ThemeManager {
        <<utility>>
        +static int THEME_LIGHT
        +static int THEME_DARK
        +static int THEME_SYSTEM
        +applyTheme(Context)
        +setThemeMode(Context, int)
        +getThemeMode(Context) int
    }

    class DemoDataProvider {
        <<utility>>
        +getPriorityChildren() List~Child~
        +getFeaturedChild() Child
        +getUpcomingAppointments() List~Appointment~
        +getReminderQueue() List~Reminder~
        +getDashboardStats() List~DashboardStat~
        +getChildTimeline() List~String~
        +getCarePlanNotes() List~String~
    }

    %% ============================================
    %% RELATIONSHIPS
    %% ============================================
    
    %% Activity to Fragment relationships
    MainActivity --> HomeFragment : contains
    MainActivity --> ChildDetailFragment : contains
    MainActivity --> ScheduleFragment : contains
    MainActivity --> RemindersFragment : contains
    MainActivity --> DashboardFragment : contains
    SettingsActivity --> SettingsFragment : contains

    %% Activity to Manager relationships
    LoginActivity --> AuthManager : uses
    SignUpActivity --> AuthManager : uses
    MainActivity --> AuthManager : uses
    MainActivity --> ThemeManager : uses
    LoginActivity --> ThemeManager : uses
    SignUpActivity --> ThemeManager : uses
    SettingsActivity --> ThemeManager : uses

    %% Fragment to Adapter relationships
    HomeFragment --> ChildRosterAdapter : uses
    ScheduleFragment --> AppointmentAdapter : uses
    RemindersFragment --> ReminderAdapter : uses

    %% Adapter to Model relationships
    ChildRosterAdapter --> Child : displays
    AppointmentAdapter --> Appointment : displays
    ReminderAdapter --> Reminder : displays

    %% Fragment to Data Provider relationships
    HomeFragment --> DemoDataProvider : uses
    DashboardFragment --> DemoDataProvider : uses
    ScheduleFragment --> DemoDataProvider : uses
    RemindersFragment --> DemoDataProvider : uses

    %% Repository to DAO relationships
    UserRepository --> UserDao : uses
    ChildRepository --> ChildDao : uses
    AppointmentRepository --> AppointmentDao : uses
    ReminderRepository --> ReminderDao : uses
    ImmunizationRepository --> ImmunizationDao : uses

    %% Repository to API relationships
    ChildRepository --> FhirApiService : uses
    AppointmentRepository --> FhirApiService : uses
    ReminderRepository --> FhirApiService : uses
    ImmunizationRepository --> FhirApiService : uses

    %% Repository to Entity relationships
    UserRepository --> UserEntity : manages
    ChildRepository --> ChildEntity : manages
    AppointmentRepository --> AppointmentEntity : manages
    ReminderRepository --> ReminderEntity : manages
    ImmunizationRepository --> ImmunizationEntity : manages

    %% DAO to Database relationships
    UserDao <|.. AppDatabase : implemented by
    ChildDao <|.. AppDatabase : implemented by
    AppointmentDao <|.. AppDatabase : implemented by
    ReminderDao <|.. AppDatabase : implemented by
    ImmunizationDao <|.. AppDatabase : implemented by

    %% Database to Entity relationships
    AppDatabase --> UserEntity : stores
    AppDatabase --> ChildEntity : stores
    AppDatabase --> AppointmentEntity : stores
    AppDatabase --> ReminderEntity : stores
    AppDatabase --> ImmunizationEntity : stores

    %% Entity relationships (Foreign Keys)
    AppointmentEntity --> ChildEntity : childId
    ReminderEntity --> ChildEntity : childId
    ImmunizationEntity --> ChildEntity : childId

    %% AuthManager to Repository relationships
    AuthManager --> UserRepository : uses
    AuthManager --> UserDao : uses
    AuthManager --> AppDatabase : uses

    %% API Client relationships
    ApiClient --> FhirApiService : creates
    FhirApiService --> FhirPatient : returns
    FhirApiService --> FhirImmunization : returns
    FhirApiService --> FhirAppointment : returns
    FhirApiService --> FhirCommunication : returns
    FhirApiService --> FhirBundle : returns

    %% Repository to FHIR Model conversion
    ChildRepository ..> FhirPatient : converts to
    AppointmentRepository ..> FhirAppointment : converts to
    ReminderRepository ..> FhirCommunication : converts to
    ImmunizationRepository ..> FhirImmunization : converts to
```

## Key Design Patterns

### 1. **Repository Pattern**
- Repositories abstract data sources (local database + remote API)
- Provides unified interface for data operations
- Handles synchronization between local and remote data

### 2. **DAO Pattern**
- Data Access Objects provide type-safe database queries
- Room generates implementations automatically
- Separation of database operations from business logic

### 3. **MVVM Architecture (Partial)**
- Activities/Fragments represent View layer
- Repositories handle data operations
- Models represent data structures

### 4. **Offline-First Design**
- Local database (Room) as primary data source
- Background synchronization with FHIR server
- `synced` flag tracks synchronization status

### 5. **Adapter Pattern**
- RecyclerView adapters for list display
- ViewHolders for efficient view recycling
- Separation of data binding from UI logic

## Data Flow

1. **UI Layer** → Fragments request data from Repositories
2. **Repository Layer** → Queries local database via DAOs
3. **Database Layer** → Room database stores entities
4. **Sync Process** → Repositories sync unsynced entities to FHIR API
5. **API Layer** → Retrofit handles HTTP requests to FHIR server
6. **Response Handling** → Callbacks update UI asynchronously

## FHIR Integration Points

- **Patient**: ChildEntity ↔ FhirPatient
- **Immunization**: ImmunizationEntity ↔ FhirImmunization
- **Appointment**: AppointmentEntity ↔ FhirAppointment
- **Communication**: ReminderEntity ↔ FhirCommunication

## Notes

- All database operations run on background threads (ExecutorService)
- Repository callbacks handle async results
- Theme management is centralized via ThemeManager
- Authentication uses both Room database and SharedPreferences
- Demo data provider supplies sample data for UI testing



