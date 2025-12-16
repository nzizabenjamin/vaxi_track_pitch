package com.finalprojectgroupae.immunization.data.util;

import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class to initialize predefined vaccine data
 */
public class VaccineDataInitializer {
    
    /**
     * Initializes vaccine definitions (BCG, Penta, Polio, MMR, etc.)
     */
    public static List<VaccineDefinition> initializeVaccineDefinitions() {
        List<VaccineDefinition> definitions = new ArrayList<>();
        
        definitions.add(VaccineDefinition.createVaccine(
            "vaccine-bcg-001",
            "BCG",
            "19",
            "Bacillus Calmette-Guérin vaccine",
            "Various"
        ));
        
        definitions.add(VaccineDefinition.createVaccine(
            "vaccine-penta-001",
            "Penta",
            "110",
            "Pentavalent vaccine (DTP-HepB-Hib)",
            "Various"
        ));
        
        definitions.add(VaccineDefinition.createVaccine(
            "vaccine-polio-001",
            "Polio",
            "02",
            "Oral Polio Vaccine",
            "Various"
        ));
        
        definitions.add(VaccineDefinition.createVaccine(
            "vaccine-mmr-001",
            "MMR",
            "03",
            "Measles, Mumps, Rubella vaccine",
            "Various"
        ));
        
        return definitions;
    }
    
    /**
     * Initializes vaccine dose templates
     */
    public static List<VaccineDose> initializeVaccineDoses() {
        List<VaccineDose> doses = new ArrayList<>();
        
        // BCG - at birth
        doses.add(VaccineDose.defineDose(
            "dose-bcg-1",
            "vaccine-bcg-001",
            1,
            0, // At birth
            0,
            Arrays.asList(7, 3, 1), // Reminders 7, 3, 1 days before
            true
        ));
        
        // Penta-1 - 2 months
        doses.add(VaccineDose.defineDose(
            "dose-penta-1",
            "vaccine-penta-001",
            1,
            2,
            0,
            Arrays.asList(7, 3, 1),
            true
        ));
        
        // Penta-2 - 4 months
        doses.add(VaccineDose.defineDose(
            "dose-penta-2",
            "vaccine-penta-001",
            2,
            4,
            28, // Minimum 28 days after Penta-1
            Arrays.asList(7, 3, 1),
            true
        ));
        
        // Penta-3 - 6 months
        doses.add(VaccineDose.defineDose(
            "dose-penta-3",
            "vaccine-penta-001",
            3,
            6,
            28, // Minimum 28 days after Penta-2
            Arrays.asList(7, 3, 1),
            true
        ));
        
        // Polio-1 - 2 months
        doses.add(VaccineDose.defineDose(
            "dose-polio-1",
            "vaccine-polio-001",
            1,
            2,
            0,
            Arrays.asList(7, 3, 1),
            true
        ));
        
        // Polio-2 - 4 months
        doses.add(VaccineDose.defineDose(
            "dose-polio-2",
            "vaccine-polio-001",
            2,
            4,
            28,
            Arrays.asList(7, 3, 1),
            true
        ));
        
        // Polio-3 - 6 months
        doses.add(VaccineDose.defineDose(
            "dose-polio-3",
            "vaccine-polio-001",
            3,
            6,
            28,
            Arrays.asList(7, 3, 1),
            true
        ));
        
        // MMR-1 - 9 months
        doses.add(VaccineDose.defineDose(
            "dose-mmr-1",
            "vaccine-mmr-001",
            1,
            9,
            0,
            Arrays.asList(14, 7, 3, 1),
            true
        ));
        
        return doses;
    }
}

