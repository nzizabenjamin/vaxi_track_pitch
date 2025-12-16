package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.database.VaxiTrackRepository;
import com.finalprojectgroupae.immunization.data.model.Guardian;
import com.finalprojectgroupae.immunization.data.model.User;
import com.finalprojectgroupae.immunization.data.model.enums.UserRole;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing users and guardians with hierarchical business logic:
 * - Super Admin creates CHW
 * - CHW creates Parent (Guardian) and Child (Patient)
 */
public class UserService {
    private final VaxiTrackRepository repository;

    public UserService(VaxiTrackRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates a CHW user (only Super Admin can do this)
     * @param superAdminUserId The Super Admin user ID creating the CHW
     * @param username CHW username
     * @param password CHW password
     * @param firstName CHW first name
     * @param lastName CHW last name
     * @param email CHW email
     * @param phoneNumber CHW phone number
     * @return Created CHW user
     * @throws IllegalArgumentException if creator is not Super Admin
     */
    public User createCHW(String superAdminUserId, String username, String password,
                          String firstName, String lastName, String email, String phoneNumber) {
        // Verify creator is Super Admin
        User creator = repository.getUser(superAdminUserId);
        if (creator == null || creator.getRole() != UserRole.SUPER_ADMIN) {
            throw new IllegalArgumentException("Only Super Admin can create CHW users");
        }

        // Check if username already exists
        if (repository.getUserByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists");
        }

        String chwUserId = UUID.randomUUID().toString();
        User chw = User.createCHW(chwUserId, username, password, firstName, lastName, email, phoneNumber, superAdminUserId);
        repository.addUser(chw);
        return chw;
    }

    /**
     * Creates a Parent user and Guardian (only CHW can do this)
     * @param chwUserId The CHW user ID creating the parent
     * @param username Parent username
     * @param password Parent password
     * @param firstName Parent first name
     * @param lastName Parent last name
     * @param email Parent email
     * @param phoneNumber Parent phone number
     * @param address Parent address
     * @param relationship Relationship to child (e.g., "Mother", "Father")
     * @return Created Guardian (which includes the User)
     * @throws IllegalArgumentException if creator is not CHW
     */
    public Guardian createParent(String chwUserId, String username, String password,
                                 String firstName, String lastName, String email,
                                 String phoneNumber, String address, String relationship) {
        // Verify creator is CHW
        User creator = repository.getUser(chwUserId);
        if (creator == null || creator.getRole() != UserRole.CHW) {
            throw new IllegalArgumentException("Only CHW can create Parent users");
        }

        // Check if username already exists
        if (repository.getUserByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Create User with PARENT role
        String parentUserId = UUID.randomUUID().toString();
        User parentUser = User.createParent(parentUserId, username, password, firstName, lastName,
                                           email, phoneNumber, chwUserId);
        repository.addUser(parentUser);

        // Create Guardian linked to the User
        String guardianId = UUID.randomUUID().toString();
        Guardian guardian = Guardian.createGuardian(guardianId, parentUserId, firstName, lastName,
                                                   phoneNumber, email, address, relationship, chwUserId);
        repository.addGuardian(guardian);

        return guardian;
    }

    /**
     * Authenticates a user
     * @param username Username
     * @param password Password
     * @return User if authentication successful, null otherwise
     */
    public User authenticate(String username, String password) {
        User user = repository.getUserByUsername(username);
        if (user != null && user.isActive() && user.getPassword().equals(password)) {
            // In production, use proper password hashing (bcrypt, etc.)
            return user;
        }
        return null;
    }

    /**
     * Gets user by ID
     */
    public User getUser(String userId) {
        return repository.getUser(userId);
    }

    /**
     * Gets user by username
     */
    public User getUserByUsername(String username) {
        return repository.getUserByUsername(username);
    }

    /**
     * Gets all CHWs (for Super Admin to view)
     */
    public List<User> getAllCHWs() {
        return repository.getUsersByRole(UserRole.CHW);
    }

    /**
     * Gets all parents created by a specific CHW
     */
    public List<Guardian> getParentsByCHW(String chwUserId) {
        return repository.getGuardiansByCreatedBy(chwUserId);
    }

    /**
     * Gets guardian by ID
     */
    public Guardian getGuardian(String guardianId) {
        return repository.getGuardian(guardianId);
    }

    /**
     * Gets guardian by user ID
     */
    public Guardian getGuardianByUserId(String userId) {
        return repository.getGuardianByUserId(userId);
    }
}

