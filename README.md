## final-project-group-ae

### Concept Note

**Project title:** Immunization Planner & Tracker  
**Problem statement:** Community health workers (CHWs) and caregivers often rely on paper registers or disconnected apps to decide which child needs which vaccine and when. Missed doses translate to low coverage, delayed disease protection, and high operational costs.  
**Proposed solution:** A collaborative mobile-first system that ingests and shares immunization data through HL7® FHIR® services so that CHWs, parents, and district supervisors always have synchronized schedules, reminders, and coverage analytics.

#### How FHIR enables the solution
- **Patient & RelatedPerson resources** keep longitudinal child and caregiver profiles that can be pulled or updated from the national health information exchange.
- **Immunization resources** capture administered doses, lot numbers, and adverse events, allowing automated validation of catch-up plans.
- **CarePlan + PlanDefinition** model individualized vaccine schedules derived from WHO EPI timelines, enabling configurable clinical decision support.
- **Appointment** resources coordinate upcoming sessions (outreach vs. facility visits) and allow rescheduling through standard APIs.
- **Communication** resources deliver multilingual reminders/alerts that remain auditable inside the shared record.
- **Subscription / Task** patterns (future scope) will notify CHWs whenever a child becomes overdue or a vaccine batch is recalled.

#### Key features
1. **Coverage dashboard:** Prioritized roster of children with status badges (due, overdue, completed, defaulter).  
2. **Smart scheduling:** Auto-generates visit plans per village using FHIR PlanDefinition rules and local outreach calendars.  
3. **Reminder engine:** Push, SMS, or USSD reminders mapped to FHIR Communication resources to ensure closed-loop accountability.  
4. **Incident logging:** Capture contraindications or missed doses directly against the Immunization record for quality audits.  
5. **Offline-first mobile app:** Local cache of relevant FHIR bundles with conflict resolution once connectivity returns.

#### Project structure
- `app/` — Android Studio module (Jetpack Compose UI, navigation, sample data, theming).  
- `Docs/` — SRS package, diagrams, and high-fidelity SVG screen mockups.  
- `README.md` — Concept note, collaboration workflow, and build instructions.

#### Collaboration workflow
1. Each contributor works from a branch named after their student ID (e.g., `git checkout -b 24881`).  
2. Changes are merged into `main` via pull requests to ensure reviews and traceability.  
3. Diagram sources (Mermaid, Figma links, etc.) stay in `Docs/SRS.md`; exported images can be added later if needed.  
4. Any integration with external FHIR servers must store secrets via environment variables (never in Git).

#### Next steps
- Finalize SRS assets and validate them with stakeholders.  
- Stub mobile and backend services that connect to a sandbox FHIR server (e.g., HAPI, Google Cloud Healthcare).  
- Prepare deployment scripts for the upcoming GitLab release milestone.

---

## Android Studio deliverable

### Tech stack
- **Jetpack Compose + Material 3** for declarative UI, adaptive color, and animation-ready scaffolds.  
- **Navigation Compose** to orchestrate the five core experiences (Roster, Child Detail, Schedule, Reminders, Dashboard).  
- **Coil (SVG support)** to render the custom vector illustrations bundled under `res/drawable`.  
- **Kotlin DSL models** (`DemoRepository`) that mimic FHIR `Patient`, `Immunization`, `CarePlan`, and `Communication` resources for quick demos.

### How to open & run
1. `git clone` the repository and open the root folder in **Android Studio Iguana+**.  
2. Sync Gradle (wrapper already pins **AGP 8.3.1 / Kotlin 1.9.22 / Gradle 8.6**).  
3. Select a device or emulator running **API 24+** and press **Run**.  
4. Optional: execute `./gradlew assembleDebug` from the terminal for CI builds.

### Screen tour
| Screen | Description | Preview |
| --- | --- | --- |
| Roster / Home | Gradient hero with quick actions + prioritized child cards that surface vaccine name, due date, and status badges. | ![Home](Docs/screens/home.svg) |
| Child Detail | Rich profile panel showing caregiver contact, next vaccine, and CTA to open the full schedule. | ![Child detail](Docs/screens/child_detail.svg) |
| Schedule | Timeline of upcoming appointments including facility, mode (outreach vs facility), and precise times. | ![Schedule](Docs/screens/schedule.svg) |
| Reminder Queue | Audit-friendly list of SMS/Push/WhatsApp notifications with status chips that map back to FHIR `Communication`. | ![Reminders](Docs/screens/reminders.svg) |
| Coverage Dashboard | Summaries for due/overdue/completed cohorts plus a roster for supervisors to drill down. | ![Dashboard](Docs/screens/dashboard.svg) |

Each Compose screen mirrors these mockups through reusable cards (`ChildRosterCard`, `AppointmentCard`, `ReminderCard`) so designers can tweak colors/typography from a single source of truth (`ui/theme`). The vector illustrations ensure the prototype feels polished even before real imagery or screenshots are available.

