package com.finalprojectgroupae.immunization.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A generic Result wrapper for handling success/failure states.
 * 
 * Provides a clean, functional approach to error handling in the
 * Immunization Planner & Tracker application.
 * 
 * Usage:
 * Result<User> result = repository.getUser(id);
 * if (result.isSuccess()) {
 *     User user = result.getData();
 * } else {
 *     String error = result.getError();
 * }
 *
 * @param <T> The type of data on success
 */
public class Result<T> {

    private final T data;
    private final String error;
    private final Exception exception;
    private final boolean success;

    private Result(T data, String error, Exception exception, boolean success) {
        this.data = data;
        this.error = error;
        this.exception = exception;
        this.success = success;
    }

    /**
     * Creates a successful result with data
     */
    @NonNull
    public static <T> Result<T> success(@Nullable T data) {
        return new Result<>(data, null, null, true);
    }

    /**
     * Creates a failure result with an error message
     */
    @NonNull
    public static <T> Result<T> error(@NonNull String message) {
        return new Result<>(null, message, null, false);
    }

    /**
     * Creates a failure result with an exception
     */
    @NonNull
    public static <T> Result<T> error(@NonNull Exception exception) {
        String message = exception.getMessage() != null ? 
            exception.getMessage() : exception.getClass().getSimpleName();
        return new Result<>(null, message, exception, false);
    }

    /**
     * Creates a failure result with both message and exception
     */
    @NonNull
    public static <T> Result<T> error(@NonNull String message, @Nullable Exception exception) {
        return new Result<>(null, message, exception, false);
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isFailure() {
        return !success;
    }

    @Nullable
    public T getData() {
        return data;
    }

    /**
     * Gets data or returns a default value if failed
     */
    @NonNull
    public T getDataOrDefault(@NonNull T defaultValue) {
        return data != null ? data : defaultValue;
    }

    @Nullable
    public String getError() {
        return error;
    }

    @Nullable
    public Exception getException() {
        return exception;
    }

    /**
     * Gets a user-friendly error message
     */
    @NonNull
    public String getUserFriendlyError() {
        if (error != null) {
            // Map technical errors to user-friendly messages
            if (error.contains("network") || error.contains("connect")) {
                return "Unable to connect. Please check your internet connection.";
            }
            if (error.contains("timeout")) {
                return "Request timed out. Please try again.";
            }
            if (error.contains("database") || error.contains("SQLite")) {
                return "An error occurred while saving data. Please try again.";
            }
            if (error.contains("authentication") || error.contains("credentials")) {
                return "Authentication failed. Please check your credentials.";
            }
            if (error.contains("permission")) {
                return "Permission denied. Please check your access rights.";
            }
            if (error.contains("not found")) {
                return "The requested item was not found.";
            }
            return error;
        }
        return "An unexpected error occurred. Please try again.";
    }

    /**
     * Transforms the data if successful
     */
    @NonNull
    public <R> Result<R> map(@NonNull Function<T, R> mapper) {
        if (success && data != null) {
            try {
                return Result.success(mapper.apply(data));
            } catch (Exception e) {
                return Result.error(e);
            }
        }
        return Result.error(error != null ? error : "No data");
    }

    /**
     * Functional interface for mapping
     */
    public interface Function<T, R> {
        R apply(T input) throws Exception;
    }

    @Override
    public String toString() {
        if (success) {
            return "Result.Success{data=" + data + "}";
        } else {
            return "Result.Error{message=" + error + "}";
        }
    }
}

