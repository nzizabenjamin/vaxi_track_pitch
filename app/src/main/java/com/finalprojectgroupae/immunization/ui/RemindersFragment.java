package com.finalprojectgroupae.immunization.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.SendCommunicationActivity;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.DemoDataProvider;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.model.Reminder;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.databinding.FragmentRemindersBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ChildRosterAdapter;
import com.finalprojectgroupae.immunization.ui.adapters.ReminderAdapter;

import java.util.ArrayList;
import java.util.List;

public class RemindersFragment extends Fragment {

    public static final String TAG = "RemindersFragment";

    private FragmentRemindersBinding binding;
    private ReminderAdapter reminderAdapter;
    private ChildRosterAdapter childrenAdapter;
    private ReminderRepository reminderRepository;
    private ChildRepository childRepository;
    private AuthManager authManager;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemindersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        authManager = new AuthManager(requireContext());
        reminderRepository = new ReminderRepository(requireContext());
        childRepository = new ChildRepository(requireContext());
        
        String role = authManager.getActiveRole();
        
        if (AuthManager.ROLE_PARENT.equals(role)) {
            // Parent view: Show only their reminders
            setupParentView();
            syncRemindersFromCloudThenLoad();
        } else {
            // CHW/Admin view: Show all reminders and children list for sending communications
            setupChwAdminView();
            syncAllRemindersFromCloudThenLoad();
            loadChildrenForCommunication();
        }
    }

    /**
     * Syncs reminders from cloud first (for parents), then loads
     */
    private void syncRemindersFromCloudThenLoad() {
        String username = authManager.getActiveUsername();
        if (username == null) {
            loadParentReminders();
            return;
        }
        
        // Sync from cloud to get reminders created on other devices
        reminderRepository.syncFromCloud(username, new ReminderRepository.RepositoryCallback<List<ReminderEntity>>() {
            @Override
            public void onSuccess(List<ReminderEntity> result) {
                handler.post(() -> {
                    // Update UI with synced reminders
                    if (result != null && !result.isEmpty()) {
                        List<Reminder> reminders = convertToReminderModels(result);
                        reminderAdapter.submitList(reminders);
                    } else {
                        showEmptyReminders();
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                handler.post(() -> {
                    // Fall back to local data
                    loadParentReminders();
                });
            }
        });
    }

    /**
     * Syncs all reminders from cloud first (for CHW/Admin), then loads
     */
    private void syncAllRemindersFromCloudThenLoad() {
        // For CHW/Admin, sync all reminders from cloud then load
        reminderRepository.syncAllFromCloud(new ReminderRepository.RepositoryCallback<List<ReminderEntity>>() {
            @Override
            public void onSuccess(List<ReminderEntity> result) {
                handler.post(() -> {
                    if (result != null && !result.isEmpty()) {
                        List<Reminder> reminders = convertToReminderModels(result);
                        reminderAdapter.submitList(reminders);
                    } else {
                        // Use demo data as fallback
                        reminderAdapter.submitList(DemoDataProvider.getReminderQueue());
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                handler.post(() -> {
                    // Fall back to loading all reminders
                    loadAllReminders();
                });
            }
        });
    }

    /**
     * Sets up the view for Parent/Guardian role
     */
    private void setupParentView() {
        reminderAdapter = new ReminderAdapter();
        binding.recyclerReminders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReminders.setAdapter(reminderAdapter);
        
        // Hide children section for parents
        if (binding.recyclerChildren != null) {
            binding.recyclerChildren.setVisibility(View.GONE);
        }
    }

    /**
     * Sets up the view for CHW/Admin role
     */
    private void setupChwAdminView() {
        reminderAdapter = new ReminderAdapter();
        binding.recyclerReminders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReminders.setAdapter(reminderAdapter);
        
        // Show children list for CHW/Admin to send communications
        if (binding.recyclerChildren != null && binding.childrenHeader != null) {
            childrenAdapter = new ChildRosterAdapter();
            LinearLayoutManager childrenLayoutManager = new LinearLayoutManager(requireContext());
            childrenLayoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
            binding.recyclerChildren.setLayoutManager(childrenLayoutManager);
            binding.recyclerChildren.setAdapter(childrenAdapter);
            binding.recyclerChildren.setVisibility(View.VISIBLE);
            binding.childrenHeader.setVisibility(View.VISIBLE);
            
            // Set click listener to open SendCommunicationActivity
            childrenAdapter.setOnChildClickListener(child -> {
                Intent intent = new Intent(requireContext(), SendCommunicationActivity.class);
                intent.putExtra("childId", child.getId());
                startActivity(intent);
            });
        }
    }

    /**
     * Loads reminders for Parent/Guardian - only their own reminders
     */
    private void loadParentReminders() {
        String username = authManager.getActiveUsername();
        if (username == null) {
            showEmptyReminders();
            return;
        }
        
        reminderRepository.getRemindersByRecipientId(username, new ReminderRepository.RepositoryCallback<List<ReminderEntity>>() {
            @Override
            public void onSuccess(List<ReminderEntity> result) {
                if (getActivity() == null || binding == null) return;
                
                handler.post(() -> {
                    if (result != null && !result.isEmpty()) {
                        List<Reminder> reminders = convertToReminderModels(result);
                        reminderAdapter.submitList(reminders);
                    } else {
                        showEmptyReminders();
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                if (getActivity() == null || binding == null) return;
                
                android.util.Log.e(TAG, "Error loading parent reminders", error);
                handler.post(() -> showEmptyReminders());
            }
        });
    }

    /**
     * Loads all reminders for CHW/Admin
     */
    private void loadAllReminders() {
        reminderRepository.getAllReminders(new ReminderRepository.RepositoryCallback<List<ReminderEntity>>() {
            @Override
            public void onSuccess(List<ReminderEntity> result) {
                if (getActivity() == null || binding == null) return;
                
                handler.post(() -> {
                    if (result != null && !result.isEmpty()) {
                        List<Reminder> reminders = convertToReminderModels(result);
                        reminderAdapter.submitList(reminders);
                    } else {
                        // Use demo data as fallback for CHW/Admin
                        reminderAdapter.submitList(DemoDataProvider.getReminderQueue());
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                if (getActivity() == null || binding == null) return;
                
                android.util.Log.e(TAG, "Error loading reminders", error);
                handler.post(() -> {
                    // Use demo data as fallback on error
                    reminderAdapter.submitList(DemoDataProvider.getReminderQueue());
                });
            }
        });
    }

    /**
     * Loads children list for CHW/Admin to select and send communications
     */
    private void loadChildrenForCommunication() {
        if (childrenAdapter == null) return;
        
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> result) {
                if (getActivity() == null || binding == null) return;
                
                handler.post(() -> {
                    if (result != null && !result.isEmpty()) {
                        // Convert ChildEntity to Child model for adapter
                        List<com.finalprojectgroupae.immunization.data.model.Child> children = 
                            convertToChildModels(result);
                        childrenAdapter.submitList(children);
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                android.util.Log.e(TAG, "Error loading children", error);
            }
        });
    }

    /**
     * Converts ReminderEntity list to Reminder model list
     */
    private List<Reminder> convertToReminderModels(List<ReminderEntity> entities) {
        List<Reminder> reminders = new ArrayList<>();
        for (ReminderEntity entity : entities) {
            int colorRes = getChannelColor(entity.channel);
            Reminder reminder = new Reminder(
                entity.channel != null ? entity.channel : "SMS",
                entity.recipient != null ? entity.recipient : "Unknown",
                entity.message != null ? entity.message : "",
                entity.status != null ? entity.status : "scheduled",
                colorRes
            );
            reminders.add(reminder);
        }
        return reminders;
    }

    /**
     * Converts ChildEntity list to Child model list
     */
    private List<com.finalprojectgroupae.immunization.data.model.Child> convertToChildModels(List<ChildEntity> entities) {
        List<com.finalprojectgroupae.immunization.data.model.Child> children = new ArrayList<>();
        for (ChildEntity entity : entities) {
            // Determine status color
            int statusColorRes = R.color.colorPrimary;
            if (entity.status != null) {
                switch (entity.status.toLowerCase()) {
                    case "due":
                        statusColorRes = R.color.colorDue;
                        break;
                    case "overdue":
                        statusColorRes = R.color.colorOverdue;
                        break;
                    case "immunized":
                    case "completed":
                        statusColorRes = R.color.colorCompleted;
                        break;
                }
            }
            
            com.finalprojectgroupae.immunization.data.model.Child child = 
                new com.finalprojectgroupae.immunization.data.model.Child(
                    entity.id,
                    entity.name != null ? entity.name : "Unknown",
                    entity.caregiver != null ? entity.caregiver : "",
                    entity.village != null ? entity.village : "",
                    entity.dueVaccine != null ? entity.dueVaccine : "",
                    entity.dueDate != null ? entity.dueDate : "",
                    entity.status != null ? entity.status : "pending",
                    entity.months,
                    statusColorRes,
                    entity.photoPath
                );
            children.add(child);
        }
        return children;
    }

    private void showEmptyReminders() {
        if (binding == null) return;
        reminderAdapter.submitList(new ArrayList<>());
    }

    private int getChannelColor(String channel) {
        if (channel == null) return R.color.colorPrimary;
        switch (channel.toUpperCase()) {
            case "SMS":
                return R.color.colorSms;
            case "PUSH":
                return R.color.colorPush;
            case "WHATSAPP":
                return R.color.colorWhatsApp;
            case "USSD":
                return R.color.colorUssd;
            default:
                return R.color.colorPrimary;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

