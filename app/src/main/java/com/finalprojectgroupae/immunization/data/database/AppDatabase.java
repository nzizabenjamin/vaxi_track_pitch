package com.finalprojectgroupae.immunization.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.finalprojectgroupae.immunization.data.database.dao.AppointmentDao;
import com.finalprojectgroupae.immunization.data.database.dao.CarePlanDao;
import com.finalprojectgroupae.immunization.data.database.dao.ChildDao;
import com.finalprojectgroupae.immunization.data.database.dao.ImmunizationDao;
import com.finalprojectgroupae.immunization.data.database.dao.ReminderDao;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao;
import com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity;
import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;

@Database(
    entities = {
        UserEntity.class,
        ChildEntity.class,
        AppointmentEntity.class,
        ReminderEntity.class,
        ImmunizationEntity.class,
        CarePlanEntity.class
    },
    version = 3,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    private static final String DATABASE_NAME = "immunization_db";
    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract ChildDao childDao();
    public abstract AppointmentDao appointmentDao();
    public abstract ReminderDao reminderDao();
    public abstract ImmunizationDao immunizationDao();
    public abstract CarePlanDao carePlanDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    try {
                        Context appContext = context.getApplicationContext();
                        if (appContext == null) {
                            throw new IllegalStateException("Application context is null");
                        }
                        INSTANCE = Room.databaseBuilder(
                            appContext,
                            AppDatabase.class,
                            DATABASE_NAME
                        )
                        .fallbackToDestructiveMigration()
                        .build();
                    } catch (Exception e) {
                        android.util.Log.e("AppDatabase", "Failed to initialize database", e);
                        throw new RuntimeException("Database initialization failed: " + e.getMessage(), e);
                    }
                }
            }
        }
        return INSTANCE;
    }
}



