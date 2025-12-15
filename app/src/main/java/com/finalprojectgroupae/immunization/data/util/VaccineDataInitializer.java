package com.finalprojectgroupae.immunization.data.util;

import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class to initialize vaccine definitions and doses
 * Provides sample data based on common immunization schedules
 * Example: Penta (5-in-1) vaccine schedule from class diagram
 */
public class VaccineDataInitializer {

    /**
     * Initializes common vaccine definitions
     * @return List of vaccine definitions
     */
    public static List<VaccineDefinition> initializeVaccineDefinitions() {
        List<VaccineDefinition> definitions = new ArrayList<>();

        // BCG Vaccine
        definitions.add(VaccineDefinition.createVaccine(
            "VAC_BCG_001",
            "BCG",
            "19", // CVX code
            "Bacillus Calmette-Guérin vaccine for tuberculosis",
            "Various manufacturers"
        ));

        // Penta (5-in-1) Vaccine
        definitions.add(VaccineDefinition.createVaccine(
            "VAC_PENTA_001",
            "Penta (5-in-1)",
            "107", // CVX code
            "Diphtheria, Tetanus, Pertussis, Hepatitis B, and Hib vaccine",
            "Various manufacturers"
        ));

        // Polio Vaccine
        definitions.add(VaccineDefinition.createVaccine(
            "VAC_POLIO_001",
            "Polio",
            "10", // CVX code
            "Inactivated Poliovirus vaccine",
            "Various manufacturers"
        ));

        // MMR Vaccine
        definitions.add(VaccineDefinition.createVaccine(
            "VAC_MMR_001",
            "MMR",
            "03", // CVX code
            "Measles, Mumps, and Rubella vaccine",
            "Various manufacturers"
        ));

        return definitions;
    }

    /**
     * Initializes vaccine doses based on common immunization schedules
     * Example: Penta schedule from class diagram:
     * - Dose 1: Age 6 weeks (42 days)
     * - Dose 2: Age 10 weeks (70 days, min 28 days after Dose 1)
     * - Dose 3: Age 14 weeks (98 days, min 28 days after Dose 2)
     * Reminders: 7, 3, 1 days before each dose
     * 
     * @return List of vaccine doses
     */
    public static List<VaccineDose> initializeVaccineDoses() {
        List<VaccineDose> doses = new ArrayList<>();

        // BCG - Single dose at birth
        doses.add(VaccineDose.defineDose(
            "DOSE_BCG_001",
            "VAC_BCG_001",
            1,
            0, // At birth
            0,
            Arrays.asList(7, 3, 1), // Reminders 7, 3, 1 days before
            true
        ));

        // Penta Dose 1 - Age 6 weeks (1.5 months)
        doses.add(VaccineDose.defineDose(
            "DOSE_PENTA_001",
            "VAC_PENTA_001",
            1,
            1, // ~1.5 months (6 weeks)
            0,
            Arrays.asList(7, 3, 1),
            true
        ));

        // Penta Dose 2 - Age 10 weeks (2.5 months), min 28 days after Dose 1
        doses.add(VaccineDose.defineDose(
            "DOSE_PENTA_002",
            "VAC_PENTA_001",
            2,
            2, // ~2.5 months (10 weeks)
            28, // Minimum 28 days after Dose 1
            Arrays.asList(7, 3, 1),
            true
        ));

        // Penta Dose 3 - Age 14 weeks (3.5 months), min 28 days after Dose 2
        doses.add(VaccineDose.defineDose(
            "DOSE_PENTA_003",
            "VAC_PENTA_001",
            3,
            3, // ~3.5 months (14 weeks)
            28, // Minimum 28 days after Dose 2
            Arrays.asList(7, 3, 1),
            true
        ));

        // Polio Dose 1 - Age 6 weeks
        doses.add(VaccineDose.defineDose(
            "DOSE_POLIO_001",
            "VAC_POLIO_001",
            1,
            1,
            0,
            Arrays.asList(7, 3, 1),
            true
        ));

        // Polio Dose 2 - Age 10 weeks
        doses.add(VaccineDose.defineDose(
            "DOSE_POLIO_002",
            "VAC_POLIO_001",
            2,
            2,
            28,
            Arrays.asList(7, 3, 1),
            true
        ));

        // Polio Dose 3 - Age 14 weeks
        doses.add(VaccineDose.defineDose(
            "DOSE_POLIO_003",
            "VAC_POLIO_001",
            3,
            3,
            28,
            Arrays.asList(7, 3, 1),
            true
        ));

        // MMR Dose 1 - Age 9 months
        doses.add(VaccineDose.defineDose(
            "DOSE_MMR_001",
            "VAC_MMR_001",
            1,
            9,
            0,
            Arrays.asList(7, 3, 1),
            true
        ));

        // MMR Dose 2 - Age 15 months
        doses.add(VaccineDose.defineDose(
            "DOSE_MMR_002",
            "VAC_MMR_001",
            2,
            15,
            0,
            Arrays.asList(7, 3, 1),
            true
        ));

        return doses;
    }

    /**
     * Gets vaccine doses for a specific vaccine definition
     */
    public static List<VaccineDose> getDosesForVaccine(String vaccineDefId, List<VaccineDose> allDoses) {
        List<VaccineDose> filtered = new ArrayList<>();
        for (VaccineDose dose : allDoses) {
            if (dose.getVaccineDefId().equals(vaccineDefId)) {
                filtered.add(dose);
            }
        }
        return filtered;
    }
}

