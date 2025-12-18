package com.finalprojectgroupae.immunization.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;
import com.finalprojectgroupae.immunization.data.repository.UserRepository;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Enhanced credential manager that uses Room database for user storage
 * and SharedPreferences for session management.
 */
public class AuthManager {

    public static final String ROLE_CHW = "chw"; // Community Health Worker (replaces Admin)
    public static final String ROLE_PARENT = "parent"; // Parent/Guardian (replaces User)
    public static final String ROLE_ADMIN = "admin"; // System Admin (has all permissions)
    public static final String ROLE_HEALTH_OFFICER = "health_officer"; // Health Officer

    private static final String PREFS_NAME = "immunization_auth_prefs";
    private static final String KEY_ACTIVE_USERNAME = "auth_active_username";
    private static final String KEY_ACTIVE_NAME = "auth_active_name";
    private static final String KEY_ACTIVE_ROLE = "auth_active_role";

    private final SharedPreferences prefs;
    private final UserRepository userRepository;
    private final UserDao userDao;

    private static final UserSeed[] DEFAULT_USERS = new UserSeed[]{
            // System Admin - Full access
            new UserSeed("System Admin", "admin", "admin123", ROLE_ADMIN),
            
            // Community Health Workers
            new UserSeed("CHW - Ruth Gwiza", "chwruth", "chw123", ROLE_CHW),
            new UserSeed("CHW - Nziza Benjamin", "chwnziza", "chw123", ROLE_CHW),
            new UserSeed("CHW - Test User", "chwtest", "chw123", ROLE_CHW),
            
            // Health Officer
            new UserSeed("Health Officer", "healthofficer", "health123", ROLE_HEALTH_OFFICER),
            new UserSeed("Health Officer - Supervisor", "supervisor", "super123", ROLE_HEALTH_OFFICER),
            
            // Parents/Guardians - Simple usernames and passwords
            new UserSeed("Parent - Ruth Gwiza", "ruthgwiza", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Nziza Benjamin", "nzizabenjamin", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Cyubahiro Eddy", "cyubahiro", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Baraka Johnson", "barakajohnson", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Tonkuba Decon", "tonkubadecon", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Manira Theoneste", "maniratheoneste", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Kidda Vinah", "kiddavinah", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Munezero Eugene", "munezeroeugene", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Serge Dukuziyaremye", "sergedukuziyaremye", "parent123", ROLE_PARENT),
            new UserSeed("Parent - Ineza", "ineza74", "parent123", ROLE_PARENT),
            
            // Test accounts for easy access
            new UserSeed("Test CHW", "testchw", "test123", ROLE_CHW),
            new UserSeed("Test Parent", "testparent", "test123", ROLE_PARENT)
    };

    public AuthManager(@NonNull Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userRepository = new UserRepository(context);
        userDao = AppDatabase.getInstance(context).userDao();
    }

    /**
     * Seeds the database with curated demo accounts so first-time users can log in.
     * This method ensures all default users are created with normalized usernames.
     */
    public void ensureSeedUsers() {
        new Thread(() -> {
            try {
                // Wait a bit for database to be ready
                Thread.sleep(500);
                
                for (UserSeed seed : DEFAULT_USERS) {
                    try {
                        // Normalize username to match login behavior
                        String normalizedUsername = normalizeIdentifier(seed.username);
                        String normalizedRole = normalizeRole(seed.role);
                        
                        UserEntity existing = userDao.getUserByUsername(normalizedUsername);
                        if (existing == null) {
                            UserEntity user = new UserEntity(
                                normalizedUsername,
                                seed.displayName,
                                seed.password, // Password is stored as-is (not normalized)
                                normalizedRole
                            );
                            userDao.insertUser(user);
                            android.util.Log.d("AuthManager", "Seeded user: " + normalizedUsername + " (" + normalizedRole + ")");
                        } else {
                            // Update existing user to ensure correct role and password
                            existing.name = seed.displayName;
                            existing.password = seed.password;
                            existing.role = normalizedRole;
                            userDao.updateUser(existing);
                            android.util.Log.d("AuthManager", "Updated user: " + normalizedUsername);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("AuthManager", "Error seeding user: " + seed.username, e);
                    }
                }
                android.util.Log.d("AuthManager", "Finished seeding users");
            } catch (Exception e) {
                android.util.Log.e("AuthManager", "Error in ensureSeedUsers", e);
            }
        }).start();
    }

    public boolean signUp(@NonNull String name,
                          @NonNull String username,
                          @NonNull String password,
                          @NonNull String role) {

        String normalizedUsername = normalizeIdentifier(username);
        String normalizedRole = normalizeRole(role);
        
        if (!TextUtils.equals(normalizedRole, ROLE_ADMIN)
                && !TextUtils.equals(normalizedRole, ROLE_PARENT)
                && !TextUtils.equals(normalizedRole, ROLE_CHW)
                && !TextUtils.equals(normalizedRole, ROLE_HEALTH_OFFICER)) {
            return false;
        }

        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] result = {false};

        userRepository.getUserByUsername(normalizedUsername, new UserRepository.RepositoryCallback<UserEntity>() {
            @Override
            public void onSuccess(UserEntity user) {
                // User already exists
                result[0] = false;
                latch.countDown();
            }

            @Override
            public void onError(Exception error) {
                // User doesn't exist, create new one
                UserEntity newUser = new UserEntity(normalizedUsername, name.trim(), password, normalizedRole);
                userRepository.insertUser(newUser, new UserRepository.RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        result[0] = true;
                        latch.countDown();
                    }

                    @Override
                    public void onError(Exception error) {
                        result[0] = false;
                        latch.countDown();
                    }
                });
            }
        });

        try {
            latch.await(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            return false;
        }
        return result[0];
    }

    public boolean login(@NonNull String username,
                         @NonNull String password,
                         @NonNull String role) {

        String normalizedUsername = normalizeIdentifier(username);
        String normalizedRole = normalizeRole(role);

        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] result = {false};

        userRepository.authenticateUser(normalizedUsername, password, normalizedRole, 
            new UserRepository.RepositoryCallback<UserEntity>() {
                @Override
                public void onSuccess(UserEntity user) {
                    prefs.edit()
                            .putString(KEY_ACTIVE_USERNAME, user.username)
                            .putString(KEY_ACTIVE_NAME, user.name)
                            .putString(KEY_ACTIVE_ROLE, user.role)
                            .apply();
                    result[0] = true;
                    latch.countDown();
                }

                @Override
                public void onError(Exception error) {
                    result[0] = false;
                    latch.countDown();
                }
            });

        try {
            latch.await(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            return false;
        }
        return result[0];
    }

    public void logout() {
        prefs.edit()
                .remove(KEY_ACTIVE_USERNAME)
                .remove(KEY_ACTIVE_NAME)
                .remove(KEY_ACTIVE_ROLE)
                .apply();
    }

    public boolean isLoggedIn() {
        return !TextUtils.isEmpty(prefs.getString(KEY_ACTIVE_USERNAME, null));
    }

    @Nullable
    public String getActiveRole() {
        return prefs.getString(KEY_ACTIVE_ROLE, null);
    }
    
    @Nullable
    public String getActiveUsername() {
        return prefs.getString(KEY_ACTIVE_USERNAME, null);
    }
    
    @Nullable
    public String getActiveName() {
        return prefs.getString(KEY_ACTIVE_NAME, null);
    }


    private String normalizeIdentifier(@NonNull String handle) {
        return handle.trim().toLowerCase();
    }

    private String normalizeRole(@NonNull String role) {
        return role.trim().toLowerCase();
    }


    private static class UserSeed {
        final String displayName;
        final String username;
        final String password;
        final String role;

        private UserSeed(String displayName, String username, String password, String role) {
            this.displayName = displayName;
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }
}


