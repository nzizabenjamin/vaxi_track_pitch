package com.finalprojectgroupae.immunization;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity;
import com.finalprojectgroupae.immunization.data.repository.AppointmentRepository;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityManageAppointmentsBinding;
import com.finalprojectgroupae.immunization.ui.adapters.AppointmentAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity for CHW to manage appointments.
 * Implements the "Manage Appointments" use case.
 */
public class ManageAppointmentsActivity extends AppCompatActivity {

    private ActivityManageAppointmentsBinding binding;
    private AppointmentRepository appointmentRepository;
    private ChildRepository childRepository;
    private AppointmentAdapter adapter;
    private List<String> childNames;
    private List<String> childIds;
    private Calendar selectedDateTime;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityManageAppointmentsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Manage Appointments");
        }

        appointmentRepository = new AppointmentRepository(this);
        childRepository = new ChildRepository(this);
        selectedDateTime = Calendar.getInstance();

        setupModeSpinner();
        setupRecyclerView();
        loadChildren();
        loadAppointments();
        setupListeners();
    }

    private void setupModeSpinner() {
        String[] modes = {"Outreach team", "Facility visit", "Logistics"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, modes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerMode.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        adapter = new AppointmentAdapter();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadChildren() {
        childNames = new ArrayList<>();
        childIds = new ArrayList<>();
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity>>() {
            @Override
            public void onSuccess(List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity> children) {
                runOnUiThread(() -> {
                    for (com.finalprojectgroupae.immunization.data.database.entity.ChildEntity child : children) {
                        childNames.add(child.name);
                        childIds.add(child.id);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(ManageAppointmentsActivity.this,
                        android.R.layout.simple_spinner_item, childNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerChild.setAdapter(adapter);
                });
            }

            @Override
            public void onError(Exception error) {
                // Handle error
            }
        });
    }

    private void loadAppointments() {
        appointmentRepository.getAllAppointments(new AppointmentRepository.RepositoryCallback<List<AppointmentEntity>>() {
            @Override
            public void onSuccess(List<AppointmentEntity> appointments) {
                runOnUiThread(() -> {
                    List<com.finalprojectgroupae.immunization.data.model.Appointment> items = new ArrayList<>();
                    SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                    
                    for (AppointmentEntity entity : appointments) {
                        String dateStr = dateFormat.format(new Date(entity.dateTime));
                        String timeStr = timeFormat.format(new Date(entity.dateTime));
                        int modeColorRes = entity.modeColorRes != 0 ? entity.modeColorRes : getModeColorRes(entity.mode);
                        
                        com.finalprojectgroupae.immunization.data.model.Appointment appointment = 
                            new com.finalprojectgroupae.immunization.data.model.Appointment(
                                entity.title != null ? entity.title : "",
                                entity.location != null ? entity.location : "",
                                dateStr,
                                timeStr,
                                entity.mode != null ? entity.mode : "",
                                modeColorRes
                            );
                        items.add(appointment);
                    }
                    
                    adapter.submitList(items);
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(ManageAppointmentsActivity.this,
                        "Error loading appointments", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupListeners() {
        binding.btnSelectDate.setOnClickListener(v -> showDatePicker());
        binding.btnSelectTime.setOnClickListener(v -> showTimePicker());
        binding.btnCreate.setOnClickListener(v -> createAppointment());
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                selectedDateTime.set(Calendar.YEAR, year);
                selectedDateTime.set(Calendar.MONTH, month);
                selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateTimeDisplay();
            },
            selectedDateTime.get(Calendar.YEAR),
            selectedDateTime.get(Calendar.MONTH),
            selectedDateTime.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog dialog = new TimePickerDialog(this,
            (view, hourOfDay, minute) -> {
                selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedDateTime.set(Calendar.MINUTE, minute);
                updateDateTimeDisplay();
            },
            selectedDateTime.get(Calendar.HOUR_OF_DAY),
            selectedDateTime.get(Calendar.MINUTE),
            false);
        dialog.show();
    }

    private void updateDateTimeDisplay() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        binding.textSelectedDate.setText(dateFormat.format(selectedDateTime.getTime()));
        binding.textSelectedTime.setText(timeFormat.format(selectedDateTime.getTime()));
    }

    private void createAppointment() {
        if (binding.spinnerChild.getSelectedItemPosition() == -1) {
            Toast.makeText(this, "Please select a child", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = binding.inputTitle.getText() != null ?
            binding.inputTitle.getText().toString().trim() : "";
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Please enter appointment title", Toast.LENGTH_SHORT).show();
            return;
        }

        String location = binding.inputLocation.getText() != null ?
            binding.inputLocation.getText().toString().trim() : "";
        if (TextUtils.isEmpty(location)) {
            Toast.makeText(this, "Please enter location", Toast.LENGTH_SHORT).show();
            return;
        }

        String mode = (String) binding.spinnerMode.getSelectedItem();
        int childIndex = binding.spinnerChild.getSelectedItemPosition();
        String childId = childIds.get(childIndex);

        AppointmentEntity appointment = new AppointmentEntity();
        appointment.childId = childId;
        appointment.title = title;
        appointment.location = location;
        appointment.dateTime = selectedDateTime.getTimeInMillis();
        appointment.mode = mode;
        appointment.modeColorRes = getModeColorRes(mode);
        appointment.status = "scheduled";

        appointmentRepository.insertAppointment(appointment, new AppointmentRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    Toast.makeText(ManageAppointmentsActivity.this,
                        "Appointment created successfully", Toast.LENGTH_SHORT).show();
                    loadAppointments();
                    clearForm();
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(ManageAppointmentsActivity.this,
                        "Error creating appointment: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void clearForm() {
        binding.inputTitle.setText("");
        binding.inputLocation.setText("");
        selectedDateTime = Calendar.getInstance();
        updateDateTimeDisplay();
    }

    /**
     * Determines the color resource ID based on the appointment mode.
     * Matches the logic from DemoDataProvider.
     */
    private int getModeColorRes(String mode) {
        if (mode == null) {
            return R.color.colorPrimary;
        }
        switch (mode.toLowerCase()) {
            case "outreach team":
                return R.color.colorPrimary;
            case "facility visit":
                return R.color.colorSecondary;
            case "logistics":
                return R.color.colorAccent;
            default:
                return R.color.colorPrimary;
        }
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

