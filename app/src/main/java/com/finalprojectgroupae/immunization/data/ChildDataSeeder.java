package com.finalprojectgroupae.immunization.data;

import android.content.Context;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.ChildDao;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;

import java.util.UUID;

/**
 * Seeds children data for each parent/guardian.
 * Each parent has exactly one child linked to them.
 */
public class ChildDataSeeder {

    /**
     * Child data structure for seeding
     */
    private static class ChildSeed {
        final String childName;
        final String parentUsername; // guardianId
        final String parentName; // caregiver
        final String village;
        final String dueVaccine;
        final String dueDate;
        final String status;
        final int months;
        final boolean isImmunized;
        final String nextImmunizationDate;

        ChildSeed(String childName, String parentUsername, String parentName, String village,
                  String dueVaccine, String dueDate, String status, int months, 
                  boolean isImmunized, String nextImmunizationDate) {
            this.childName = childName;
            this.parentUsername = parentUsername;
            this.parentName = parentName;
            this.village = village;
            this.dueVaccine = dueVaccine;
            this.dueDate = dueDate;
            this.status = status;
            this.months = months;
            this.isImmunized = isImmunized;
            this.nextImmunizationDate = nextImmunizationDate;
        }
    }

    // Each parent has one child
    private static final ChildSeed[] DEFAULT_CHILDREN = new ChildSeed[]{
        // cyubahiro (parent) -> Cyubahiro Eddy Prince (child)
        new ChildSeed("Cyubahiro Eddy Prince", "cyubahiro", "Parent - Cyubahiro Eddy", 
                "Kigali", "Penta-2", "2025-01-15", "due", 4, false, "2025-01-15"),
        
        // ruthgwiza (parent) -> Gwiza Ruth (child)
        new ChildSeed("Gwiza Ruth", "ruthgwiza", "Parent - Ruth Gwiza", 
                "Gasabo", "BCG", "2025-01-10", "due", 2, false, "2025-01-10"),
        
        // nzizabenjamin (parent) -> Nziza Benjamin Jr (child)
        new ChildSeed("Nziza Benjamin Jr", "nzizabenjamin", "Parent - Nziza Benjamin", 
                "Nyarugenge", "Measles", "2025-02-01", "pending", 9, false, "2025-02-01"),
        
        // barakajohnson (parent) -> Baraka Joy (child)
        new ChildSeed("Baraka Joy", "barakajohnson", "Parent - Baraka Johnson", 
                "Kicukiro", "Penta-3", "2025-01-20", "due", 5, false, "2025-01-20"),
        
        // tonkubadecon (parent) -> Tonkuba Grace (child)
        new ChildSeed("Tonkuba Grace", "tonkubadecon", "Parent - Tonkuba Decon", 
                "Gasabo", "Polio-2", "2025-01-25", "pending", 3, false, "2025-01-25"),
        
        // maniratheoneste (parent) -> Manira Peace (child)
        new ChildSeed("Manira Peace", "maniratheoneste", "Parent - Manira Theoneste", 
                "Nyarugenge", "Rotavirus", "2024-12-30", "overdue", 6, false, "2024-12-30"),
        
        // kiddavinah (parent) -> Kidda Hope (child)
        new ChildSeed("Kidda Hope", "kiddavinah", "Parent - Kidda Vinah", 
                "Kigali", "PCV-1", "2025-01-18", "due", 3, false, "2025-01-18"),
        
        // munezeroeugene (parent) -> Munezero Faith (child)
        new ChildSeed("Munezero Faith", "munezeroeugene", "Parent - Munezero Eugene", 
                "Kicukiro", "Penta-1", "2025-01-12", "due", 2, false, "2025-01-12"),
        
        // sergedukuziyaremye (parent) -> Serge David (child)
        new ChildSeed("Serge David", "sergedukuziyaremye", "Parent - Serge Dukuziyaremye", 
                "Gasabo", "Measles", "2025-02-10", "pending", 12, true, null),
        
        // ineza74 (parent) -> Ineza Blessing (child)
        new ChildSeed("Ineza Blessing", "ineza74", "Parent - Ineza", 
                "Nyarugenge", "Penta-2", "2025-01-08", "due", 4, false, "2025-01-08"),
        
        // testparent (parent) -> Test Child (child)
        new ChildSeed("Test Child", "testparent", "Test Parent", 
                "Test Village", "Penta-1", "2025-01-05", "due", 2, false, "2025-01-05")
    };

    /**
     * Seeds children data into the database.
     * Each parent gets exactly one child.
     */
    public static void seedChildren(Context context) {
        new Thread(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(context);
                ChildDao childDao = database.childDao();
                
                for (ChildSeed seed : DEFAULT_CHILDREN) {
                    try {
                        // Check if child already exists for this parent
                        ChildEntity existing = childDao.getChildByGuardianId(seed.parentUsername);
                        if (existing == null) {
                            // Create new child
                            ChildEntity child = new ChildEntity(
                                UUID.randomUUID().toString(),
                                seed.childName,
                                seed.parentName,
                                seed.village
                            );
                            child.guardianId = seed.parentUsername;
                            child.dueVaccine = seed.dueVaccine;
                            child.dueDate = seed.dueDate;
                            child.status = seed.status;
                            child.months = seed.months;
                            child.isImmunized = seed.isImmunized;
                            child.nextImmunizationDate = seed.nextImmunizationDate;
                            child.statusColorRes = getStatusColor(seed.status);
                            
                            childDao.insertChild(child);
                            android.util.Log.d("ChildDataSeeder", "Seeded child: " + seed.childName + " for parent: " + seed.parentUsername);
                        } else {
                            android.util.Log.d("ChildDataSeeder", "Child already exists for parent: " + seed.parentUsername);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("ChildDataSeeder", "Error seeding child: " + seed.childName, e);
                    }
                }
                android.util.Log.d("ChildDataSeeder", "Finished seeding children");
            } catch (Exception e) {
                android.util.Log.e("ChildDataSeeder", "Error in seedChildren", e);
            }
        }).start();
    }

    private static int getStatusColor(String status) {
        if (status == null) return R.color.colorPrimary;
        switch (status.toLowerCase()) {
            case "due":
                return R.color.colorWarning;
            case "overdue":
                return R.color.colorError;
            case "immunized":
            case "completed":
                return R.color.colorSuccess;
            default:
                return R.color.colorPrimary;
        }
    }
}

