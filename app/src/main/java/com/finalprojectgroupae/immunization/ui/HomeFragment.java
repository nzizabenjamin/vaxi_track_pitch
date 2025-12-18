package com.finalprojectgroupae.immunization.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.MainActivity;
import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.DemoDataProvider;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.model.Child;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.databinding.FragmentHomeBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ChildRosterAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HomeFragment extends Fragment {

    public static final String TAG = "HomeFragment";

    private FragmentHomeBinding binding;
    private ChildRosterAdapter rosterAdapter;
    private ChildRepository childRepository;
    private List<Child> allChildren = new ArrayList<>(); // Store all children for filtering

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        childRepository = new ChildRepository(requireContext());
        setupRecyclerView();
        setupSearchBox();
        loadChildrenFromDatabase();
        setupListeners();
    }

    private void setupRecyclerView() {
        rosterAdapter = new ChildRosterAdapter();
        binding.recyclerChildren.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerChildren.setAdapter(rosterAdapter);
    }

    /**
     * Sets up the search box to filter children by name
     */
    private void setupSearchBox() {
        binding.searchChildren.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterChildren(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Filters the children list based on search query
     */
    private void filterChildren(String query) {
        if (query == null || query.trim().isEmpty()) {
            rosterAdapter.submitList(new ArrayList<>(allChildren));
            return;
        }

        String lowerQuery = query.toLowerCase().trim();
        List<Child> filteredList = new ArrayList<>();
        
        for (Child child : allChildren) {
            // Search by name, village, or caregiver
            if (child.getName().toLowerCase().contains(lowerQuery) ||
                child.getVillage().toLowerCase().contains(lowerQuery) ||
                child.getCaregiver().toLowerCase().contains(lowerQuery)) {
                filteredList.add(child);
            }
        }
        
        rosterAdapter.submitList(filteredList);
    }

    /**
     * Loads children from the Room database.
     * Sorts by registration date (newest first).
     * Falls back to demo data if database is empty.
     */
    private void loadChildrenFromDatabase() {
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> result) {
                if (getActivity() == null || binding == null) return;
                
                getActivity().runOnUiThread(() -> {
                    if (result != null && !result.isEmpty()) {
                        // Sort by createdAt (newest first) - newly registered children at top
                        Collections.sort(result, new Comparator<ChildEntity>() {
                            @Override
                            public int compare(ChildEntity c1, ChildEntity c2) {
                                // Descending order (newest first)
                                return Long.compare(c2.createdAt, c1.createdAt);
                            }
                        });

                        // Convert entities to model objects
                        allChildren.clear();
                        for (ChildEntity entity : result) {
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
                            allChildren.add(child);
                        }
                        rosterAdapter.submitList(new ArrayList<>(allChildren));
                        if (!allChildren.isEmpty()) {
                            populateHeroCard(allChildren.get(0));
                        }
                    } else {
                        // Use demo data as fallback
                        List<Child> demoChildren = DemoDataProvider.getPriorityChildren();
                        allChildren.clear();
                        allChildren.addAll(demoChildren);
                        rosterAdapter.submitList(new ArrayList<>(allChildren));
                        Child featured = DemoDataProvider.getFeaturedChild();
                        if (featured != null) {
                            populateHeroCard(featured);
                        }
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                if (getActivity() == null || binding == null) return;
                
                android.util.Log.e(TAG, "Error loading children", error);
                getActivity().runOnUiThread(() -> {
                    // Use demo data as fallback on error
                    List<Child> demoChildren = DemoDataProvider.getPriorityChildren();
                    allChildren.clear();
                    allChildren.addAll(demoChildren);
                    rosterAdapter.submitList(new ArrayList<>(allChildren));
                    Child featured = DemoDataProvider.getFeaturedChild();
                    if (featured != null) {
                        populateHeroCard(featured);
                    }
                });
            }
        });
    }

    private void populateHeroCard(Child featured) {
        if (binding == null || featured == null) return;
        binding.heroTitle.setText(featured.getVillage() + " outreach");
        binding.heroSubtitle.setText(featured.getName() + " • " + featured.getDueVaccine());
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
