package com.finalprojectgroupae.immunization.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.finalprojectgroupae.immunization.data.local.dao.AppointmentDao;
import com.finalprojectgroupae.immunization.data.local.dao.CarePlanDao;
import com.finalprojectgroupae.immunization.data.local.dao.ImmunizationDao;
import com.finalprojectgroupae.immunization.data.local.dao.NotificationDao;
import com.finalprojectgroupae.immunization.data.local.dao.PatientDao;
import com.finalprojectgroupae.immunization.data.local.dao.ScheduledDoseDao;
import com.finalprojectgroupae.immunization.data.local.dao.VaccineDefinitionDao;
import com.finalprojectgroupae.immunization.data.local.dao.VaccineDoseDao;
import com.finalprojectgroupae.immunization.data.local.entity.AppointmentEntity;
import com.finalprojectgroupae.immunization.data.local.entity.CarePlanEntity;
import com.finalprojectgroupae.immunization.data.local.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.local.entity.NotificationEntity;
import com.finalprojectgroupae.immunization.data.local.entity.PatientEntity;
import com.finalprojectgroupae.immunization.data.local.entity.ScheduledDoseEntity;
import com.finalprojectgroupae.immunization.data.local.entity.VaccineDefinitionEntity;
import com.finalprojectgroupae.immunization.data.local.entity.VaccineDoseEntity;

/**
 * Room Database for VaxiTrack
 * Manages all local data storage
 */
@Database(
    entities = {
        PatientEntity.class,
        VaccineDefinitionEntity.class,
        VaccineDoseEntity.class,
        CarePlanEntity.class,
        ScheduledDoseEntity.class,
        ImmunizationEntity.class,
        AppointmentEntity.class,
        NotificationEntity.class
    },
    version = 1,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract PatientDao patientDao();
    public abstract VaccineDefinitionDao vaccineDefinitionDao();
    public abstract VaccineDoseDao vaccineDoseDao();
    public abstract CarePlanDao carePlanDao();
    public abstract ScheduledDoseDao scheduledDoseDao();
    public abstract ImmunizationDao immunizationDao();
    public abstract AppointmentDao appointmentDao();
    public abstract NotificationDao notificationDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "vaxitrack_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

