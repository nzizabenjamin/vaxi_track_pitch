package com.finalprojectgroupae.immunization.data.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FhirPatient {
    @SerializedName("resourceType")
    public String resourceType = "Patient";
    
    public String id;
    public List<Identifier> identifier;
    public List<Name> name;
    public String birthDate;
    public String gender;
    public List<Address> address;
    public List<Contact> contact;

    public static class Identifier {
        public String system;
        public String value;
    }

    public static class Name {
        public String use;
        public String family;
        public List<String> given;
    }

    public static class Address {
        public String use;
        public List<String> line;
        public String city;
        public String district;
        public String country;
    }

    public static class Contact {
        public List<Telecom> telecom;
        public Relationship relationship;
    }

    public static class Telecom {
        public String system; // "phone", "email", etc.
        public String value;
        public String use; // "mobile", "home", etc.
    }

    public static class Relationship {
        public List<Coding> coding;
    }

    public static class Coding {
        public String system;
        public String code;
        public String display;
    }
}



