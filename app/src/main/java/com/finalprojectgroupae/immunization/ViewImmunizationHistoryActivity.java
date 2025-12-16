package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ImmunizationRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityViewImmunizationHistoryBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ImmunizationHistoryAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity for parents to view immunization history.
 * Implements the "View Immunization History" use case.
 */
public class ViewImmunizationHistoryActivity extends AppCompatActivity {

    private ActivityViewImmunizationHistoryBinding binding;
    private ImmunizationRepository immunizationRepository;
    private ChildRepository childRepository;
    private ImmunizationHistoryAdapter adapter;
    private String childId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityViewImmunizationHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Immunization History");
        }

        immunizationRepository = new ImmunizationRepository(this);
        childRepository = new ChildRepository(this);

        childId = getIntent().getStringExtra("childId");

        setupRecyclerView();
        loadImmunizationHistory();
    }

    private void setupRecyclerView() {
        adapter = new ImmunizationHistoryAdapter(new ArrayList<>());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadImmunizationHistory() {
        if (childId == null) {
            Toast.makeText(this, "Child ID not provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load child name
        childRepository.getChildById(childId, new ChildRepository.RepositoryCallback<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity>() {
            @Override
            public void onSuccess(com.finalprojectgroupae.immunization.data.database.entity.ChildEntity child) {
                runOnUiThread(() -> {
                    binding.textChildName.setText(child.name);
                });
            }

            @Override
            public void onError(Exception error) {
                // Continue even if child name fails to load
            }
        });

        // Load immunizations
        immunizationRepository.getImmunizationsByChildId(childId, new ImmunizationRepository.RepositoryCallback<List<ImmunizationEntity>>() {
            @Override
            public void onSuccess(List<ImmunizationEntity> immunizations) {
                runOnUiThread(() -> {
                    List<ImmunizationHistoryItem> items = new ArrayList<>();
                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    
                    for (ImmunizationEntity immunization : immunizations) {
                        ImmunizationHistoryItem item = new ImmunizationHistoryItem();
                        item.vaccineName = immunization.vaccineName;
                        item.administeredDate = sdf.format(new Date(immunization.administeredOn));
                        item.lotNumber = immunization.lotNumber;
                        item.hasAdverseEvent = immunization.adverseEvent;
                        item.adverseEventDescription = immunization.adverseEventDescription;
                        items.add(item);
                    }
                    
                    adapter.updateItems(items);
                    binding.textTotalImmunizations.setText("Total: " + items.size() + " immunizations");
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(ViewImmunizationHistoryActivity.this,
                        "Error loading history: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    public static class ImmunizationHistoryItem {
        public String vaccineName;
        public String administeredDate;
        public String lotNumber;
        public boolean hasAdverseEvent;
        public String adverseEventDescription;
    }
}

