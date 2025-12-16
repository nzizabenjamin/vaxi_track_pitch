package com.finalprojectgroupae.immunization.data.database;

import androidx.annotation.Nullable;
import androidx.room.TypeConverter;

import java.util.Date;

public class Converters {
    /**
     * Converts a Date object to a Long timestamp for database storage.
     * @param date The Date object to convert, can be null
     * @return The timestamp in milliseconds, or null if date is null
     */
    @TypeConverter
    @Nullable
    public static Long dateToTimestamp(@Nullable Date date) {
        return date == null ? null : date.getTime();
    }

    /**
     * Converts a Long timestamp to a Date object for use in the application.
     * @param timestamp The timestamp in milliseconds, can be null
     * @return The Date object, or null if timestamp is null
     */
    @TypeConverter
    @Nullable
    public static Date timestampToDate(@Nullable Long timestamp) {
        return timestamp == null ? null : new Date(timestamp);
    }
}

