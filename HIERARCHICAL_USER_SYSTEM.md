# Hierarchical User System Implementation

## Overview

The VaxiTrack application now implements a hierarchical user management system with the following business logic:

1. **Super Admin** creates **CHW** (Community Health Workers)
2. **CHW** creates **Parent** (Guardian) and **Child** (Patient)
3. When a **Child** is created, it **must** be assigned to their **Parent** (Guardian)

## User Roles

### Super Admin
- Can create CHW users
- Has full system access
- Not created by anyone (root user)

### CHW (Community Health Worker)
- Created by Super Admin
- Can create Parent (Guardian) users
- Can create Child (Patient) records
- Can record immunizations
- Tracks all patients they create via `created_by` field

### Parent (Guardian)
- Created by CHW
- Linked to a User account with PARENT role
- Has a Guardian record with contact information
- Receives notifications for their children's vaccinations
- Can view their children's immunization records

## Database Schema

### User Table
- `user_id` (Primary Key)
- `username` (Unique)
- `password` (should be hashed in production)
- `first_name`, `last_name`
- `email`, `phone_number`
- `role` (SUPER_ADMIN, CHW, PARENT)
- `created_by` (Foreign Key to User - tracks who created this user)
- `created_at`
- `is_active`

### Guardian Table
- `guardian_id` (Primary Key)
- `user_id` (Foreign Key to User - links to User with PARENT role)
- `first_name`, `last_name`
- `phone_number`, `email`, `address`
- `relationship` (e.g., "Mother", "Father", "Grandmother")
- `created_by` (Foreign Key to User - CHW who created this guardian)
- `created_at`

### Patient Table (Enhanced)
- `patient_id` (Primary Key)
- `first_name`, `last_name`
- `date_of_birth`
- `guardian_id` (Foreign Key to Guardian - **required**)
- `created_by` (Foreign Key to User - CHW who created this patient)
- `created_at`

## Business Logic Flow

### 1. Super Admin Creates CHW

```java
VaxiTrackManager manager = VaxiTrackManager.getInstance(context);
User chw = manager.createCHW(
    superAdminUserId,
    "chw_username",
    "password",
    "John",
    "Doe",
    "john@example.com",
    "+1234567890"
);
```

**Validation:**
- Only Super Admin can create CHW
- Username must be unique

### 2. CHW Creates Parent (Guardian)

```java
Guardian guardian = manager.createParent(
    chwUserId,
    "parent_username",
    "password",
    "Jane",
    "Smith",
    "jane@example.com",
    "+1234567891",
    "123 Main St",
    "Mother"
);
```

**Validation:**
- Only CHW can create Parent
- Creates both User (with PARENT role) and Guardian records
- Username must be unique

### 3. CHW Creates Child and Assigns to Guardian

```java
Date birthDate = new Date(2023, 0, 15); // January 15, 2023
CarePlan carePlan = manager.registerPatient(
    chwUserId,
    "Alice",
    "Smith",
    birthDate,
    guardian.getGuardianId() // Must provide guardian ID
);
```

**Validation:**
- Only CHW can register patients
- Guardian must exist before creating child
- Child is automatically assigned to the guardian
- Care plan is automatically generated with scheduled doses
- Notifications are scheduled for the guardian

### 4. CHW Records Immunization

```java
Immunization immunization = manager.recordImmunization(
    chwUserId,
    patientId,
    scheduledDoseId,
    "110", // CVX code for Penta
    "LOT123456",
    chwUserId // administered_by tracks CHW
);
```

**Validation:**
- Only CHW can record immunizations
- Updates scheduled dose status to COMPLETED

## Key Features

### Guardian Assignment
- **Mandatory**: Every child must have a guardian assigned at creation
- **Automatic**: Guardian assignment happens during patient registration
- **Tracking**: All notifications are sent to the guardian, not the patient

### Notification System
- Notifications are sent to **Guardians**, not patients
- Multiple channels: SMS, PUSH, EMAIL, WHATSAPP, IN_APP
- Overdue escalation: 1, 3, 7, 14 days after due date

### Audit Trail
- `created_by` field tracks who created each record:
  - User → created_by (Super Admin or CHW)
  - Guardian → created_by (CHW)
  - Patient → created_by (CHW)
  - Immunization → administered_by (CHW)

### Data Relationships

```
Super Admin (1) → CHW (many)
CHW (1) → Parent/Guardian (many)
CHW (1) → Patient/Child (many)
Guardian (1) → Patient/Child (many)
Patient (1) → CarePlan (1)
CarePlan (1) → ScheduledDose (many)
ScheduledDose (1) → Immunization (0..1)
ScheduledDose (1) → Notification (many)
```

## API Methods

### UserService
- `createCHW()` - Super Admin creates CHW
- `createParent()` - CHW creates Parent/Guardian
- `authenticate()` - User authentication
- `getUser()`, `getUserByUsername()`
- `getAllCHWs()` - List all CHWs
- `getParentsByCHW()` - List parents created by a CHW

### VaxiTrackManager
- `registerPatient()` - CHW registers child and assigns to guardian
- `recordImmunization()` - CHW records vaccination
- `getPatientsByCHW()` - Get all patients created by a CHW
- `getPatientsByGuardian()` - Get all patients for a guardian

## Implementation Notes

1. **Password Security**: In production, passwords should be hashed using bcrypt or similar
2. **FHIR Integration**: All data can be synced to FHIR server
3. **Validation**: Business logic enforces hierarchical creation rules
4. **Notifications**: All notifications go to guardians, not patients
5. **Care Plans**: Automatically generated when patient is registered

## Migration Notes

- Existing code may need to be updated to use the new hierarchical system
- Old `Child` model can be replaced with `Patient` model
- Old `Reminder` model can be replaced with `Notification` model
- Authentication should use `UserService.authenticate()` instead of old `AuthManager`

