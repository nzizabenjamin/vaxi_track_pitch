package com.finalprojectgroupae.immunization;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityChildDetailBinding;
import com.finalprojectgroupae.immunization.utils.LanguageManager;
import com.finalprojectgroupae.immunization.utils.ThemeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity to display detailed child information including immunization status
 */
public class ChildDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CHILD_ID = "extra_child_id";
    
    private ActivityChildDetailBinding binding;
    private ChildRepository childRepository;

    public static Intent newIntent(Context context, String childId) {
        Intent intent = new Intent(context, ChildDetailActivity.class);
        intent.putExtra(EXTRA_CHILD_ID, childId);
        return intent;
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityChildDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        childRepository = new ChildRepository(this);

        String childId = getIntent().getStringExtra(EXTRA_CHILD_ID);
        if (childId != null) {
            loadChildDetails(childId);
            setupTrackingButton(childId);
        } else {
            finish();
        }
        
        setupImmunizationSchedule();
    }

    /**
     * Sets up the button to open immunization tracking with checkboxes
     */
    private void setupTrackingButton(String childId) {
        binding.btnTrackImmunization.setOnClickListener(v -> {
            Intent intent = new Intent(this, ImmunizationTrackingActivity.class);
            intent.putExtra(ImmunizationTrackingActivity.EXTRA_CHILD_ID, childId);
            startActivity(intent);
        });
    }

    private void loadChildDetails(String childId) {
        childRepository.getChildById(childId, new ChildRepository.RepositoryCallback<ChildEntity>() {
            @Override
            public void onSuccess(ChildEntity child) {
                if (child != null) {
                    runOnUiThread(() -> displayChildDetails(child));
                } else {
                    runOnUiThread(() -> finish());
                }
            }

            @Override
            public void onError(Exception error) {
                android.util.Log.e("ChildDetailActivity", "Error loading child", error);
                runOnUiThread(() -> finish());
            }
        });
    }

    private void displayChildDetails(ChildEntity child) {
        // Set child name and basic info
        binding.childName.setText(child.name != null ? child.name : "Unknown");
        binding.childAge.setText("Age: " + child.months + " months");
        binding.childVillage.setText("Village: " + (child.village != null ? child.village : "Unknown"));
        binding.guardianName.setText(child.caregiver != null ? child.caregiver : "Unknown Guardian");
        
        // Update toolbar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(child.name != null ? child.name : "Child Information");
        }

        // Set immunization status
        if (child.isImmunized) {
            // Child is fully immunized
            binding.statusIcon.setImageResource(R.drawable.ic_nav_dashboard);
            binding.statusIcon.setColorFilter(getResources().getColor(R.color.colorSuccess, null));
            binding.statusText.setText("Fully Immunized ✓");
            binding.statusText.setTextColor(getResources().getColor(R.color.colorSuccess, null));
            binding.statusDetail.setText("All vaccinations have been completed");
            binding.immunizationStatusCard.setCardBackgroundColor(getResources().getColor(R.color.colorSuccess, null));
            binding.statusText.setTextColor(getResources().getColor(R.color.colorOnPrimary, null));
            binding.statusDetail.setTextColor(getResources().getColor(R.color.colorOnPrimary, null));
            binding.statusIcon.setColorFilter(getResources().getColor(R.color.colorOnPrimary, null));
            
            // Hide next immunization card
            binding.nextImmunizationCard.setVisibility(View.GONE);
        } else {
            // Set status based on due date
            String status = child.status != null ? child.status.toLowerCase() : "pending";
            switch (status) {
                case "overdue":
                    binding.statusIcon.setColorFilter(getResources().getColor(R.color.colorError, null));
                    binding.statusText.setText("Immunization Overdue!");
                    binding.statusText.setTextColor(getResources().getColor(R.color.colorError, null));
                    binding.statusDetail.setText("Please visit your health center as soon as possible");
                    break;
                case "due":
                    binding.statusIcon.setColorFilter(getResources().getColor(R.color.colorWarning, null));
                    binding.statusText.setText("Immunization Due");
                    binding.statusText.setTextColor(getResources().getColor(R.color.colorWarning, null));
                    binding.statusDetail.setText("Next vaccination is scheduled");
                    break;
                default:
                    binding.statusIcon.setColorFilter(getResources().getColor(R.color.colorPrimary, null));
                    binding.statusText.setText("Immunization Pending");
                    binding.statusText.setTextColor(getResources().getColor(R.color.colorPrimary, null));
                    binding.statusDetail.setText("Upcoming vaccinations scheduled");
                    break;
            }
            
            // Show next immunization info
            binding.nextImmunizationCard.setVisibility(View.VISIBLE);
            binding.nextVaccine.setText(child.dueVaccine != null ? child.dueVaccine : "TBD");
            
            String dueDate = child.nextImmunizationDate != null ? child.nextImmunizationDate : child.dueDate;
            if (dueDate != null && !dueDate.isEmpty()) {
                binding.nextDate.setText("Due: " + dueDate);
            } else {
                binding.nextDate.setText("Date to be scheduled");
            }
        }
    }

    /**
     * Sets up the standard immunization schedule display
     */
    private void setupImmunizationSchedule() {
        List<ImmunizationItem> schedule = new ArrayList<>();
        schedule.add(new ImmunizationItem("BCG", "At birth", "Tuberculosis protection"));
        schedule.add(new ImmunizationItem("Polio-0", "At birth", "Polio protection"));
        schedule.add(new ImmunizationItem("Penta-1", "6 weeks", "DTP, Hepatitis B, Hib"));
        schedule.add(new ImmunizationItem("Polio-1", "6 weeks", "Polio protection"));
        schedule.add(new ImmunizationItem("PCV-1", "6 weeks", "Pneumococcal"));
        schedule.add(new ImmunizationItem("Rotavirus-1", "6 weeks", "Rotavirus protection"));
        schedule.add(new ImmunizationItem("Penta-2", "10 weeks", "DTP, Hepatitis B, Hib"));
        schedule.add(new ImmunizationItem("Polio-2", "10 weeks", "Polio protection"));
        schedule.add(new ImmunizationItem("PCV-2", "10 weeks", "Pneumococcal"));
        schedule.add(new ImmunizationItem("Rotavirus-2", "10 weeks", "Rotavirus protection"));
        schedule.add(new ImmunizationItem("Penta-3", "14 weeks", "DTP, Hepatitis B, Hib"));
        schedule.add(new ImmunizationItem("Polio-3", "14 weeks", "Polio protection"));
        schedule.add(new ImmunizationItem("PCV-3", "14 weeks", "Pneumococcal"));
        schedule.add(new ImmunizationItem("Measles", "9 months", "Measles protection"));
        schedule.add(new ImmunizationItem("Yellow Fever", "9 months", "Yellow fever protection"));

        ImmunizationScheduleAdapter adapter = new ImmunizationScheduleAdapter(schedule);
        binding.recyclerImmunizations.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerImmunizations.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    /**
     * Data class for immunization schedule items
     */
    static class ImmunizationItem {
        final String vaccine;
        final String timing;
        final String description;

        ImmunizationItem(String vaccine, String timing, String description) {
            this.vaccine = vaccine;
            this.timing = timing;
            this.description = description;
        }
    }

    /**
     * Simple adapter for immunization schedule
     */
    static class ImmunizationScheduleAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<ImmunizationScheduleAdapter.ViewHolder> {
        private final List<ImmunizationItem> items;

        ImmunizationScheduleAdapter(List<ImmunizationItem> items) {
            this.items = items;
        }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            ImmunizationItem item = items.get(position);
            holder.text1.setText(item.vaccine + " - " + item.timing);
            holder.text2.setText(item.description);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            final android.widget.TextView text1;
            final android.widget.TextView text2;

            ViewHolder(android.view.View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}

