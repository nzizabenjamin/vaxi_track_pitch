## Immunization Planner & Tracker

### Concept Note

**Project title:** Immunization Planner & Tracker  
**Problem statement:** Community health workers (CHWs) and caregivers often rely on paper registers or disconnected apps to decide which child needs which vaccine and when. Missed doses translate to low coverage, delayed disease protection, and high operational costs.  
**Proposed solution:** A collaborative mobile-first system that ingests and shares immunization data through HL7® FHIR® services so that CHWs, parents, and district supervisors always have synchronized schedules, reminders, and coverage analytics.

### How FHIR APIs power this project
To adopt FHIR effectively we will reference the official HL7 specifications and the HAPI/GCP sandbox endpoints. Key resources and the capabilities they unlock for the app include:

| FHIR Resource | How we will use it |
| --- | --- |
| `Patient` & `RelatedPerson` | Maintain longitudinal child and caregiver profiles, including demographics, birth data, and caregiver contacts fetched via RESTful `Patient/{id}` calls. |
| `Immunization` | Log administered doses, capture vaccine codes (CVX/SNOMED), lot numbers, and adverse events, enabling validation of catch-up plans through `Immunization?patient={id}` queries. |
| `CarePlan` + `PlanDefinition` | Represent personalized vaccine roadmaps generated from WHO EPI rules; `PlanDefinition/$apply` helps derive next actions for a specific child. |
| `Appointment` | Coordinate outreach vs. facility sessions, supporting scheduling/rescheduling with `Appointment` create/update operations. |
| `Communication` | Deliver auditable reminders (SMS, push, WhatsApp) mapped to FHIR so notifications remain part of the medical record. |
| `Subscription` / `Task` (future) | Trigger CHW alerts whenever a child becomes overdue or a vaccine batch requires recall, leveraging event-driven FHIR APIs. |

Any integration with production FHIR servers must keep credentials outside the repo (environment variables or secret managers) and follow the SMART-on-FHIR guidelines for authentication.

### Key product features
1. **Coverage dashboard:** Prioritized roster of children with status badges (due, overdue, completed, defaulter).  
2. **Smart scheduling:** Auto-generated visit plans per village using FHIR PlanDefinition rules and local outreach calendars.  
3. **Reminder engine:** Push, SMS, or USSD reminders mapped to FHIR Communication resources to ensure closed-loop accountability.  
4. **Incident logging:** Capture contraindications or missed doses directly against the Immunization record for quality audits.  
5. **Offline-first mobile app:** Local cache of relevant FHIR bundles with conflict resolution once connectivity returns.

### Collaboration workflow
1. **Branch naming:** every contributor works from a branch named after their student ID. Current assignments:  
   - `26082-ruth.gwiza`  
   - `26240-nzizabenjamin`  
   - `24881-cyubahiroeddyprince`  
   - `25583-barakajohnsonbright`  
   - `25713-tonkubadecon`  
   - `26078-maniratheoneste728`  
   - `25231-kiddavinah`  
   - `26506-munezeroeugene`  
   - `26084-sergedukuziyaremye`  
   - `25948-ineza74`
2. Raise pull requests into `main` for peer review before merging.
3. Store diagrams, requirements, and any design artifacts under `Docs/` (see SRS guidance below).
4. Environment secrets, API keys, and PHI never belong in Git—use `.env`, OS keychains, or CI secret stores.

### Immediate deliverables (due Monday morning)
These belong in `Docs/SRS.md` (with source files exported under `Docs/` as needed):
- **Use Case Diagram**
- **Class Diagram**
- **Data Flow Diagram (DFD)**
- **UI Prototypes / Sketches**

Ensure each artifact clearly references the FHIR touchpoints (e.g., include `Patient`/`Immunization` entities in the class diagram, show API interactions in the DFD, etc.).

### Repository structure
- `app/` — Android module (Java, XML layouts, navigation, theming, demo data).
- `Docs/` — Software Requirements Specification, diagrams, UI assets, planning notes.
- `README.md` — Concept overview, FHIR integration guide, collaboration rules.

### Android build summary
- **Tech stack:** Android View system + Material Components; Jetpack Navigation via `FragmentManager`; Coil for SVG rendering.  
- **Tooling:** AGP 8.3.1, Kotlin stdlib for tooling only (app code in Java), Gradle 8.6, JDK 17.  
- **Build:** `./gradlew assembleDebug` (ensure `JAVA_HOME` points to JDK 17).  
- **Device requirement:** API level 24+.

### Screen tour
| Screen | Description | Preview |
| --- | --- | --- |
| Roster / Home | Priority child list with vaccine due dates and caregiver context plus quick-access CTA. | ![Home](Docs/screens/home.svg) |
| Child Detail | Rich profile panel showing caregiver contact, next vaccine, and schedule timeline. | ![Child detail](Docs/screens/child_detail.svg) |
| Schedule | Upcoming appointments (facility vs outreach) with dates, times, and modes. | ![Schedule](Docs/screens/schedule.svg) |
| Reminder Queue | SMS/Push/WhatsApp reminders mapped to FHIR `Communication` resources. | ![Reminders](Docs/screens/reminders.svg) |
| Coverage Dashboard | Aggregated counts for due/overdue/completed plus outreach sessions. | ![Dashboard](Docs/screens/dashboard.svg) |

Illustrations live under `res/drawable`, so designers can iterate without touching Java code.

