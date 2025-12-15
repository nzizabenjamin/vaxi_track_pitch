package com.finalprojectgroupae.immunization.data.model;

import java.util.Date;

/**
 * Master list of all vaccines (e.g., BCG, Penta, MMR)
 * Represents the definition/template for a vaccine
 */
public class VaccineDefinition {
    private String vaccineDefId;
    private String vaccineName;
    private String vaccineCode;  // CVX code
    private String description;
    private String manufacturer;
    private boolean isActive;

    public VaccineDefinition() {
    }

    public VaccineDefinition(String vaccineDefId, String vaccineName, String vaccineCode,
                            String description, String manufacturer, boolean isActive) {
        this.vaccineDefId = vaccineDefId;
        this.vaccineName = vaccineName;
        this.vaccineCode = vaccineCode;
        this.description = description;
        this.manufacturer = manufacturer;
        this.isActive = isActive;
    }

    /**
     * Creates a new vaccine definition
     */
    public static VaccineDefinition createVaccine(String vaccineDefId, String vaccineName,
                                                  String vaccineCode, String description,
                                                  String manufacturer) {
        VaccineDefinition vaccine = new VaccineDefinition();
        vaccine.setVaccineDefId(vaccineDefId);
        vaccine.setVaccineName(vaccineName);
        vaccine.setVaccineCode(vaccineCode);
        vaccine.setDescription(description);
        vaccine.setManufacturer(manufacturer);
        vaccine.setActive(true);
        return vaccine;
    }

    /**
     * Deactivates the vaccine
     */
    public void deactivateVaccine() {
        this.isActive = false;
    }

    /**
     * Gets vaccine information as a formatted string
     */
    public String getVaccineInfo() {
        return String.format("Vaccine: %s (Code: %s)\nDescription: %s\nManufacturer: %s\nStatus: %s",
                vaccineName, vaccineCode, description, manufacturer,
                isActive ? "Active" : "Inactive");
    }

    // Getters and Setters
    public String getVaccineDefId() {
        return vaccineDefId;
    }

    public void setVaccineDefId(String vaccineDefId) {
        this.vaccineDefId = vaccineDefId;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public String getVaccineCode() {
        return vaccineCode;
    }

    public void setVaccineCode(String vaccineCode) {
        this.vaccineCode = vaccineCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}

