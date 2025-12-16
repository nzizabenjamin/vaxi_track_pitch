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
import androidx.lifecycle.ViewModelProvider;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.activities.MainActivity;
import com.finalprojectgroupae.immunization.data.model.DashboardStat;
import com.finalprojectgroupae.immunization.databinding.FragmentDashboardBinding;
import com.finalprojectgroupae.immunization.ui.viewmodel.DashboardViewModel;

public class DashboardFragment extends Fragment {

    public static final String TAG = "DashboardFragment";

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        
        setupActions();
        binding.filterToggle.check(binding.btnFilterOutreach.getId());
        observeData();
        viewModel.refreshStatistics();
    }

    private void observeData() {
        // Observe patient count
        viewModel.getPatientCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null && count > 0) {
                binding.textHeroValue.setText(String.valueOf(count));
                binding.textHeroLabel.setText("Children Registered");
            }
        });

        // Observe due count
        viewModel.getDueCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.statDue.textStatValue.setText(String.valueOf(count));
                binding.statDue.textStatLabel.setText("Due Today");
            }
        });

        // Observe overdue count
        viewModel.getOverdueCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.statOverdue.textStatValue.setText(String.valueOf(count));
                binding.statOverdue.textStatLabel.setText("Overdue");
                if (count > 0) {
                    binding.statOverdue.textStatValue.setTextColor(
                            ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark));
                }
            }
        });

        // Observe completed count
        viewModel.getCompletedCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.statCompleted.textStatValue.setText(String.valueOf(count));
                binding.statCompleted.textStatLabel.setText("Completed");
            }
        });
        
        // Due count is already observed above via getDueCount()
        // No need to observe dueDoses separately
    }

    private void bindStats() {
        // This method is no longer needed - using observeData instead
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

