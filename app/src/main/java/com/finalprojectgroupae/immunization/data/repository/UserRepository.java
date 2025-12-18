package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {
    private final UserDao userDao;
    private final ExecutorService executor;

    public UserRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        userDao = database.userDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void insertUser(UserEntity user, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                userDao.insertUser(user);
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

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}



