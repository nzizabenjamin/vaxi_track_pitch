package com.finalprojectgroupae.immunization.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.activities.MainActivity;
import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.databinding.FragmentHomeBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ChildRosterAdapter;

import java.util.List;

public class HomeFragment extends Fragment {

    public static final String TAG = "HomeFragment";

    private FragmentHomeBinding binding;
    private ChildRosterAdapter rosterAdapter;
    private VaxiTrackManager vaxiTrackManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vaxiTrackManager = ((VaxiTrackApplication) requireActivity().getApplication()).getVaxiTrackManager();
        setupRecyclerView();
        populateHeroCard();
        setupListeners();
    }

    private void setupRecyclerView() {
        rosterAdapter = new ChildRosterAdapter();
        binding.recyclerChildren.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerChildren.setAdapter(rosterAdapter);
        // In a real app, this would fetch from VaxiTrackManager
        // For now, let's create some dummy patients
        List<Patient> patients = new java.util.ArrayList<>();
        patients.add(new Patient("P001", "Alice", "Smith", new java.util.Date(), "G001"));
        patients.add(new Patient("P002", "Bob", "Johnson", new java.util.Date(), "G002"));
        rosterAdapter.submitList(patients);
    }

    private void populateHeroCard() {
        // In a real app, this would fetch a featured patient/scheduled dose from VaxiTrackManager
        // For now, let's use a dummy patient
        Patient featuredPatient = new Patient("P001", "Alice", "Smith", new java.util.Date(), "G001");
        if (featuredPatient != null) {
            binding.heroTitle.setText("Immunization Progress");
            binding.heroSubtitle.setText(featuredPatient.getFullName() + " • Age: " + featuredPatient.getAgeInMonths() + " months");
        }
    }

    private void setupListeners() {
        binding.heroCta.setOnClickListener(view -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).navigateToTab(R.id.nav_schedule);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

