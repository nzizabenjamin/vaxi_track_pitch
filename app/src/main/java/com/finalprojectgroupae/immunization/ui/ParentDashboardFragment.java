package com.finalprojectgroupae.immunization.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.ChildDetailActivity;
import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.DemoDataProvider;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.model.Reminder;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.databinding.FragmentParentDashboardBinding;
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
    private ReminderAdapter reminderAdapter;
    
    // Store current child for navigation
    private String currentChildId;
    private String currentChildName;
    
    // CHW Contact info (can be configured per region)
    private static final String CHW_PHONE_NUMBER = "+250788123456";
    private static final String CHW_NAME = "Ruth Gwiza";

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
        setupClickListeners();
        loadData();
    }
    
    /**
     * Sets up click listeners for CHW contact and child info card
     */
    private void setupClickListeners() {
        // Call CHW button
        binding.btnCallChw.setOnClickListener(v -> callChw());
        
        // WhatsApp CHW button
        binding.btnMessageChw.setOnClickListener(v -> messageChwWhatsApp());
        
        // Contact CHW card (shows options)
        binding.cardContactChw.setOnClickListener(v -> showContactOptions());
        
        // Child info card - opens child detail
        binding.cardChildInfo.setOnClickListener(v -> {
            if (currentChildId != null) {
                Intent intent = new Intent(requireContext(), ChildDetailActivity.class);
                intent.putExtra("childId", currentChildId);
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "No child registered yet", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Shows contact options dialog
     */
    private void showContactOptions() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Contact CHW - " + CHW_NAME)
            .setMessage("How would you like to contact your Community Health Worker?")
            .setPositiveButton("📞 Call", (dialog, which) -> callChw())
            .setNeutralButton("💬 WhatsApp", (dialog, which) -> messageChwWhatsApp())
            .setNegativeButton("📱 SMS", (dialog, which) -> sendSmsToChw())
            .show();
    }
    
    /**
     * Initiates phone call to CHW
     */
    private void callChw() {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + CHW_PHONE_NUMBER));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Unable to make call", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Opens WhatsApp chat with CHW
     */
    private void messageChwWhatsApp() {
        try {
            // Format phone number for WhatsApp (remove +)
            String phone = CHW_PHONE_NUMBER.replace("+", "");
            String message = "Hello " + CHW_NAME + ", I need help with my child's immunization.";
            
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://wa.me/" + phone + "?text=" + Uri.encode(message)));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "WhatsApp not installed", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Opens SMS app to send message to CHW
     */
    private void sendSmsToChw() {
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + CHW_PHONE_NUMBER));
            intent.putExtra("sms_body", "Hello, I need help with immunization for my child.");
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Unable to send SMS", Toast.LENGTH_SHORT).show();
        }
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
     * Sets up RecyclerView for notifications
     */
    private void setupRecyclerViews() {
        // Notifications RecyclerView only - children section removed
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
     * Updates the child info card instead of a recycler view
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
                        // Store child info for navigation
                        currentChildId = result.id;
                        currentChildName = result.name;
                        
                        // Update child info card
                        binding.childNameText.setText(result.name != null ? result.name : "My Child");
                        binding.cardChildInfo.setVisibility(View.VISIBLE);
                        
                        // Update counts - parent has 1 child
                        binding.childrenCount.setText("1");
                        
                        // Update status text and upcoming immunizations
                        if (result.isImmunized) {
                            binding.childStatusText.setText("✅ Fully immunized - Tap to view details");
                            binding.upcomingCount.setText("0");
                            binding.nextImmunizationInfo.setText(result.name + " - All immunizations complete ✓");
                            binding.nextImmunizationDate.setText("Child is fully immunized");
                            binding.nextImmunizationDate.setVisibility(View.VISIBLE);
                        } else if (result.dueVaccine != null && !result.dueVaccine.isEmpty()) {
                            binding.childStatusText.setText("📋 Next: " + result.dueVaccine + " - Tap for details");
                            binding.upcomingCount.setText("1");
                            binding.nextImmunizationInfo.setText(result.name + " - " + result.dueVaccine);
                            if (result.nextImmunizationDate != null && !result.nextImmunizationDate.isEmpty()) {
                                binding.nextImmunizationDate.setText("Due: " + result.nextImmunizationDate);
                            } else if (result.dueDate != null && !result.dueDate.isEmpty()) {
                                binding.nextImmunizationDate.setText("Due: " + result.dueDate);
                            }
                            binding.nextImmunizationDate.setVisibility(View.VISIBLE);
                        } else {
                            binding.childStatusText.setText("⏳ Immunization pending - Tap for details");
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
        currentChildId = null;
        currentChildName = null;
        binding.cardChildInfo.setVisibility(View.GONE);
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

