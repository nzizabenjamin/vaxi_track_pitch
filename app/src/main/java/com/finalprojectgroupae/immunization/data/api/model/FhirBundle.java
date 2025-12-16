package com.finalprojectgroupae.immunization.data.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FhirBundle {
    @SerializedName("resourceType")
    public String resourceType = "Bundle";
    
    public String type; // "transaction", "batch", "searchset", etc.
    public List<Entry> entry;

    public static class Entry {
        public String fullUrl;
        public Resource resource;
        public Request request;
    }

    public static class Resource {
        @SerializedName("resourceType")
        public String resourceType;
        public String id;
        // Additional fields will be parsed based on resourceType
    }

    public static class Request {
        public String method; // "GET", "POST", "PUT", "DELETE"
        public String url;
    }
}



