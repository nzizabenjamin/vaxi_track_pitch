package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.repository.AppointmentRepository;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ImmunizationRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityReportingBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity for Health Officer to view coverage reports and analytics.
 * Implements the "Reporting" use case from the DFD.
 */
public class ReportingActivity extends AppCompatActivity {

    private ActivityReportingBinding binding;
    private ChildRepository childRepository;
    private ImmunizationRepository immunizationRepository;
    private AppointmentRepository appointmentRepository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityReportingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Coverage Reports");
        }

        childRepository = new ChildRepository(this);
        immunizationRepository = new ImmunizationRepository(this);
        appointmentRepository = new AppointmentRepository(this);

        loadStatistics();
    }

    private void loadStatistics() {
        // Load total children
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity>>() {
            @Override
            public void onSuccess(List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity> children) {
                runOnUiThread(() -> {
                    int totalChildren = children.size();
                    binding.textTotalChildren.setText(String.valueOf(totalChildren));
                    
                    // Count by status
                    int dueCount = 0;
                    int overdueCount = 0;
                    int upToDateCount = 0;
                    
                    for (com.finalprojectgroupae.immunization.data.database.entity.ChildEntity child : children) {
                        if ("DUE".equalsIgnoreCase(child.status)) {
                            dueCount++;
                        } else if ("OVERDUE".equalsIgnoreCase(child.status)) {
                            overdueCount++;
                        } else {
                            upToDateCount++;
                        }
                    }
                    
                    binding.textDueCount.setText(String.valueOf(dueCount));
                    binding.textOverdueCount.setText(String.valueOf(overdueCount));
                    binding.textUpToDateCount.setText(String.valueOf(upToDateCount));
                    
                    // Calculate coverage percentage
                    if (totalChildren > 0) {
                        double coverage = ((double) upToDateCount / totalChildren) * 100;
                        binding.textCoveragePercentage.setText(String.format(Locale.getDefault(), "%.1f%%", coverage));
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(ReportingActivity.this,
                        "Error loading statistics", Toast.LENGTH_SHORT).show();
                });
            }
        });

        // Load total immunizations
        immunizationRepository.getAllImmunizations(new ImmunizationRepository.RepositoryCallback<List<com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity>>() {
            @Override
            public void onSuccess(List<com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity> immunizations) {
                runOnUiThread(() -> {
                    binding.textTotalImmunizations.setText(String.valueOf(immunizations.size()));
                });
            }

            @Override
            public void onError(Exception error) {
                // Handle error silently
            }
        });

        // Load total appointments
        appointmentRepository.getAllAppointments(new AppointmentRepository.RepositoryCallback<List<com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity>>() {
            @Override
            public void onSuccess(List<com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity> appointments) {
                runOnUiThread(() -> {
                    binding.textTotalAppointments.setText(String.valueOf(appointments.size()));
                    
                    // Count scheduled appointments
                    int scheduledCount = 0;
                    for (com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity appointment : appointments) {
                        if ("scheduled".equalsIgnoreCase(appointment.status)) {
                            scheduledCount++;
                        }
                    }
                    binding.textScheduledAppointments.setText(String.valueOf(scheduledCount));
                });
            }

            @Override
            public void onError(Exception error) {
                // Handle error silently
            }
        });

        // Set report generation date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
        binding.textReportDate.setText("Generated: " + sdf.format(new Date()));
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
}

