package com.finalprojectgroupae.immunization.data.model;

import com.finalprojectgroupae.immunization.data.model.enums.UserRole;

import java.util.Date;

/**
 * User model representing system users (SuperAdmin, CHW, Parent)
 */
public class User {
    private String userId;
    private String username;
    private String password; // Should be hashed in production
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private UserRole role;
    private String createdBy; // userId of the user who created this user
    private Date createdAt;
    private boolean isActive;

    public User() {
        this.isActive = true;
        this.createdAt = new Date();
    }

    public User(String userId, String username, String password, String firstName, String lastName,
                String email, String phoneNumber, UserRole role, String createdBy) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.createdBy = createdBy;
        this.isActive = true;
        this.createdAt = new Date();
    }

    /**
     * Creates a new Super Admin user
     */
    public static User createSuperAdmin(String userId, String username, String password,
                                        String firstName, String lastName, String email, String phoneNumber) {
        return new User(userId, username, password, firstName, lastName, email, phoneNumber,
                       UserRole.SUPER_ADMIN, null); // Super Admin is not created by anyone
    }

    /**
     * Creates a new CHW user (must be created by Super Admin)
     */
    public static User createCHW(String userId, String username, String password,
                                 String firstName, String lastName, String email,
                                 String phoneNumber, String createdBySuperAdmin) {
        return new User(userId, username, password, firstName, lastName, email, phoneNumber,
                       UserRole.CHW, createdBySuperAdmin);
    }

    /**
     * Creates a new Parent user (must be created by CHW)
     */
    public static User createParent(String userId, String username, String password,
                                   String firstName, String lastName, String email,
                                   String phoneNumber, String createdByCHW) {
        return new User(userId, username, password, firstName, lastName, email, phoneNumber,
                       UserRole.PARENT, createdByCHW);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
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

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}

