package com.finalprojectgroupae.immunization.data.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FhirCommunication {
    @SerializedName("resourceType")
    public String resourceType = "Communication";
    
    public String id;
    public String status; // "preparation", "in-progress", "completed", "not-done", "entered-in-error"
    public List<Category> category;
    public CodeableConcept medium; // SMS, Push, WhatsApp, etc.
    public Reference subject; // Patient reference
    public List<Reference> recipient;
    public List<Payload> payload;
    public String sent; // ISO 8601 datetime

    public static class Category {
        public List<Coding> coding;
    }

    public static class Coding {
        public String system;
        public String code;
        public String display;
    }

    public static class CodeableConcept {
        public List<Coding> coding;
        public String text;
    }

    public static class Reference {
        public String reference; // "Patient/{id}" or "RelatedPerson/{id}"
    }

    public static class Payload {
        public String contentString;
        public Reference contentReference;
    }
}



