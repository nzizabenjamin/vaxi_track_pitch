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
            new UserSeed("System Admin", "admin", "Admin123", ROLE_ADMIN),
            new UserSeed("CHW - Ruth Gwiza", "chw.ruth", "chw123", ROLE_CHW),
            new UserSeed("CHW - Nziza Benjamin", "chw.nziza", "chw123", ROLE_CHW),
            new UserSeed("Parent - Ruth Gwiza", "ruth.gwiza", "26082", ROLE_PARENT),
            new UserSeed("Parent - Nziza Benjamin", "nzizabenjamin", "26240", ROLE_PARENT),
            new UserSeed("Parent - Cyubahiro Eddy Prince", "cyubahiroeddyprince", "24881", ROLE_PARENT),
            new UserSeed("Parent - Baraka Johnson Bright", "barakajohnsonbright", "25583", ROLE_PARENT),
            new UserSeed("Parent - Tonkuba Decon", "tonkubadecon", "25713", ROLE_PARENT),
            new UserSeed("Parent - Manira Theoneste", "maniratheoneste728", "26078", ROLE_PARENT),
            new UserSeed("Parent - Kidda Vinah", "kiddavinah", "25231", ROLE_PARENT),
            new UserSeed("Parent - Munezero Eugene", "munezeroeugene", "26506", ROLE_PARENT),
            new UserSeed("Parent - Serge Dukuziyaremye", "sergedukuziyaremye", "26084", ROLE_PARENT),
            new UserSeed("Parent - Ineza 74", "ineza74", "25948", ROLE_PARENT)
    };

    public AuthManager(@NonNull Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userRepository = new UserRepository(context);
        userDao = AppDatabase.getInstance(context).userDao();
    }

    /**
     * Seeds the database with curated demo accounts so first-time users can log in.
     */
    public void ensureSeedUsers() {
        new Thread(() -> {
            for (UserSeed seed : DEFAULT_USERS) {
                UserEntity existing = userDao.getUserByUsername(seed.username);
                if (existing == null) {
                    UserEntity user = new UserEntity(
                            seed.username,
                            seed.displayName,
                            seed.password,
                            seed.role
                    );
                    userDao.insertUser(user);
                } else {
                    // Keep demo accounts fresh in case credentials changed
                    boolean needsUpdate =
                            !seed.password.equals(existing.password) ||
                            !seed.role.equals(existing.role) ||
                            !seed.displayName.equals(existing.name);
                    if (needsUpdate) {
                        existing.password = seed.password;
                        existing.role = seed.role;
                        existing.name = seed.displayName;
                        userDao.updateUser(existing);
                    }
                }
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
                if (user != null) {
                    // User already exists
                    result[0] = false;
                    latch.countDown();
                    return;
                }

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

            @Override
            public void onError(Exception error) {
                // Treat lookup failure as non-existent and try to create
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

    /**
     * Login method that automatically detects user role from database
     * @param username Username
     * @param password Password
     * @return true if login successful, false otherwise
     */
    public boolean login(@NonNull String username, @NonNull String password) {
        String normalizedUsername = normalizeIdentifier(username);

        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] result = {false};

        userRepository.authenticateUser(normalizedUsername, password, 
            new UserRepository.RepositoryCallback<UserEntity>() {
                @Override
                public void onSuccess(UserEntity user) {
                    // Automatically detect and save role from database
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

    /**
     * Legacy login method with role parameter (kept for backward compatibility)
     */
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


