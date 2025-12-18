package com.finalprojectgroupae.immunization.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.DemoDataProvider;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.model.Child;
import com.finalprojectgroupae.immunization.data.model.Reminder;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.databinding.FragmentParentDashboardBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ChildRosterAdapter;
import com.finalprojectgroupae.immunization.ui.adapters.ReminderAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Parent/Guardian Dashboard Fragment
 * Displays parent's information, their children, and notifications from CHW
 */
public class ParentDashboardFragment extends Fragment {

    public static final String TAG = "ParentDashboardFragment";

    private FragmentParentDashboardBinding binding;
    private AuthManager authManager;
    private ChildRepository childRepository;
    private ReminderRepository reminderRepository;
    private ChildRosterAdapter childAdapter;
    private ReminderAdapter reminderAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentParentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        authManager = new AuthManager(requireContext());
        childRepository = new ChildRepository(requireContext());
        reminderRepository = new ReminderRepository(requireContext());
        
        setupParentInfo();
        setupRecyclerViews();
        loadData();
    }

    /**
     * Sets up the parent's profile information from AuthManager
     */
    private void setupParentInfo() {
        String parentName = authManager.getActiveName();
        String username = authManager.getActiveUsername();
        
        if (parentName != null && !parentName.isEmpty()) {
            binding.parentName.setText(parentName);
        } else if (username != null) {
            // Use username if name is not available
            binding.parentName.setText(capitalizeFirstLetter(username));
        } else {
            binding.parentName.setText("Parent");
        }
        
        binding.parentRole.setText("Parent/Guardian");
        binding.welcomeText.setText("Welcome back,");
    }

    private String capitalizeFirstLetter(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    /**
     * Sets up RecyclerViews for children and notifications
     */
    private void setupRecyclerViews() {
        // Children RecyclerView
        childAdapter = new ChildRosterAdapter();
        binding.recyclerChildren.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerChildren.setAdapter(childAdapter);
        
        // Notifications RecyclerView
        reminderAdapter = new ReminderAdapter();
        binding.recyclerNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerNotifications.setAdapter(reminderAdapter);
    }

    /**
     * Loads children and notifications data
     */
    private void loadData() {
        loadChildren();
        loadNotifications();
    }

    /**
     * Loads only the parent's own child from database
     */
    private void loadChildren() {
        String guardianId = authManager.getActiveUsername();
        if (guardianId == null) {
            showEmptyChildState();
            return;
        }
        
        // Get only this parent's child
        childRepository.getChildByGuardianId(guardianId, new ChildRepository.RepositoryCallback<ChildEntity>() {
            @Override
            public void onSuccess(ChildEntity result) {
                if (getActivity() == null || binding == null) return;
                
                getActivity().runOnUiThread(() -> {
                    if (result != null) {
                        // Convert to model and display
                        List<Child> children = new java.util.ArrayList<>();
                        int colorRes = result.statusColorRes != 0 ? result.statusColorRes : R.color.colorPrimary;
                        Child child = new Child(
                            result.id,
                            result.name != null ? result.name : "Unknown",
                            result.caregiver != null ? result.caregiver : "Unknown",
                            result.village != null ? result.village : "Unknown",
                            result.dueVaccine != null ? result.dueVaccine : "None scheduled",
                            result.dueDate != null ? result.dueDate : "",
                            result.status != null ? result.status : "Pending",
                            result.months,
                            colorRes,
                            result.photoPath
                        );
                        children.add(child);
                        childAdapter.submitList(children);
                        binding.emptyChildren.setVisibility(View.GONE);
                        binding.recyclerChildren.setVisibility(View.VISIBLE);
                        
                        // Update counts - parent has 1 child
                        binding.childrenCount.setText("1");
                        
                        // Update upcoming immunizations
                        if (result.isImmunized) {
                            binding.upcomingCount.setText("0");
                            binding.nextImmunizationInfo.setText(result.name + " - All immunizations complete ✓");
                            binding.nextImmunizationDate.setText("Child is fully immunized");
                            binding.nextImmunizationDate.setVisibility(View.VISIBLE);
                        } else if (result.dueVaccine != null && !result.dueVaccine.isEmpty()) {
                            binding.upcomingCount.setText("1");
                            binding.nextImmunizationInfo.setText(result.name + " - " + result.dueVaccine);
                            if (result.nextImmunizationDate != null && !result.nextImmunizationDate.isEmpty()) {
                                binding.nextImmunizationDate.setText("Due: " + result.nextImmunizationDate);
                            } else if (result.dueDate != null && !result.dueDate.isEmpty()) {
                                binding.nextImmunizationDate.setText("Due: " + result.dueDate);
                            }
                            binding.nextImmunizationDate.setVisibility(View.VISIBLE);
                        } else {
                            binding.upcomingCount.setText("0");
                            binding.nextImmunizationInfo.setText("No upcoming immunizations scheduled");
                            binding.nextImmunizationDate.setVisibility(View.GONE);
                        }
                    } else {
                        showEmptyChildState();
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                if (getActivity() == null || binding == null) return;
                
                android.util.Log.e(TAG, "Error loading child", error);
                getActivity().runOnUiThread(() -> showEmptyChildState());
            }
        });
    }
    
    private void showEmptyChildState() {
        if (binding == null) return;
        binding.emptyChildren.setVisibility(View.VISIBLE);
        binding.recyclerChildren.setVisibility(View.GONE);
        binding.childrenCount.setText("0");
        binding.upcomingCount.setText("0");
        binding.nextImmunizationInfo.setText("No child registered yet");
        binding.nextImmunizationDate.setText("Contact your CHW to register your child");
        binding.nextImmunizationDate.setVisibility(View.VISIBLE);
    }

    /**
     * Loads notifications/reminders from database
     */
    private void loadNotifications() {
        reminderRepository.getAllReminders(new ReminderRepository.RepositoryCallback<List<ReminderEntity>>() {
            @Override
            public void onSuccess(List<ReminderEntity> result) {
                if (getActivity() == null || binding == null) return;
                
                getActivity().runOnUiThread(() -> {
                    if (result != null && !result.isEmpty()) {
                        List<Reminder> reminders = convertToReminderModels(result);
                        reminderAdapter.submitList(reminders);
                        binding.emptyNotifications.setVisibility(View.GONE);
                        binding.recyclerNotifications.setVisibility(View.VISIBLE);
                        binding.notificationsCount.setText(String.valueOf(reminders.size()));
                    } else {
                        // Show demo reminders or empty state
                        List<Reminder> demoReminders = DemoDataProvider.getReminderQueue();
                        if (demoReminders != null && !demoReminders.isEmpty()) {
                            reminderAdapter.submitList(demoReminders);
                            binding.notificationsCount.setText(String.valueOf(demoReminders.size()));
                            binding.emptyNotifications.setVisibility(View.GONE);
                            binding.recyclerNotifications.setVisibility(View.VISIBLE);
                        } else {
                            binding.emptyNotifications.setVisibility(View.VISIBLE);
                            binding.recyclerNotifications.setVisibility(View.GONE);
                            binding.notificationsCount.setText("0");
                        }
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                if (getActivity() == null || binding == null) return;
                
                android.util.Log.e(TAG, "Error loading notifications", error);
                getActivity().runOnUiThread(() -> {
                    // Show demo reminders as fallback
                    List<Reminder> demoReminders = DemoDataProvider.getReminderQueue();
                    if (demoReminders != null && !demoReminders.isEmpty()) {
                        reminderAdapter.submitList(demoReminders);
                        binding.notificationsCount.setText(String.valueOf(demoReminders.size()));
                    }
                });
            }
        });
    }

    /**
     * Converts ChildEntity list to Child model list
     */
    private List<Child> convertToChildModels(List<ChildEntity> entities) {
        List<Child> children = new ArrayList<>();
        for (ChildEntity entity : entities) {
            int colorRes = entity.statusColorRes != 0 ? entity.statusColorRes : R.color.colorPrimary;
            Child child = new Child(
                entity.id,
                entity.name != null ? entity.name : "Unknown",
                entity.caregiver != null ? entity.caregiver : "Unknown",
                entity.village != null ? entity.village : "Unknown",
                entity.dueVaccine != null ? entity.dueVaccine : "None scheduled",
                entity.dueDate != null ? entity.dueDate : "",
                entity.status != null ? entity.status : "Pending",
                entity.months,
                colorRes,
                entity.photoPath
            );
            children.add(child);
        }
        return children;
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

