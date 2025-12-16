package com.finalprojectgroupae.immunization.data.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FhirImmunization {
    @SerializedName("resourceType")
    public String resourceType = "Immunization";
    
    public String id;
    public Reference patient;
    public VaccineCode vaccineCode;
    public String occurrenceDateTime;
    public String lotNumber;
    public String status; // "completed", "entered-in-error"
    public boolean primarySource;
    public List<Reaction> reaction;

    public static class Reference {
        public String reference; // "Patient/{id}"
    }

    public static class VaccineCode {
        public List<Coding> coding;
    }

    public static class Coding {
        public String system; // "http://hl7.org/fhir/sid/cvx" for CVX codes
        public String code;
        public String display;
    }

    public static class Reaction {
        public boolean reported;
        public CodeableConcept detail;
    }

    public static class CodeableConcept {
        public List<Coding> coding;
        public String text;
    }
}



