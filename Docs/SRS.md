## Software Requirements Specification

### 1. Introduction
- **Purpose:** Document functional/non-functional requirements for the `final-project-group-ae` Immunization Planner & Tracker, enabling synchronized vaccine schedules for children under five.  
- **Scope:** Mobile + backend services that interact with national registries through HL7® FHIR® APIs (Patient, RelatedPerson, Immunization, CarePlan, Appointment, Communication).  
- **Stakeholders:** Community Health Workers (CHWs), Caregivers/Parents, Facility Nurses, District EPI Supervisors, National eHealth Integration team.  
- **References:** WHO EPI guidelines, Rwanda HMIS interoperability blueprint, FHIR R4 specification.

### 2. Overall Description
- **Product functions:** roster management, schedule generation, visit routing, reminder dispatch, incident logging, analytics.  
- **User characteristics:** Varying digital literacy; offline capability needed for CHWs; supervisors require dashboards.  
- **Assumptions/Dependencies:** Availability of a FHIR server (sandbox or national), device security controls, SMS/USSD gateway, power/charging solutions.

### 3. Use Case Diagram

```mermaid
%% Basic use case map
usecaseDiagram
actor Parent as Parent
actor CHW as "Community Health Worker"
actor Supervisor as "District Supervisor"
Parent --> (Confirm Appointment)
Parent --> (Receive Reminder)
CHW --> (Register Child)
CHW --> (Record Immunization)
CHW --> (Sync Schedule)
Supervisor --> (Monitor Coverage)
(Register Child) .> (Sync Schedule) : includes
(Record Immunization) .> (Sync Schedule) : updates
(Monitor Coverage) .> (Generate Reports)
```

**Narrative summary**
1. **Register Child:** CHW creates/updates FHIR `Patient`, links caregivers (`RelatedPerson`), and requests catch-up plan from CDS hooks.  
2. **Record Immunization:** CHW selects session, records vaccine details into FHIR `Immunization`, optionally logs adverse reaction.  
3. **Sync Schedule:** System generates/updates `CarePlan` + `Appointment` entries and queues `Communication` reminders.  
4. **Monitor Coverage:** Supervisor reviews aggregated indicators, filters by status (due/overdue/defaulter), and exports reports.

### 4. Class Diagram (Logical Data Model)

```mermaid
classDiagram
class PatientProfile {
  +uuid id
  +string name
  +date birthDate
  +string locationCode
  +Status immunizationStatus
}
class Caregiver {
  +uuid id
  +string name
  +string contact
  +string preferredChannel
}
class ImmunizationEvent {
  +uuid id
  +string vaccineCode
  +date administeredOn
  +string lotNumber
  +boolean adverseEvent
}
class SchedulePlan {
  +uuid id
  +string planDefinitionId
  +date nextDue
  +string status
}
class Appointment {
  +uuid id
  +datetime start
  +string location
  +string mode
}
class Reminder {
  +uuid id
  +string channel
  +datetime sentAt
  +string status
}
PatientProfile --> Caregiver : primaryContact
PatientProfile --> ImmunizationEvent : has
PatientProfile --> SchedulePlan : guidedBy
SchedulePlan --> Appointment : schedules >
Appointment --> Reminder : triggers >
```

### 5. Data Flow Diagram (Level 1)

```mermaid
flowchart LR
    subgraph FieldApp["CHW Mobile App"]
        UIForm["Roster & Forms"]
        Cache["Offline Bundle Cache"]
    end
    NationalFHIR["National FHIR Server"]
    Messaging["SMS/USSD Gateway"]
    Analytics["Coverage Dashboard"]

    UIForm -->|Create/Update| Cache
    Cache -->|Sync Bundles| NationalFHIR
    NationalFHIR -->|Push CarePlan & Appointment Bundles| Cache
    Cache -->|Reminder Jobs| Messaging
    NationalFHIR -->|Aggregated Events| Analytics
    Analytics -->|Feedback & Targets| UIForm
```

### 6. UI Prototypes (Sketches)

```
[Home Roster]                 [Child Detail]                 [Supervisor Dashboard]
+-------------------+        +-------------------+          +-------------------+
| Due (5)  Overdue (2)|       | Child: A. Uwase   |          | Coverage 95%      |
| Uwase A.   DUE     |        | Next: Penta-3     |          | Villages at risk  |
| Kwizera B. OVERDUE |        | Button: Record    |          | Map + Trend chart |
| ...                |        | Timeline of doses |          | Filter: Sector    |
+-------------------+        +-------------------+          +-------------------+
```

### 7. Non-Functional Requirements
- **Performance:** Synchronize 500 child records per CHW in <2 minutes on 4G; offline CRUD within 200 ms.  
- **Security:** Device-level PIN, OAuth2 access tokens, encrypted local storage, audit trails for every Immunization change.  
- **Reliability:** Conflict resolution strategy for merges; retries + exponential backoff for network calls.  
- **Usability:** Localized UI (Kinyarwanda, English), consistent iconography, clear status badges.  
- **Maintainability:** Modular FHIR client SDK, automated lint/test pipelines, infrastructure-as-code scripts.

### 8. Future Enhancements
- Integration with vaccine stock management (FHIR `SupplyDelivery`).  
- Geospatial clustering for outreach planning.  
- Embedded analytics powered by DHIS2 adapters.



