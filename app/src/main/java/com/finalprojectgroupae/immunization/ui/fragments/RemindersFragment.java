package com.finalprojectgroupae.immunization.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.databinding.FragmentRemindersBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ReminderAdapter;
import com.finalprojectgroupae.immunization.ui.viewmodel.RemindersViewModel;

public class RemindersFragment extends Fragment {

    public static final String TAG = "RemindersFragment";

    private FragmentRemindersBinding binding;
    private ReminderAdapter adapter;
    private RemindersViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemindersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(RemindersViewModel.class);
        
        adapter = new ReminderAdapter();
        binding.recyclerReminders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReminders.setAdapter(adapter);
        
        observeData();
    }

    private void observeData() {
        viewModel.getReminders().observe(getViewLifecycleOwner(), reminders -> {
            if (reminders != null && !reminders.isEmpty()) {
                adapter.submitList(reminders);
            } else {
                adapter.submitList(null);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

