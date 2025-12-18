package com.finalprojectgroupae.immunization.data.api.model;

import java.util.List;

/**
 * FHIR R4 CarePlan Resource Model
 * 
 * Describes the intention of how one or more practitioners intend to deliver care
 * for a particular patient, group or community for a period of time.
 * 
 * Reference: https://www.hl7.org/fhir/R4/careplan.html
 */
public class FhirCarePlan {
    
    public String resourceType = "CarePlan";
    public String id;
    public Meta meta;
    public List<Identifier> identifier;
    public String status; // draft | active | on-hold | revoked | completed | entered-in-error | unknown
    public String intent; // proposal | plan | order | option
    public List<CodeableConcept> category;
    public String title;
    public String description;
    public Reference subject; // Patient reference
    public Period period;
    public String created;
    public Reference author;
    public List<Reference> careTeam;
    public List<Reference> addresses; // Conditions addressed
    public List<Reference> goal;
    public List<Activity> activity;
    public List<Annotation> note;

    public FhirCarePlan() {
        this.resourceType = "CarePlan";
        this.status = "active";
        this.intent = "plan";
    }

    /**
     * Meta information about the resource
     */
    public static class Meta {
        public String versionId;
        public String lastUpdated;
        public List<String> profile;
    }

    /**
     * Identifier for the care plan
     */
    public static class Identifier {
        public String system;
        public String value;
    }

    /**
     * Codeable concept for categorization
     */
    public static class CodeableConcept {
        public List<Coding> coding;
        public String text;
    }

    /**
     * Coding element
     */
    public static class Coding {
        public String system;
        public String code;
        public String display;
    }

    /**
     * Reference to another resource
     */
    public static class Reference {
        public String reference;
        public String display;
    }

    /**
     * Time period
     */
    public static class Period {
        public String start;
        public String end;
    }

    /**
     * Care plan activity
     */
    public static class Activity {
        public List<CodeableConcept> outcomeCodeableConcept;
        public List<Reference> outcomeReference;
        public List<Annotation> progress;
        public Reference reference; // Reference to contained resource
        public ActivityDetail detail;
    }

    /**
     * Activity detail - in-line definition of activity
     */
    public static class ActivityDetail {
        public String kind; // Appointment | CommunicationRequest | DeviceRequest | MedicationRequest | NutritionOrder | Task | ServiceRequest | VisionPrescription
        public List<String> instantiatesCanonical;
        public List<String> instantiatesUri;
        public CodeableConcept code;
        public List<CodeableConcept> reasonCode;
        public List<Reference> reasonReference;
        public List<Reference> goal;
        public String status; // not-started | scheduled | in-progress | on-hold | completed | cancelled | stopped | unknown | entered-in-error
        public CodeableConcept statusReason;
        public Boolean doNotPerform;
        public Period scheduledPeriod;
        public String scheduledString;
        public Timing scheduledTiming;
        public Reference location;
        public List<Reference> performer;
        public CodeableConcept productCodeableConcept;
        public Reference productReference;
        public Quantity dailyAmount;
        public Quantity quantity;
        public String description;
    }

    /**
     * Timing specification
     */
    public static class Timing {
        public List<String> event;
        public TimingRepeat repeat;
        public CodeableConcept code;
    }

    /**
     * Timing repeat specification
     */
    public static class TimingRepeat {
        public Integer frequency;
        public Integer frequencyMax;
        public Double period;
        public Double periodMax;
        public String periodUnit; // s | min | h | d | wk | mo | a
        public List<String> dayOfWeek;
        public List<String> timeOfDay;
        public String when;
        public Integer offset;
    }

    /**
     * Quantity
     */
    public static class Quantity {
        public Double value;
        public String unit;
        public String system;
        public String code;
    }

    /**
     * Annotation/note
     */
    public static class Annotation {
        public Reference authorReference;
        public String authorString;
        public String time;
        public String text;
    }

    /**
     * Creates an immunization care plan activity for a vaccine
     */
    public static Activity createImmunizationActivity(String vaccineCode, String vaccineName, 
            String doseNumber, String dueDate, String status) {
        Activity activity = new Activity();
        activity.detail = new ActivityDetail();
        activity.detail.kind = "ServiceRequest";
        activity.detail.status = status;
        activity.detail.description = vaccineName + " - Dose " + doseNumber;
        
        // Set the vaccine code
        activity.detail.code = new CodeableConcept();
        Coding coding = new Coding();
        coding.system = "http://hl7.org/fhir/sid/cvx";
        coding.code = vaccineCode;
        coding.display = vaccineName;
        activity.detail.code.coding = java.util.Arrays.asList(coding);
        activity.detail.code.text = vaccineName;
        
        // Set scheduled date
        if (dueDate != null) {
            activity.detail.scheduledString = dueDate;
        }
        
        return activity;
    }

    /**
     * Creates an immunization care plan for a child
     */
    public static FhirCarePlan createImmunizationCarePlan(String patientId, String patientName,
            String startDate, String endDate) {
        FhirCarePlan carePlan = new FhirCarePlan();
        carePlan.status = "active";
        carePlan.intent = "plan";
        carePlan.title = "Childhood Immunization Care Plan";
        carePlan.description = "WHO-recommended immunization schedule for children under 5 years";
        
        // Set category
        CodeableConcept category = new CodeableConcept();
        Coding categoryCoding = new Coding();
        categoryCoding.system = "http://hl7.org/fhir/care-plan-category";
        categoryCoding.code = "immunization";
        categoryCoding.display = "Immunization";
        category.coding = java.util.Arrays.asList(categoryCoding);
        category.text = "Immunization Care Plan";
        carePlan.category = java.util.Arrays.asList(category);
        
        // Set subject
        carePlan.subject = new Reference();
        carePlan.subject.reference = "Patient/" + patientId;
        carePlan.subject.display = patientName;
        
        // Set period
        carePlan.period = new Period();
        carePlan.period.start = startDate;
        carePlan.period.end = endDate;
        
        return carePlan;
    }
}

