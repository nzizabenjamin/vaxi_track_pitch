package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirPatient;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for managing user data.
 * Saves users both locally (Room) and to FHIR cloud for backup.
 */
public class UserRepository {
    private final UserDao userDao;
    private final FhirApiService apiService;
    private final ExecutorService executor;

    public UserRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        userDao = database.userDao();
        apiService = ApiClient.getApiService();
        executor = Executors.newSingleThreadExecutor();
    }

    /**
     * Inserts a user locally and syncs to FHIR cloud
     */
    public void insertUser(UserEntity user, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                userDao.insertUser(user);
                
                // Sync to FHIR cloud (non-blocking)
                syncUserToFhir(user);
                
                if (callback != null) {
                    callback.onSuccess(null);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Syncs user to FHIR server as a Practitioner/Person resource
     */
    private void syncUserToFhir(UserEntity user) {
        try {
            // Create a FHIR Patient resource to store user info (as Person/Practitioner)
            FhirPatient fhirUser = new FhirPatient();
            
            // Set identifier
            FhirPatient.Identifier identifier = new FhirPatient.Identifier();
            identifier.system = "http://immunization-app.rw/user";
            identifier.value = user.username;
            fhirUser.identifier = Arrays.asList(identifier);
            
            // Set name
            FhirPatient.Name name = new FhirPatient.Name();
            if (user.name != null && user.name.contains(" ")) {
                String[] parts = user.name.split(" ", 2);
                name.family = parts.length > 1 ? parts[1] : parts[0];
                name.given = Arrays.asList(parts[0]);
            } else {
                name.family = user.name;
                name.given = Arrays.asList(user.name);
            }
            fhirUser.name = Arrays.asList(name);
            
            // Set extension for role
            // Note: In a production system, use Practitioner resource for healthcare workers
            
            // Create on FHIR server
            apiService.createPatient(fhirUser).enqueue(new Callback<FhirPatient>() {
                @Override
                public void onResponse(Call<FhirPatient> call, Response<FhirPatient> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        android.util.Log.d("UserRepository", "User synced to FHIR: " + user.username + 
                            " -> " + response.body().id);
                    }
                }

                @Override
                public void onFailure(Call<FhirPatient> call, Throwable t) {
                    android.util.Log.w("UserRepository", "Failed to sync user to FHIR: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            android.util.Log.e("UserRepository", "Error syncing user to FHIR", e);
        }
    }

    public void authenticateUser(String username, String password, String role, RepositoryCallback<UserEntity> callback) {
        executor.execute(() -> {
            try {
                // Normalize username and role for lookup
                String normalizedUsername = username != null ? username.trim().toLowerCase() : "";
                String normalizedRole = role != null ? role.trim().toLowerCase() : "";
                
                UserEntity user = userDao.getUserByUsernameAndRole(normalizedUsername, normalizedRole);
                if (user != null && user.password != null && user.password.equals(password)) {
                    userDao.updateLastLogin(normalizedUsername, System.currentTimeMillis());
                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                } else {
                    // Try without role check as fallback (for backward compatibility)
                    if (user == null) {
                        user = userDao.getUserByUsername(normalizedUsername);
                    }
                    if (user != null && user.password != null && user.password.equals(password)) {
                        // Check if role matches
                        if (user.role != null && user.role.equals(normalizedRole)) {
                            userDao.updateLastLogin(normalizedUsername, System.currentTimeMillis());
                            if (callback != null) {
                                callback.onSuccess(user);
                            }
                        } else {
                            if (callback != null) {
                                callback.onError(new Exception("Invalid role for user"));
                            }
                        }
                    } else {
                        if (callback != null) {
                            callback.onError(new Exception("Invalid username or password"));
                        }
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("UserRepository", "Authentication error", e);
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getUserByUsername(String username, RepositoryCallback<UserEntity> callback) {
        executor.execute(() -> {
            try {
                UserEntity user = userDao.getUserByUsername(username);
                if (callback != null) {
                    callback.onSuccess(user);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void updatePassword(String username, String newPassword, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                UserEntity user = userDao.getUserByUsername(username);
                if (user != null) {
                    userDao.updatePassword(username, newPassword);
                    if (callback != null) {
                        callback.onSuccess(null);
                    }
                } else {
                    if (callback != null) {
                        callback.onError(new Exception("User not found"));
                    }
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    /**
     * Gets all users (for Admin features)
     */
    public void getAllUsers(RepositoryCallback<List<UserEntity>> callback) {
        executor.execute(() -> {
            try {
                List<UserEntity> users = userDao.getAllUsers();
                if (callback != null) {
                    callback.onSuccess(users);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}
