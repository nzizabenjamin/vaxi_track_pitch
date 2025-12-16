package com.finalprojectgroupae.immunization.data.model;

import java.util.Date;

/**
 * Guardian model representing a parent/guardian
 * Links to User (Parent role) and contains guardian-specific information
 */
public class Guardian {
    private String guardianId;
    private String userId; // Reference to User with PARENT role
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private String address;
    private String relationship; // e.g., "Mother", "Father", "Grandmother"
    private String createdBy; // CHW userId who created this guardian
    private Date createdAt;

    public Guardian() {
        this.createdAt = new Date();
    }

    public Guardian(String guardianId, String userId, String firstName, String lastName,
                   String phoneNumber, String email, String address, String relationship,
                   String createdBy) {
        this.guardianId = guardianId;
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.relationship = relationship;
        this.createdBy = createdBy;
        this.createdAt = new Date();
    }

    /**
     * Creates a new guardian (must be created by CHW)
     */
    public static Guardian createGuardian(String guardianId, String userId, String firstName,
                                          String lastName, String phoneNumber, String email,
                                          String address, String relationship, String createdByCHW) {
        return new Guardian(guardianId, userId, firstName, lastName, phoneNumber, email,
                          address, relationship, createdByCHW);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Getters and Setters
    public String getGuardianId() {
        return guardianId;
    }

    public void setGuardianId(String guardianId) {
        this.guardianId = guardianId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}

