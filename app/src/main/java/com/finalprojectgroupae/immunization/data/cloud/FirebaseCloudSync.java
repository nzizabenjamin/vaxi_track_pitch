package com.finalprojectgroupae.immunization.data.cloud;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Firebase Cloud Sync Service
 * 
 * Syncs local Room database with Firebase Firestore for real-time cloud storage.
 * This ensures all users have access to the same up-to-date information.
 * 
 * Collections:
 * - users: User accounts
 * - children: Registered children
 * - immunizations: Immunization records
 * - reminders: Communications/notifications
 * - care_plans: Care plans
 */
public class FirebaseCloudSync {

    private static final String TAG = "FirebaseCloudSync";
    
    // Collection names
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_CHILDREN = "children";
    public static final String COLLECTION_IMMUNIZATIONS = "immunizations";
    public static final String COLLECTION_REMINDERS = "reminders";
    public static final String COLLECTION_CARE_PLANS = "care_plans";

    private static FirebaseCloudSync instance;
    private FirebaseFirestore firestore;
    private final Context context;
    private boolean isEnabled = true;

    public interface SyncCallback<T> {
        void onSuccess(T result);
        void onError(Exception e);
    }

    private FirebaseCloudSync(Context context) {
        this.context = context.getApplicationContext();
        
        try {
            // Try to initialize Firebase
            this.firestore = FirebaseFirestore.getInstance();
            Log.d(TAG, "Firebase Cloud Sync initialized successfully");
        } catch (IllegalStateException e) {
            // Firebase not initialized - google-services.json missing or invalid
            Log.w(TAG, "Firebase not configured. Cloud sync will be disabled.");
            Log.w(TAG, "To enable: Download google-services.json from Firebase Console (see SETUP_GUIDE.md)");
            this.isEnabled = false;
            this.firestore = null;
        } catch (Exception e) {
            Log.e(TAG, "Firebase initialization error. Cloud sync disabled.", e);
            this.isEnabled = false;
            this.firestore = null;
        }
    }

    public static synchronized FirebaseCloudSync getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseCloudSync(context);
        }
        return instance;
    }

    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
    }

    public boolean isEnabled() {
        return isEnabled && firestore != null;
    }

    /**
     * Check if Firebase is properly configured
     */
    public boolean isFirebaseConfigured() {
        return firestore != null;
    }

    // ==================== USER SYNC ====================

    /**
     * Sync a user to Firebase
     */
    public void syncUser(UserEntity user, SyncCallback<Void> callback) {
        if (!isEnabled || user == null || firestore == null) {
            if (callback != null) {
                if (firestore == null) {
                    callback.onError(new Exception("Firebase not configured. Please set up google-services.json"));
                } else {
                    callback.onSuccess(null);
                }
            }
            return;
        }

        Map<String, Object> userData = new HashMap<>();
        userData.put("username", user.username);
        userData.put("name", user.name);
        userData.put("role", user.role);
        userData.put("createdAt", user.createdAt);
        userData.put("lastLoginAt", user.lastLoginAt);
        // Note: Password is NOT synced for security

        firestore.collection(COLLECTION_USERS)
            .document(user.username)
            .set(userData, SetOptions.merge())
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "User synced: " + user.username);
                if (callback != null) callback.onSuccess(null);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to sync user: " + user.username, e);
                if (callback != null) callback.onError(e);
            });
    }

    /**
     * Fetch all users from Firebase
     */
    public void fetchAllUsers(SyncCallback<List<UserEntity>> callback) {
        if (!isEnabled || firestore == null) {
            callback.onError(new Exception(firestore == null 
                ? "Firebase not configured. Please set up google-services.json from Firebase Console"
                : "Cloud sync disabled"));
            return;
        }

        firestore.collection(COLLECTION_USERS)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    List<UserEntity> users = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult()) {
                        UserEntity user = documentToUser(doc);
                        if (user != null) users.add(user);
                    }
                    Log.d(TAG, "Fetched " + users.size() + " users from cloud");
                    callback.onSuccess(users);
                } else {
                    callback.onError(task.getException());
                }
            });
    }

    private UserEntity documentToUser(DocumentSnapshot doc) {
        try {
            String username = doc.getString("username");
            String name = doc.getString("name");
            String role = doc.getString("role");
            
            if (username == null) return null;
            
            UserEntity user = new UserEntity(username, name, "", role);
            user.createdAt = doc.getLong("createdAt") != null ? doc.getLong("createdAt") : 0;
            user.lastLoginAt = doc.getLong("lastLoginAt") != null ? doc.getLong("lastLoginAt") : 0;
            return user;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing user document", e);
            return null;
        }
    }

    // ==================== CHILD SYNC ====================

    /**
     * Sync a child to Firebase
     */
    public void syncChild(ChildEntity child, SyncCallback<Void> callback) {
        if (!isEnabled || child == null || firestore == null) {
            if (callback != null) {
                if (firestore == null) {
                    callback.onError(new Exception("Firebase not configured"));
                } else {
                    callback.onSuccess(null);
                }
            }
            return;
        }

        Map<String, Object> childData = new HashMap<>();
        childData.put("id", child.id);
        childData.put("name", child.name);
        childData.put("birthDate", child.birthDate);
        childData.put("caregiver", child.caregiver);
        childData.put("village", child.village);
        childData.put("guardianId", child.guardianId);
        childData.put("isImmunized", child.isImmunized);
        childData.put("lastImmunizationDate", child.lastImmunizationDate);
        childData.put("nextImmunizationDate", child.nextImmunizationDate);
        childData.put("dueVaccine", child.dueVaccine);
        childData.put("dueDate", child.dueDate);
        childData.put("status", child.status);
        childData.put("months", child.months);
        childData.put("photoPath", child.photoPath);
        childData.put("fhirPatientId", child.fhirPatientId);
        childData.put("createdAt", child.createdAt);
        childData.put("updatedAt", System.currentTimeMillis());
        childData.put("synced", true);

        firestore.collection(COLLECTION_CHILDREN)
            .document(child.id)
            .set(childData, SetOptions.merge())
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Child synced: " + child.name);
                if (callback != null) callback.onSuccess(null);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to sync child: " + child.name, e);
                if (callback != null) callback.onError(e);
            });
    }

    /**
     * Fetch all children from Firebase
     */
    public void fetchAllChildren(SyncCallback<List<ChildEntity>> callback) {
        if (!isEnabled) {
            callback.onError(new Exception("Cloud sync disabled"));
            return;
        }

        firestore.collection(COLLECTION_CHILDREN)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    List<ChildEntity> children = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult()) {
                        ChildEntity child = documentToChild(doc);
                        if (child != null) children.add(child);
                    }
                    Log.d(TAG, "Fetched " + children.size() + " children from cloud");
                    callback.onSuccess(children);
                } else {
                    callback.onError(task.getException());
                }
            });
    }

    /**
     * Fetch children by guardian ID from Firebase
     */
    public void fetchChildrenByGuardian(String guardianId, SyncCallback<List<ChildEntity>> callback) {
        if (!isEnabled) {
            callback.onError(new Exception("Cloud sync disabled"));
            return;
        }

        firestore.collection(COLLECTION_CHILDREN)
            .whereEqualTo("guardianId", guardianId)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    List<ChildEntity> children = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult()) {
                        ChildEntity child = documentToChild(doc);
                        if (child != null) children.add(child);
                    }
                    callback.onSuccess(children);
                } else {
                    callback.onError(task.getException());
                }
            });
    }

    private ChildEntity documentToChild(DocumentSnapshot doc) {
        try {
            String id = doc.getString("id");
            String name = doc.getString("name");
            String caregiver = doc.getString("caregiver");
            String village = doc.getString("village");
            
            if (id == null) return null;
            
            ChildEntity child = new ChildEntity(id, name, caregiver, village);
            child.birthDate = doc.getString("birthDate");
            child.guardianId = doc.getString("guardianId");
            child.isImmunized = doc.getBoolean("isImmunized") != null ? doc.getBoolean("isImmunized") : false;
            child.lastImmunizationDate = doc.getString("lastImmunizationDate");
            child.nextImmunizationDate = doc.getString("nextImmunizationDate");
            child.dueVaccine = doc.getString("dueVaccine");
            child.dueDate = doc.getString("dueDate");
            child.status = doc.getString("status");
            child.months = doc.getLong("months") != null ? doc.getLong("months").intValue() : 0;
            child.photoPath = doc.getString("photoPath");
            child.fhirPatientId = doc.getString("fhirPatientId");
            child.createdAt = doc.getLong("createdAt") != null ? doc.getLong("createdAt") : 0;
            child.updatedAt = doc.getLong("updatedAt") != null ? doc.getLong("updatedAt") : 0;
            child.synced = true;
            return child;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing child document", e);
            return null;
        }
    }

    // ==================== IMMUNIZATION SYNC ====================

    /**
     * Sync an immunization record to Firebase
     */
    public void syncImmunization(ImmunizationEntity immunization, SyncCallback<Void> callback) {
        if (!isEnabled || immunization == null) {
            if (callback != null) callback.onSuccess(null);
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", immunization.id);
        data.put("childId", immunization.childId);
        data.put("vaccineCode", immunization.vaccineCode);
        data.put("vaccineName", immunization.vaccineName);
        data.put("doseNumber", immunization.doseNumber);
        data.put("administeredOn", immunization.administeredOn);
        data.put("dateAdministered", immunization.dateAdministered);
        data.put("status", immunization.status);
        data.put("lotNumber", immunization.lotNumber);
        data.put("adverseEvent", immunization.adverseEvent);
        data.put("adverseEventDescription", immunization.adverseEventDescription);
        data.put("fhirImmunizationId", immunization.fhirImmunizationId);
        data.put("fhirImmunizationCode", immunization.fhirImmunizationCode);
        data.put("createdAt", immunization.createdAt);
        data.put("updatedAt", immunization.updatedAt);
        data.put("synced", true);

        firestore.collection(COLLECTION_IMMUNIZATIONS)
            .document(immunization.id)
            .set(data, SetOptions.merge())
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Immunization synced: " + immunization.vaccineName);
                if (callback != null) callback.onSuccess(null);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to sync immunization", e);
                if (callback != null) callback.onError(e);
            });
    }

    /**
     * Fetch immunizations for a child from Firebase
     */
    public void fetchImmunizationsByChild(String childId, SyncCallback<List<ImmunizationEntity>> callback) {
        if (!isEnabled) {
            callback.onError(new Exception("Cloud sync disabled"));
            return;
        }

        firestore.collection(COLLECTION_IMMUNIZATIONS)
            .whereEqualTo("childId", childId)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    List<ImmunizationEntity> immunizations = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult()) {
                        ImmunizationEntity imm = documentToImmunization(doc);
                        if (imm != null) immunizations.add(imm);
                    }
                    callback.onSuccess(immunizations);
                } else {
                    callback.onError(task.getException());
                }
            });
    }

    private ImmunizationEntity documentToImmunization(DocumentSnapshot doc) {
        try {
            ImmunizationEntity imm = new ImmunizationEntity();
            imm.id = doc.getString("id") != null ? doc.getString("id") : imm.id;
            imm.childId = doc.getString("childId");
            imm.vaccineCode = doc.getString("vaccineCode");
            imm.vaccineName = doc.getString("vaccineName");
            imm.doseNumber = doc.getLong("doseNumber") != null ? doc.getLong("doseNumber").intValue() : 1;
            imm.administeredOn = doc.getLong("administeredOn") != null ? doc.getLong("administeredOn") : 0;
            imm.dateAdministered = doc.getString("dateAdministered");
            imm.status = doc.getString("status");
            imm.lotNumber = doc.getString("lotNumber");
            imm.adverseEvent = doc.getBoolean("adverseEvent") != null ? doc.getBoolean("adverseEvent") : false;
            imm.adverseEventDescription = doc.getString("adverseEventDescription");
            imm.fhirImmunizationId = doc.getString("fhirImmunizationId");
            imm.fhirImmunizationCode = doc.getString("fhirImmunizationCode");
            imm.createdAt = doc.getLong("createdAt") != null ? doc.getLong("createdAt") : 0;
            imm.updatedAt = doc.getLong("updatedAt") != null ? doc.getLong("updatedAt") : 0;
            imm.synced = true;
            return imm;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing immunization document", e);
            return null;
        }
    }

    // ==================== REMINDER SYNC ====================

    /**
     * Sync a reminder/notification to Firebase
     */
    public void syncReminder(ReminderEntity reminder, SyncCallback<Void> callback) {
        if (!isEnabled || reminder == null) {
            if (callback != null) callback.onSuccess(null);
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", reminder.id);
        data.put("childId", reminder.childId);
        data.put("channel", reminder.channel);
        data.put("recipient", reminder.recipient);
        data.put("recipientId", reminder.recipientId);
        data.put("message", reminder.message);
        data.put("status", reminder.status);
        data.put("channelColorRes", reminder.channelColorRes);
        data.put("scheduledAt", reminder.scheduledAt);
        data.put("sentAt", reminder.sentAt);
        data.put("fhirCommunicationId", reminder.fhirCommunicationId);
        data.put("createdAt", reminder.createdAt);
        data.put("updatedAt", reminder.updatedAt);
        data.put("synced", true);

        firestore.collection(COLLECTION_REMINDERS)
            .document(reminder.id)
            .set(data, SetOptions.merge())
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Reminder synced");
                if (callback != null) callback.onSuccess(null);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to sync reminder", e);
                if (callback != null) callback.onError(e);
            });
    }

    /**
     * Fetch reminders for a recipient from Firebase
     */
    public void fetchRemindersByRecipient(String recipientId, SyncCallback<List<ReminderEntity>> callback) {
        if (!isEnabled) {
            callback.onError(new Exception("Cloud sync disabled"));
            return;
        }

        firestore.collection(COLLECTION_REMINDERS)
            .whereEqualTo("recipientId", recipientId)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    List<ReminderEntity> reminders = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult()) {
                        ReminderEntity reminder = documentToReminder(doc);
                        if (reminder != null) reminders.add(reminder);
                    }
                    callback.onSuccess(reminders);
                } else {
                    callback.onError(task.getException());
                }
            });
    }

    private ReminderEntity documentToReminder(DocumentSnapshot doc) {
        try {
            ReminderEntity reminder = new ReminderEntity();
            reminder.id = doc.getString("id") != null ? doc.getString("id") : reminder.id;
            reminder.childId = doc.getString("childId");
            reminder.channel = doc.getString("channel");
            reminder.recipient = doc.getString("recipient");
            reminder.recipientId = doc.getString("recipientId");
            reminder.message = doc.getString("message");
            reminder.status = doc.getString("status");
            reminder.channelColorRes = doc.getLong("channelColorRes") != null ? doc.getLong("channelColorRes").intValue() : 0;
            reminder.scheduledAt = doc.getLong("scheduledAt") != null ? doc.getLong("scheduledAt") : 0;
            reminder.sentAt = doc.getLong("sentAt") != null ? doc.getLong("sentAt") : 0;
            reminder.fhirCommunicationId = doc.getString("fhirCommunicationId");
            reminder.createdAt = doc.getLong("createdAt") != null ? doc.getLong("createdAt") : 0;
            reminder.updatedAt = doc.getLong("updatedAt") != null ? doc.getLong("updatedAt") : 0;
            reminder.synced = true;
            return reminder;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing reminder document", e);
            return null;
        }
    }

    // ==================== FULL SYNC ====================

    /**
     * Perform a full sync from cloud to local database
     * Call this on app startup to ensure local data is up to date
     */
    public void performFullSync(SyncCallback<String> callback) {
        if (!isEnabled) {
            callback.onError(new Exception("Cloud sync disabled"));
            return;
        }

        Log.d(TAG, "Starting full cloud sync...");
        StringBuilder syncReport = new StringBuilder();
        syncReport.append("Cloud Sync Report:\n");

        // Sync users
        fetchAllUsers(new SyncCallback<List<UserEntity>>() {
            @Override
            public void onSuccess(List<UserEntity> users) {
                syncReport.append("- Users: ").append(users.size()).append("\n");
                
                // Sync children
                fetchAllChildren(new SyncCallback<List<ChildEntity>>() {
                    @Override
                    public void onSuccess(List<ChildEntity> children) {
                        syncReport.append("- Children: ").append(children.size()).append("\n");
                        syncReport.append("Sync completed successfully!");
                        Log.d(TAG, syncReport.toString());
                        callback.onSuccess(syncReport.toString());
                    }

                    @Override
                    public void onError(Exception e) {
                        syncReport.append("- Children: Error - ").append(e.getMessage());
                        callback.onError(e);
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                syncReport.append("- Users: Error - ").append(e.getMessage());
                callback.onError(e);
            }
        });
    }

    /**
     * Delete a document from a collection
     */
    public void deleteDocument(String collection, String documentId, SyncCallback<Void> callback) {
        if (!isEnabled) {
            if (callback != null) callback.onSuccess(null);
            return;
        }

        firestore.collection(collection)
            .document(documentId)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Document deleted: " + collection + "/" + documentId);
                if (callback != null) callback.onSuccess(null);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to delete document", e);
                if (callback != null) callback.onError(e);
            });
    }

    /**
     * Listen for real-time updates on children collection
     */
    public void listenForChildUpdates(SyncCallback<List<ChildEntity>> callback) {
        if (!isEnabled) return;

        firestore.collection(COLLECTION_CHILDREN)
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    Log.e(TAG, "Listen failed", error);
                    if (callback != null) callback.onError(error);
                    return;
                }

                if (value != null) {
                    List<ChildEntity> children = new ArrayList<>();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ChildEntity child = documentToChild(doc);
                        if (child != null) children.add(child);
                    }
                    Log.d(TAG, "Real-time update: " + children.size() + " children");
                    if (callback != null) callback.onSuccess(children);
                }
            });
    }

    /**
     * Listen for real-time updates on reminders collection
     */
    public void listenForReminderUpdates(String recipientId, SyncCallback<List<ReminderEntity>> callback) {
        if (!isEnabled) return;

        firestore.collection(COLLECTION_REMINDERS)
            .whereEqualTo("recipientId", recipientId)
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    Log.e(TAG, "Reminder listen failed", error);
                    if (callback != null) callback.onError(error);
                    return;
                }

                if (value != null) {
                    List<ReminderEntity> reminders = new ArrayList<>();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ReminderEntity reminder = documentToReminder(doc);
                        if (reminder != null) reminders.add(reminder);
                    }
                    Log.d(TAG, "Real-time reminder update: " + reminders.size() + " reminders");
                    if (callback != null) callback.onSuccess(reminders);
                }
            });
    }

    /**
     * Listen for all reminders (for CHW/Admin)
     */
    public void listenForAllReminderUpdates(SyncCallback<List<ReminderEntity>> callback) {
        if (!isEnabled) return;

        firestore.collection(COLLECTION_REMINDERS)
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    Log.e(TAG, "All reminders listen failed", error);
                    if (callback != null) callback.onError(error);
                    return;
                }

                if (value != null) {
                    List<ReminderEntity> reminders = new ArrayList<>();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ReminderEntity reminder = documentToReminder(doc);
                        if (reminder != null) reminders.add(reminder);
                    }
                    Log.d(TAG, "Real-time all reminders update: " + reminders.size() + " reminders");
                    if (callback != null) callback.onSuccess(reminders);
                }
            });
    }
}

