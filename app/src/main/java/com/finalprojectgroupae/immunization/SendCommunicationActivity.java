package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.databinding.ActivitySendCommunicationBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for CHW to send communications/reminders.
 * Implements the "Send Communication" use case.
 */
public class SendCommunicationActivity extends AppCompatActivity {

    private ActivitySendCommunicationBinding binding;
    private ReminderRepository reminderRepository;
    private ChildRepository childRepository;
    private List<String> childNames;
    private List<String> childIds;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySendCommunicationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Send Communication");
        }

        reminderRepository = new ReminderRepository(this);
        childRepository = new ChildRepository(this);

        setupChannelSpinner();
        loadChildren();
        setupListeners();
    }

    private void setupChannelSpinner() {
        String[] channels = {"SMS", "Push", "WhatsApp", "USSD"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, channels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerChannel.setAdapter(adapter);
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
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(SendCommunicationActivity.this,
                        android.R.layout.simple_spinner_item, childNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerChild.setAdapter(adapter);
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(SendCommunicationActivity.this,
                        "Error loading children", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupListeners() {
        binding.btnSend.setOnClickListener(v -> sendCommunication());
    }

    private void sendCommunication() {
        if (binding.spinnerChild.getSelectedItemPosition() == -1) {
            Toast.makeText(this, "Please select a child", Toast.LENGTH_SHORT).show();
            return;
        }

        String channel = (String) binding.spinnerChannel.getSelectedItem();
        if (TextUtils.isEmpty(channel)) {
            Toast.makeText(this, "Please select a channel", Toast.LENGTH_SHORT).show();
            return;
        }

        String recipient = binding.inputRecipient.getText() != null ?
            binding.inputRecipient.getText().toString().trim() : "";
        if (TextUtils.isEmpty(recipient)) {
            Toast.makeText(this, "Please enter recipient", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = binding.inputMessage.getText() != null ?
            binding.inputMessage.getText().toString().trim() : "";
        if (TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please enter message", Toast.LENGTH_SHORT).show();
            return;
        }

        int childIndex = binding.spinnerChild.getSelectedItemPosition();
        String childId = childIds.get(childIndex);

        ReminderEntity reminder = new ReminderEntity();
        reminder.childId = childId;
        reminder.channel = channel;
        reminder.recipient = recipient;
        reminder.message = message;
        reminder.status = "scheduled";
        reminder.scheduledAt = System.currentTimeMillis();
        reminder.sentAt = System.currentTimeMillis();

        reminderRepository.insertReminder(reminder, new ReminderRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    Toast.makeText(SendCommunicationActivity.this,
                        "Communication sent successfully", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(SendCommunicationActivity.this,
                        "Error sending communication: " + error.getMessage(), Toast.LENGTH_SHORT).show();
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
}

