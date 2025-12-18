# Use Case Diagram Summary - Immunization Planner & Tracker

## Actors

1. **System Admin** - Has full access to all system functionalities
2. **Community Health Worker (CHW)** - Primary user for field operations
3. **Parent/Guardian** - Limited access to view child information
4. **Health Officer** - Access to reports and analytics

## Use Case Packages

### 1. Authentication & User Management
- Login
- Sign Up
- Forgot Password
- Change Language (English/Kinyarwanda/French)
- Change Theme (Light/Dark)
- Logout

### 2. Child Management
- Register Child
- Create Guardian Account
- View Child Roster
- View Child Details
- Update Child Info

### 3. Immunization Management
- Record Immunization
- View Immunization History
- Create Care Plan
- View Care Plan
- Update Care Plan

### 4. Scheduling & Appointments
- Manage Appointments
- View Schedule
- Generate Schedule
- Sync Schedule with FHIR
- Create Appointment

### 5. Communication
- Send Communication
- Send Reminder
- Receive Reminder
- View Reminders
- View Communication History

### 6. Reporting & Analytics
- View Coverage Reports
- View Dashboard
- Generate Analytics
- Export Reports
- Filter by Status
- View Statistics

### 7. System Administration
- Manage Users
- System Configuration
- View All Data
- Data Synchronization

## Key Relationships

### Include Relationships
- Register Child **includes** Create Guardian Account
- Register Child **includes** Generate Schedule
- Record Immunization **includes** Sync Schedule
- Record Immunization **includes** Update Care Plan
- Generate Schedule **includes** Sync Schedule
- View Reports **includes** Generate Analytics
- View Dashboard **includes** View Statistics
- View Reports **includes** Filter by Status

### Extend Relationships
- Send Reminder **extends** Send Communication

## Actor-Use Case Mappings

### System Admin
Has access to ALL use cases in the system (40+ use cases)

### CHW (Community Health Worker)
- Authentication & User Management (Login, Logout, Change Language, Change Theme)
- Child Management (All)
- Immunization Management (All)
- Scheduling & Appointments (All)
- Communication (Send Communication, Send Reminder, View Reminders, View Communication History)
- Reporting (View Dashboard, View Statistics)

### Parent/Guardian
- Authentication & User Management (Login, Sign Up, Forgot Password, Logout, Change Language, Change Theme)
- Child Management (View Child Details only)
- Immunization Management (View Immunization History, View Care Plan)
- Scheduling (View Schedule)
- Communication (Receive Reminder, View Reminders)

### Health Officer
- Authentication & User Management (Login, Logout, Change Language, Change Theme)
- Child Management (View Roster, View Child Details)
- Immunization Management (View History, View Care Plan)
- Reporting & Analytics (All)
- Communication (View Reminders)

## Notes

1. **Register Child**: CHW registers a child with all information and creates guardian account with username and password
2. **Record Immunization**: Records vaccine details, lot number, date, location, and adverse events. Updates CarePlan automatically.
3. **Sync Schedule**: Synchronizes with FHIR server to update CarePlan, Appointment, and Communication resources. Works offline-first.



