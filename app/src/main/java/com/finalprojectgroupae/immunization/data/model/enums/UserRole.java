package com.finalprojectgroupae.immunization.data.model.enums;

/**
 * Enum representing user roles in the system
 */
public enum UserRole {
    SUPER_ADMIN,  // Can create CHWs
    CHW,          // Community Health Worker - can create parents and children
    PARENT        // Parent/Guardian - can view their children's records
}

