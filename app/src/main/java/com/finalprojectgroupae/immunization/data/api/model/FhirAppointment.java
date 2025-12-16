package com.finalprojectgroupae.immunization.data.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FhirAppointment {
    @SerializedName("resourceType")
    public String resourceType = "Appointment";
    
    public String id;
    public List<Identifier> identifier;
    public String status; // "proposed", "pending", "booked", "arrived", "fulfilled", "cancelled"
    public CodeableConcept serviceType;
    public Reference patient;
    public String start; // ISO 8601 datetime
    public String end; // ISO 8601 datetime
    public List<Participant> participant;
    public String description;

    public static class Identifier {
        public String system;
        public String value;
    }

    public static class CodeableConcept {
        public List<Coding> coding;
        public String text;
    }

    public static class Coding {
        public String system;
        public String code;
        public String display;
    }

    public static class Reference {
        public String reference; // "Patient/{id}" or "Location/{id}"
    }

    public static class Participant {
        public List<Reference> actor;
        public String required; // "required", "optional", "information-only"
        public String status; // "accepted", "declined", "tentative", "needs-action"
    }
}



