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
import com.finalprojectgroupae.immunization.data.DemoDataProvider;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.model.Reminder;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.databinding.FragmentRemindersBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ReminderAdapter;

import java.util.ArrayList;
import java.util.List;

public class RemindersFragment extends Fragment {

    public static final String TAG = "RemindersFragment";

    private FragmentRemindersBinding binding;
    private ReminderAdapter adapter;
    private ReminderRepository reminderRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemindersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        reminderRepository = new ReminderRepository(requireContext());
        adapter = new ReminderAdapter();
        binding.recyclerReminders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReminders.setAdapter(adapter);
        loadRemindersFromDatabase();
    }

    /**
     * Loads reminders from the Room database.
     * Falls back to demo data if database is empty.
     */
    private void loadRemindersFromDatabase() {
        reminderRepository.getAllReminders(new ReminderRepository.RepositoryCallback<List<ReminderEntity>>() {
            @Override
            public void onSuccess(List<ReminderEntity> result) {
                if (getActivity() == null || binding == null) return;
                
                getActivity().runOnUiThread(() -> {
                    if (result != null && !result.isEmpty()) {
                        // Convert entities to model objects
                        List<Reminder> reminders = new ArrayList<>();
                        for (ReminderEntity entity : result) {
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
                        adapter.submitList(reminders);
                    } else {
                        // Use demo data as fallback
                        adapter.submitList(DemoDataProvider.getReminderQueue());
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                if (getActivity() == null || binding == null) return;
                
                android.util.Log.e(TAG, "Error loading reminders", error);
                getActivity().runOnUiThread(() -> {
                    // Use demo data as fallback on error
                    adapter.submitList(DemoDataProvider.getReminderQueue());
                });
            }
        });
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

