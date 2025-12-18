package com.finalprojectgroupae.immunization.data;

import android.content.Context;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.ChildDao;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

/**
 * Seeds children data for each parent/guardian.
 * Each parent has exactly one child linked to them.
 * 
 * NOTE: No prerecorded vaccines - all children start with pending immunizations
 * based on their age and WHO schedule.
 */
public class ChildDataSeeder {

    /**
     * Child data structure for seeding
     * No prerecorded vaccines - immunizations are calculated based on birth date
     */
    private static class ChildSeed {
        final String childName;
        final String parentUsername; // guardianId
        final String parentName; // caregiver
        final String village;
        final int ageInMonths;
        final String birthDate; // Format: yyyy-MM-dd

        ChildSeed(String childName, String parentUsername, String parentName, String village, int ageInMonths) {
            this.childName = childName;
            this.parentUsername = parentUsername;
            this.parentName = parentName;
            this.village = village;
            this.ageInMonths = ageInMonths;
            
            // Calculate birth date from age
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -ageInMonths);
            this.birthDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
        }
    }

    // Each parent has one child - NO prerecorded vaccines
    private static final ChildSeed[] DEFAULT_CHILDREN = new ChildSeed[]{
        // cyubahiro (parent) -> Cyubahiro Eddy Prince (child) - 4 months old
        new ChildSeed("Cyubahiro Eddy Prince", "cyubahiro", "Parent - Cyubahiro Eddy", "Kigali", 4),
        
        // ruthgwiza (parent) -> Gwiza Ruth (child) - 2 months old
        new ChildSeed("Gwiza Ruth", "ruthgwiza", "Parent - Ruth Gwiza", "Gasabo", 2),
        
        // nzizabenjamin (parent) -> Nziza Benjamin Jr (child) - 9 months old
        new ChildSeed("Nziza Benjamin Jr", "nzizabenjamin", "Parent - Nziza Benjamin", "Nyarugenge", 9),
        
        // barakajohnson (parent) -> Baraka Joy (child) - 5 months old
        new ChildSeed("Baraka Joy", "barakajohnson", "Parent - Baraka Johnson", "Kicukiro", 5),
        
        // tonkubadecon (parent) -> Tonkuba Grace (child) - 3 months old
        new ChildSeed("Tonkuba Grace", "tonkubadecon", "Parent - Tonkuba Decon", "Gasabo", 3),
        
        // maniratheoneste (parent) -> Manira Peace (child) - 6 months old
        new ChildSeed("Manira Peace", "maniratheoneste", "Parent - Manira Theoneste", "Nyarugenge", 6),
        
        // kiddavinah (parent) -> Kidda Hope (child) - 3 months old
        new ChildSeed("Kidda Hope", "kiddavinah", "Parent - Kidda Vinah", "Kigali", 3),
        
        // munezeroeugene (parent) -> Munezero Faith (child) - 2 months old
        new ChildSeed("Munezero Faith", "munezeroeugene", "Parent - Munezero Eugene", "Kicukiro", 2),
        
        // sergedukuziyaremye (parent) -> Serge David (child) - 12 months old
        new ChildSeed("Serge David", "sergedukuziyaremye", "Parent - Serge Dukuziyaremye", "Gasabo", 12),
        
        // ineza74 (parent) -> Ineza Blessing (child) - 4 months old
        new ChildSeed("Ineza Blessing", "ineza74", "Parent - Ineza", "Nyarugenge", 4),
        
        // testparent (parent) -> Test Child (child) - 2 months old
        new ChildSeed("Test Child", "testparent", "Test Parent", "Test Village", 2)
    };

    /**
     * Seeds children data into the database.
     * Each parent gets exactly one child.
     * No prerecorded vaccines - immunization status is calculated from WHO schedule.
     */
    public static void seedChildren(Context context) {
        new Thread(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(context);
                ChildDao childDao = database.childDao();
                
                long currentTime = System.currentTimeMillis();
                int index = 0;
                
                for (ChildSeed seed : DEFAULT_CHILDREN) {
                    try {
                        // Check if child already exists for this parent
                        ChildEntity existing = childDao.getChildByGuardianId(seed.parentUsername);
                        if (existing == null) {
                            // Create new child with NO prerecorded vaccines
                            ChildEntity child = new ChildEntity(
                                UUID.randomUUID().toString(),
                                seed.childName,
                                seed.parentName,
                                seed.village
                            );
                            child.guardianId = seed.parentUsername;
                            child.birthDate = seed.birthDate;
                            child.months = seed.ageInMonths;
                            
                            // Calculate next due vaccine based on WHO schedule (no prerecorded vaccines)
                            child.dueVaccine = calculateNextDueVaccine(seed.ageInMonths);
                            child.dueDate = calculateNextDueDate(seed.ageInMonths);
                            child.status = "pending"; // All start as pending
                            child.isImmunized = false; // No prerecorded immunizations
                            child.nextImmunizationDate = child.dueDate;
                            child.statusColorRes = R.color.colorWarning;
                            
                            // Set createdAt with slight offset to maintain order (newest first)
                            child.createdAt = currentTime - (index * 1000L);
                            
                            childDao.insertChild(child);
                            android.util.Log.d("ChildDataSeeder", "Seeded child: " + seed.childName + 
                                " for parent: " + seed.parentUsername + " (no prerecorded vaccines)");
                        } else {
                            android.util.Log.d("ChildDataSeeder", "Child already exists for parent: " + seed.parentUsername);
                        }
                        index++;
                    } catch (Exception e) {
                        android.util.Log.e("ChildDataSeeder", "Error seeding child: " + seed.childName, e);
                    }
                }
                android.util.Log.d("ChildDataSeeder", "Finished seeding children (no prerecorded vaccines)");
            } catch (Exception e) {
                android.util.Log.e("ChildDataSeeder", "Error in seedChildren", e);
            }
        }).start();
    }

    /**
     * Calculates the next due vaccine based on child's age using WHO schedule.
     * No prerecorded vaccines - just calculates what's next.
     */
    private static String calculateNextDueVaccine(int ageInMonths) {
        // WHO Schedule (approximate age ranges)
        if (ageInMonths < 1) {
            return "BCG, HepB-BD, OPV-0";
        } else if (ageInMonths < 2) {
            return "Penta-1, OPV-1, PCV-1, Rota-1";
        } else if (ageInMonths < 3) {
            return "Penta-2, OPV-2, PCV-2, Rota-2";
        } else if (ageInMonths < 4) {
            return "Penta-3, OPV-3, PCV-3, Rota-3, IPV";
        } else if (ageInMonths < 9) {
            return "Measles-1, Yellow Fever";
        } else if (ageInMonths < 15) {
            return "Measles-2";
        } else if (ageInMonths < 18) {
            return "DTP Booster";
        } else {
            return "Completed basic schedule";
        }
    }

    /**
     * Calculates the next due date based on child's age.
     */
    private static String calculateNextDueDate(int ageInMonths) {
        Calendar cal = Calendar.getInstance();
        
        // Calculate when the next vaccine is due
        int weeksToAdd = 0;
        if (ageInMonths < 1) {
            weeksToAdd = 0; // Birth vaccines due now
        } else if (ageInMonths < 2) {
            weeksToAdd = 2; // 6 weeks vaccines
        } else if (ageInMonths < 3) {
            weeksToAdd = 2; // 10 weeks vaccines
        } else if (ageInMonths < 4) {
            weeksToAdd = 2; // 14 weeks vaccines
        } else if (ageInMonths < 9) {
            weeksToAdd = (9 - ageInMonths) * 4; // 9 months vaccines
        } else if (ageInMonths < 15) {
            weeksToAdd = (15 - ageInMonths) * 4; // 15 months vaccines
        } else {
            weeksToAdd = 4; // Boosters
        }
        
        cal.add(Calendar.WEEK_OF_YEAR, weeksToAdd);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
    }
}
