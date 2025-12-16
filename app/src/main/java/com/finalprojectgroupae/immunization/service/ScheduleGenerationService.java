package com.finalprojectgroupae.immunization.service;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity;
import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.repository.AppointmentRepository;
import com.finalprojectgroupae.immunization.data.repository.CarePlanRepository;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ImmunizationRepository;

import java.util.Calendar;
import java.util.List;

/**
 * Service for generating vaccination schedules based on patient history and protocols.
 * Implements the "Schedule Generation" process from the DFD.
 */
public class ScheduleGenerationService {

    private final Context context;
    private final ChildRepository childRepository;
    private final ImmunizationRepository immunizationRepository;
    private final CarePlanRepository carePlanRepository;
    private final AppointmentRepository appointmentRepository;

    public ScheduleGenerationService(Context context) {
        this.context = context;
        this.childRepository = new ChildRepository(context);
        this.immunizationRepository = new ImmunizationRepository(context);
        this.carePlanRepository = new CarePlanRepository(context);
        this.appointmentRepository = new AppointmentRepository(context);
    }

    /**
     * Generates vaccination schedule for a specific child based on their age and immunization history.
     * This implements the "Schedule Generation" process from the DFD.
     */
    public void generateScheduleForChild(String childId) {
        childRepository.getChildById(childId, new ChildRepository.RepositoryCallback<ChildEntity>() {
            @Override
            public void onSuccess(ChildEntity child) {
                // Get immunization history
                immunizationRepository.getImmunizationsByChildId(childId, 
                    new ImmunizationRepository.RepositoryCallback<List<ImmunizationEntity>>() {
                    @Override
                    public void onSuccess(List<ImmunizationEntity> immunizations) {
                        // Determine next due vaccine based on age and history
                        String nextVaccine = determineNextVaccine(child, immunizations);
                        long nextDueDate = calculateNextDueDate(child, immunizations);
                        
                        // Create or update care plan
                        createOrUpdateCarePlan(childId, nextVaccine, nextDueDate);
                        
                        // Create appointment if needed
                        if (nextVaccine != null) {
                            createAppointment(childId, child, nextVaccine, nextDueDate);
                        }
                    }

                    @Override
                    public void onError(Exception error) {
                        // Handle error
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                // Handle error
            }
        });
    }

    /**
     * Generates schedules for all children.
     */
    public void generateSchedulesForAllChildren() {
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> children) {
                for (ChildEntity child : children) {
                    generateScheduleForChild(child.id);
                }
            }

            @Override
            public void onError(Exception error) {
                // Handle error
            }
        });
    }

    private String determineNextVaccine(ChildEntity child, List<ImmunizationEntity> immunizations) {
        // Simplified logic - in production, this would use WHO EPI guidelines
        int ageInMonths = child.months;
        
        // Check which vaccines have been given
        boolean hasBCG = false;
        boolean hasOPV0 = false;
        boolean hasPenta1 = false;
        boolean hasPenta2 = false;
        boolean hasPenta3 = false;
        boolean hasMeasles1 = false;
        
        for (ImmunizationEntity immunization : immunizations) {
            String vaccine = immunization.vaccineName;
            if (vaccine != null) {
                if (vaccine.contains("BCG")) hasBCG = true;
                if (vaccine.contains("OPV-0")) hasOPV0 = true;
                if (vaccine.contains("Penta-1")) hasPenta1 = true;
                if (vaccine.contains("Penta-2")) hasPenta2 = true;
                if (vaccine.contains("Penta-3")) hasPenta3 = true;
                if (vaccine.contains("Measles-1")) hasMeasles1 = true;
            }
        }
        
        // Determine next vaccine based on age and history
        if (ageInMonths < 1 && !hasBCG) {
            return "BCG";
        } else if (ageInMonths < 2 && !hasOPV0) {
            return "OPV-0";
        } else if (ageInMonths >= 2 && ageInMonths < 4 && !hasPenta1) {
            return "Penta-1";
        } else if (ageInMonths >= 4 && ageInMonths < 6 && !hasPenta2) {
            return "Penta-2";
        } else if (ageInMonths >= 6 && ageInMonths < 9 && !hasPenta3) {
            return "Penta-3";
        } else if (ageInMonths >= 9 && ageInMonths < 15 && !hasMeasles1) {
            return "Measles-1";
        }
        
        return null; // All vaccines up to date
    }

    private long calculateNextDueDate(ChildEntity child, List<ImmunizationEntity> immunizations) {
        Calendar calendar = Calendar.getInstance();
        
        // Calculate based on child's age and last immunization
        if (!immunizations.isEmpty()) {
            ImmunizationEntity lastImmunization = immunizations.get(immunizations.size() - 1);
            calendar.setTimeInMillis(lastImmunization.administeredOn);
            calendar.add(Calendar.DAY_OF_MONTH, 28); // 4 weeks after last immunization
        } else {
            // First immunization - due immediately
            calendar.add(Calendar.DAY_OF_MONTH, 7); // Schedule for next week
        }
        
        return calendar.getTimeInMillis();
    }

    private void createOrUpdateCarePlan(String childId, String nextVaccine, long nextDueDate) {
        carePlanRepository.getCarePlanByPatientId(childId, new CarePlanRepository.RepositoryCallback<CarePlanEntity>() {
            @Override
            public void onSuccess(CarePlanEntity existing) {
                if (existing != null) {
                    // Update existing care plan
                    existing.nextDueVaccine = nextVaccine;
                    existing.nextDueDate = nextDueDate;
                    existing.updatedAt = System.currentTimeMillis();
                    carePlanRepository.updateCarePlan(existing, null);
                } else {
                    // Create new care plan
                    CarePlanEntity carePlan = new CarePlanEntity();
                    carePlan.patientId = childId;
                    carePlan.status = "active";
                    carePlan.nextDueVaccine = nextVaccine;
                    carePlan.nextDueDate = nextDueDate;
                    carePlan.planDefinitionId = "immunization-plan-v1";
                    carePlanRepository.insertCarePlan(carePlan, null);
                }
            }

            @Override
            public void onError(Exception error) {
                // Create new care plan
                CarePlanEntity carePlan = new CarePlanEntity();
                carePlan.patientId = childId;
                carePlan.status = "active";
                carePlan.nextDueVaccine = nextVaccine;
                carePlan.nextDueDate = nextDueDate;
                carePlan.planDefinitionId = "immunization-plan-v1";
                carePlanRepository.insertCarePlan(carePlan, null);
            }
        });
    }

    private void createAppointment(String childId, ChildEntity child, String nextVaccine, long nextDueDate) {
        AppointmentEntity appointment = new AppointmentEntity();
        appointment.childId = childId;
        appointment.title = "Vaccination: " + nextVaccine;
        appointment.location = child.village != null ? child.village : "Health Center";
        appointment.dateTime = nextDueDate;
        appointment.mode = "Outreach team";
        appointment.status = "scheduled";
        
        appointmentRepository.insertAppointment(appointment, null);
    }
}

