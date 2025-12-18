package com.finalprojectgroupae.immunization.data;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Manages immunization schedules based on WHO International Guidelines.
 * 
 * WHO Recommended Routine Immunizations for Children:
 * - Birth: BCG, Hepatitis B (birth dose), OPV-0
 * - 6 weeks: DTP-HepB-Hib-1, OPV-1, PCV-1, Rotavirus-1
 * - 10 weeks: DTP-HepB-Hib-2, OPV-2, PCV-2, Rotavirus-2
 * - 14 weeks: DTP-HepB-Hib-3, OPV-3, PCV-3, Rotavirus-3, IPV-1
 * - 9 months: Measles-1, Yellow Fever, Vitamin A
 * - 15-18 months: Measles-2, DTP booster
 * 
 * Reference: WHO Position Papers on Vaccines
 * https://www.who.int/teams/immunization-vaccines-and-biologicals/policies/position-papers
 */
public class ImmunizationScheduleManager {

    /**
     * Represents a scheduled vaccine dose
     */
    public static class ScheduledVaccine {
        public String vaccineCode;
        public String vaccineName;
        public String doseNumber;
        public int ageInWeeks;
        public int ageInMonths;
        public Date dueDate;
        public String status; // "due", "overdue", "completed", "upcoming"
        public String fhirImmunizationCode;
        public String description;

        public ScheduledVaccine(String code, String name, String dose, int weeks, int months, String fhirCode, String desc) {
            this.vaccineCode = code;
            this.vaccineName = name;
            this.doseNumber = dose;
            this.ageInWeeks = weeks;
            this.ageInMonths = months;
            this.fhirImmunizationCode = fhirCode;
            this.description = desc;
            this.status = "upcoming";
        }
    }

    /**
     * WHO Standard Immunization Schedule
     */
    private static final ScheduledVaccine[] WHO_SCHEDULE = {
        // Birth vaccines
        new ScheduledVaccine("BCG", "BCG (Tuberculosis)", "1", 0, 0, "19", "Bacillus Calmette-Guérin vaccine for tuberculosis"),
        new ScheduledVaccine("HEP-B-BD", "Hepatitis B (Birth Dose)", "0", 0, 0, "45", "Hepatitis B vaccine - birth dose within 24 hours"),
        new ScheduledVaccine("OPV-0", "Oral Polio Vaccine", "0", 0, 0, "02", "Oral Polio Vaccine - birth dose"),
        
        // 6 weeks vaccines
        new ScheduledVaccine("PENTA-1", "Pentavalent (DTP-HepB-Hib)", "1", 6, 1, "104", "DTP + Hepatitis B + Haemophilus influenzae type b - Dose 1"),
        new ScheduledVaccine("OPV-1", "Oral Polio Vaccine", "1", 6, 1, "02", "Oral Polio Vaccine - Dose 1"),
        new ScheduledVaccine("PCV-1", "Pneumococcal Conjugate", "1", 6, 1, "152", "Pneumococcal Conjugate Vaccine - Dose 1"),
        new ScheduledVaccine("ROTA-1", "Rotavirus", "1", 6, 1, "119", "Rotavirus Vaccine - Dose 1"),
        
        // 10 weeks vaccines
        new ScheduledVaccine("PENTA-2", "Pentavalent (DTP-HepB-Hib)", "2", 10, 2, "104", "DTP + Hepatitis B + Haemophilus influenzae type b - Dose 2"),
        new ScheduledVaccine("OPV-2", "Oral Polio Vaccine", "2", 10, 2, "02", "Oral Polio Vaccine - Dose 2"),
        new ScheduledVaccine("PCV-2", "Pneumococcal Conjugate", "2", 10, 2, "152", "Pneumococcal Conjugate Vaccine - Dose 2"),
        new ScheduledVaccine("ROTA-2", "Rotavirus", "2", 10, 2, "119", "Rotavirus Vaccine - Dose 2"),
        
        // 14 weeks vaccines
        new ScheduledVaccine("PENTA-3", "Pentavalent (DTP-HepB-Hib)", "3", 14, 3, "104", "DTP + Hepatitis B + Haemophilus influenzae type b - Dose 3"),
        new ScheduledVaccine("OPV-3", "Oral Polio Vaccine", "3", 14, 3, "02", "Oral Polio Vaccine - Dose 3"),
        new ScheduledVaccine("PCV-3", "Pneumococcal Conjugate", "3", 14, 3, "152", "Pneumococcal Conjugate Vaccine - Dose 3"),
        new ScheduledVaccine("ROTA-3", "Rotavirus", "3", 14, 3, "119", "Rotavirus Vaccine - Dose 3"),
        new ScheduledVaccine("IPV-1", "Inactivated Polio Vaccine", "1", 14, 3, "10", "Inactivated Polio Vaccine - Dose 1"),
        
        // 9 months vaccines
        new ScheduledVaccine("MCV-1", "Measles-Rubella", "1", 36, 9, "05", "Measles-Containing Vaccine - Dose 1"),
        new ScheduledVaccine("YF", "Yellow Fever", "1", 36, 9, "37", "Yellow Fever Vaccine (endemic areas)"),
        new ScheduledVaccine("VIT-A-1", "Vitamin A", "1", 36, 9, "998", "Vitamin A Supplementation - Dose 1"),
        
        // 15 months vaccines
        new ScheduledVaccine("MCV-2", "Measles-Rubella", "2", 60, 15, "05", "Measles-Containing Vaccine - Dose 2"),
        
        // 18 months vaccines
        new ScheduledVaccine("DTP-B", "DTP Booster", "4", 72, 18, "20", "Diphtheria-Tetanus-Pertussis Booster"),
        new ScheduledVaccine("VIT-A-2", "Vitamin A", "2", 72, 18, "998", "Vitamin A Supplementation - Dose 2")
    };

    /**
     * Generates a complete immunization schedule for a child based on birth date
     * @param birthDate The child's date of birth
     * @return List of scheduled vaccines with due dates
     */
    public static List<ScheduledVaccine> generateSchedule(Date birthDate) {
        List<ScheduledVaccine> schedule = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        Date today = cal.getTime();
        
        for (ScheduledVaccine template : WHO_SCHEDULE) {
            ScheduledVaccine vaccine = new ScheduledVaccine(
                template.vaccineCode,
                template.vaccineName,
                template.doseNumber,
                template.ageInWeeks,
                template.ageInMonths,
                template.fhirImmunizationCode,
                template.description
            );
            
            // Calculate due date based on birth date
            cal.setTime(birthDate);
            cal.add(Calendar.WEEK_OF_YEAR, template.ageInWeeks);
            vaccine.dueDate = cal.getTime();
            
            // Determine status
            if (vaccine.dueDate.before(today)) {
                // Check if more than 4 weeks overdue
                cal.setTime(vaccine.dueDate);
                cal.add(Calendar.WEEK_OF_YEAR, 4);
                if (cal.getTime().before(today)) {
                    vaccine.status = "overdue";
                } else {
                    vaccine.status = "due";
                }
            } else {
                // Check if due within next 2 weeks
                cal.setTime(today);
                cal.add(Calendar.WEEK_OF_YEAR, 2);
                if (vaccine.dueDate.before(cal.getTime())) {
                    vaccine.status = "due";
                } else {
                    vaccine.status = "upcoming";
                }
            }
            
            schedule.add(vaccine);
        }
        
        return schedule;
    }

    /**
     * Gets the next due vaccine for a child
     * @param birthDate The child's date of birth
     * @param completedVaccines List of vaccine codes already administered
     * @return The next vaccine that is due, or null if all completed
     */
    public static ScheduledVaccine getNextDueVaccine(Date birthDate, List<String> completedVaccines) {
        List<ScheduledVaccine> schedule = generateSchedule(birthDate);
        
        for (ScheduledVaccine vaccine : schedule) {
            String key = vaccine.vaccineCode + "-" + vaccine.doseNumber;
            if (!completedVaccines.contains(key) && 
                (vaccine.status.equals("due") || vaccine.status.equals("overdue"))) {
                return vaccine;
            }
        }
        
        // If no due/overdue, return next upcoming
        for (ScheduledVaccine vaccine : schedule) {
            String key = vaccine.vaccineCode + "-" + vaccine.doseNumber;
            if (!completedVaccines.contains(key)) {
                return vaccine;
            }
        }
        
        return null;
    }

    /**
     * Gets all pending vaccines (not yet administered)
     * @param birthDate The child's date of birth
     * @param completedVaccines List of vaccine codes already administered
     * @return List of pending vaccines
     */
    public static List<ScheduledVaccine> getPendingVaccines(Date birthDate, List<String> completedVaccines) {
        List<ScheduledVaccine> schedule = generateSchedule(birthDate);
        List<ScheduledVaccine> pending = new ArrayList<>();
        
        for (ScheduledVaccine vaccine : schedule) {
            String key = vaccine.vaccineCode + "-" + vaccine.doseNumber;
            if (!completedVaccines.contains(key)) {
                pending.add(vaccine);
            }
        }
        
        return pending;
    }

    /**
     * Gets overdue vaccines
     * @param birthDate The child's date of birth
     * @param completedVaccines List of vaccine codes already administered
     * @return List of overdue vaccines
     */
    public static List<ScheduledVaccine> getOverdueVaccines(Date birthDate, List<String> completedVaccines) {
        List<ScheduledVaccine> pending = getPendingVaccines(birthDate, completedVaccines);
        List<ScheduledVaccine> overdue = new ArrayList<>();
        
        for (ScheduledVaccine vaccine : pending) {
            if (vaccine.status.equals("overdue")) {
                overdue.add(vaccine);
            }
        }
        
        return overdue;
    }

    /**
     * Calculate immunization completion percentage
     * @param birthDate The child's date of birth
     * @param completedVaccines List of vaccine codes already administered
     * @return Percentage of completed vaccines (0-100)
     */
    public static int getCompletionPercentage(Date birthDate, List<String> completedVaccines) {
        // Only count vaccines that are due based on age
        List<ScheduledVaccine> schedule = generateSchedule(birthDate);
        int dueCount = 0;
        int completedCount = 0;
        
        for (ScheduledVaccine vaccine : schedule) {
            if (!vaccine.status.equals("upcoming")) {
                dueCount++;
                String key = vaccine.vaccineCode + "-" + vaccine.doseNumber;
                if (completedVaccines.contains(key)) {
                    completedCount++;
                }
            }
        }
        
        if (dueCount == 0) return 100;
        return (completedCount * 100) / dueCount;
    }

    /**
     * Get immunization status description
     * @param birthDate The child's date of birth
     * @param completedVaccines List of vaccine codes already administered
     * @return Human-readable status
     */
    public static String getImmunizationStatus(Date birthDate, List<String> completedVaccines) {
        List<ScheduledVaccine> overdue = getOverdueVaccines(birthDate, completedVaccines);
        int percentage = getCompletionPercentage(birthDate, completedVaccines);
        
        if (percentage == 100) {
            return "Up to date";
        } else if (!overdue.isEmpty()) {
            return overdue.size() + " vaccine(s) overdue";
        } else {
            return "On schedule (" + percentage + "% complete)";
        }
    }

    /**
     * Get age-appropriate vaccines for a visit
     * @param birthDate The child's date of birth
     * @param completedVaccines List of vaccine codes already administered
     * @return List of vaccines to administer at this visit
     */
    public static List<ScheduledVaccine> getVaccinesForVisit(Date birthDate, List<String> completedVaccines) {
        List<ScheduledVaccine> pending = getPendingVaccines(birthDate, completedVaccines);
        List<ScheduledVaccine> forVisit = new ArrayList<>();
        
        // Get all due and overdue vaccines
        for (ScheduledVaccine vaccine : pending) {
            if (vaccine.status.equals("due") || vaccine.status.equals("overdue")) {
                forVisit.add(vaccine);
            }
        }
        
        return forVisit;
    }

    /**
     * Get the standard WHO schedule (for reference display)
     * @return Array of all scheduled vaccines
     */
    public static ScheduledVaccine[] getWHOSchedule() {
        return WHO_SCHEDULE;
    }
}

