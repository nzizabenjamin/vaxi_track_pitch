package com.finalprojectgroupae.immunization.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.finalprojectgroupae.immunization.activities.MainActivity;
import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.DashboardStat;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;
import com.finalprojectgroupae.immunization.databinding.FragmentDashboardBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardFragment extends Fragment {

    public static final String TAG = "DashboardFragment";

    private FragmentDashboardBinding binding;
    private VaxiTrackManager vaxiTrackManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vaxiTrackManager = ((VaxiTrackApplication) requireActivity().getApplication()).getVaxiTrackManager();
        setupActions();
        binding.filterToggle.check(binding.btnFilterOutreach.getId());
        bindStats();
    }

    private void bindStats() {
        // For demo, let's assume we have a patient ID
        String patientId = "P001"; // This should be dynamic based on selected patient

        List<ScheduledDose> scheduledDoses = vaxiTrackManager.getScheduledDoses(patientId);

        long dueCount = 0;
        long overdueCount = 0;
        long completedCount = 0;

        if (scheduledDoses != null) {
            Map<DoseStatus, Long> counts = scheduledDoses.stream()
                .collect(Collectors.groupingBy(ScheduledDose::getStatus, Collectors.counting()));

            dueCount = counts.getOrDefault(DoseStatus.DUE, 0L);
            overdueCount = counts.getOrDefault(DoseStatus.OVERDUE, 0L);
            completedCount = counts.getOrDefault(DoseStatus.COMPLETED, 0L);
        }

        List<DashboardStat> stats = new ArrayList<>();
        stats.add(new DashboardStat("Due Doses", String.valueOf(dueCount), "Upcoming", R.color.red_700));
        stats.add(new DashboardStat("Overdue Doses", String.valueOf(overdueCount), "Action Required", R.color.amber_700));
        stats.add(new DashboardStat("Completed Doses", String.valueOf(completedCount), "Well Immunized", R.color.green_700));
        stats.add(new DashboardStat("Total Patients", "0", "Registered", R.color.blue_700)); // TODO: Get actual patient count

        if (stats.isEmpty()) {
            return;
        }
        bindHero(stats.get(0));
        if (stats.size() >= 4) {
            bindSingleStat(binding.statDue, stats.get(0));
            bindSingleStat(binding.statOverdue, stats.get(1));
            bindSingleStat(binding.statCompleted, stats.get(2));
            bindSingleStat(binding.statSessions, stats.get(3));
        }
    }

    private void bindSingleStat(com.finalprojectgroupae.immunization.databinding.ItemDashboardStatBinding statBinding,
                                DashboardStat stat) {
        int color = ContextCompat.getColor(requireContext(), stat.getAccentColorRes());
        statBinding.textStatLabel.setText(stat.getLabel());
        statBinding.textStatValue.setText(stat.getValue());
        statBinding.textStatValue.setTextColor(color);
        statBinding.textStatSubtitle.setText(stat.getSubtitle());
    }

    private void bindHero(@NonNull DashboardStat primaryStat) {
        binding.textHeroValue.setText(primaryStat.getValue());
        binding.textHeroLabel.setText(primaryStat.getLabel());
    }

    private void setupActions() {
        binding.btnViewRoster.setOnClickListener(v -> navigateFromDashboard(R.id.nav_home));
        binding.btnLaunchSchedule.setOnClickListener(v -> navigateFromDashboard(R.id.nav_schedule));
        binding.btnReviewReminders.setOnClickListener(v -> navigateFromDashboard(R.id.nav_reminders));
    }

    private void navigateFromDashboard(@IdRes int destinationId) {
        if (requireActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).navigateToTab(destinationId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

