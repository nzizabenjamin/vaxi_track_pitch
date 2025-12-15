package com.finalprojectgroupae.immunization.data.local;

import androidx.room.TypeConverter;

import com.finalprojectgroupae.immunization.data.model.DoseStatus;
import com.finalprojectgroupae.immunization.data.model.NotificationStatus;
import com.finalprojectgroupae.immunization.data.model.NotificationType;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Type converters for Room database
 * Converts complex types to/from database-compatible types
 */
public class Converters {
    
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    @TypeConverter
    public static DoseStatus fromDoseStatusString(String value) {
        return value == null ? null : DoseStatus.valueOf(value);
    }

    @TypeConverter
    public static String doseStatusToString(DoseStatus status) {
        return status == null ? null : status.name();
    }

    @TypeConverter
    public static NotificationType fromNotificationTypeString(String value) {
        return value == null ? null : NotificationType.valueOf(value);
    }

    @TypeConverter
    public static String notificationTypeToString(NotificationType type) {
        return type == null ? null : type.name();
    }

    @TypeConverter
    public static NotificationStatus fromNotificationStatusString(String value) {
        return value == null ? null : NotificationStatus.valueOf(value);
    }

    @TypeConverter
    public static String notificationStatusToString(NotificationStatus status) {
        return status == null ? null : status.name();
    }

    @TypeConverter
    public static List<Integer> fromIntegerListString(String value) {
        if (value == null || value.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> list = new ArrayList<>();
        String[] parts = value.split(",");
        for (String part : parts) {
            try {
                list.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException e) {
                // Skip invalid entries
            }
        }
        return list;
    }

    @TypeConverter
    public static String integerListToString(List<Integer> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(list.get(i));
        }
        return sb.toString();
    }

    @TypeConverter
    public static List<Date> fromDateListString(String value) {
        if (value == null || value.isEmpty()) {
            return new ArrayList<>();
        }
        List<Date> list = new ArrayList<>();
        String[] parts = value.split(",");
        for (String part : parts) {
            try {
                list.add(new Date(Long.parseLong(part.trim())));
            } catch (NumberFormatException e) {
                // Skip invalid entries
            }
        }
        return list;
    }

    @TypeConverter
    public static String dateListToString(List<Date> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(list.get(i).getTime());
        }
        return sb.toString();
    }
}

