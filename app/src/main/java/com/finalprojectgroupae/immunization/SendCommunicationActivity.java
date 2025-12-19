package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.data.repository.UserRepository;
import com.finalprojectgroupae.immunization.databinding.ActivitySendCommunicationBinding;
import com.finalprojectgroupae.immunization.utils.SmsManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for CHW to send communications/reminders to PARENTS.
 * Communications are sent directly to the parent/guardian of the selected child.
 * Implements the "Send Communication" use case.
 */
public class SendCommunicationActivity extends AppCompatActivity {

    private ActivitySendCommunicationBinding binding;
    private ReminderRepository reminderRepository;
    private ChildRepository childRepository;
    private UserRepository userRepository;
    private List<ChildEntity> childList;
    private List<String> childNames;
    private List<String> childIds;

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySendCommunicationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Send to Parent");
        }

        reminderRepository = new ReminderRepository(this);
        childRepository = new ChildRepository(this);
        userRepository = new UserRepository(this);
        childList = new ArrayList<>();

        setupChannelSpinner();
        loadChildren();
        setupListeners();
        setupMessageTemplates();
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
        
        // Check if a specific childId was passed via Intent
        String preselectedChildId = getIntent().getStringExtra("childId");
        
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> children) {
                runOnUiThread(() -> {
                    childList.clear();
                    childList.addAll(children);
                    int preselectedIndex = -1;
                    
                    for (int i = 0; i < children.size(); i++) {
                        ChildEntity child = children.get(i);
                        childNames.add(child.name);
                        childIds.add(child.id);
                        
                        // Find index of preselected child
                        if (preselectedChildId != null && preselectedChildId.equals(child.id)) {
                            preselectedIndex = i;
                        }
                    }
                    
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(SendCommunicationActivity.this,
                        android.R.layout.simple_spinner_item, childNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerChild.setAdapter(adapter);
                    
                    // Pre-select child if provided
                    if (preselectedIndex >= 0 && preselectedIndex < childList.size()) {
                        binding.spinnerChild.setSelection(preselectedIndex);
                        autoFillParentInfo(childList.get(preselectedIndex));
                    }
                    
                    // Auto-fill parent info when child is selected
                    binding.spinnerChild.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            if (position >= 0 && position < childList.size()) {
                                autoFillParentInfo(childList.get(position));
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {}
                    });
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

    /**
     * Auto-fills parent/guardian information when a child is selected.
     * Looks up the parent by guardianId.
     */
    private void autoFillParentInfo(ChildEntity child) {
        if (child == null) return;
        
        // Try to get parent info from guardianId
        if (child.guardianId != null && !child.guardianId.isEmpty()) {
            userRepository.getUserByUsername(child.guardianId, new UserRepository.RepositoryCallback<UserEntity>() {
                @Override
                public void onSuccess(UserEntity parent) {
                    runOnUiThread(() -> {
                        if (parent != null) {
                            // Set recipient as parent's name
                            binding.inputRecipient.setText(parent.name);
                            // Update hint
                            binding.recipientLayout.setHint("Parent: " + parent.name);
                        } else {
                            // Fallback to caregiver field
                            setRecipientFromCaregiver(child);
                        }
                    });
                }

                @Override
                public void onError(Exception error) {
                    runOnUiThread(() -> setRecipientFromCaregiver(child));
                }
            });
        } else {
            setRecipientFromCaregiver(child);
        }
    }

    private void setRecipientFromCaregiver(ChildEntity child) {
        if (child.caregiver != null && !child.caregiver.isEmpty()) {
            // Caregiver format: "Name|Phone|Email|Address"
            String[] parts = child.caregiver.split("\\|");
            String parentName = parts[0];
            String phone = parts.length > 1 ? parts[1] : "";
            
            binding.inputRecipient.setText(parentName);
            binding.recipientLayout.setHint("Parent: " + parentName);
            
            if (!phone.isEmpty()) {
                // Append phone info if SMS selected
                String channel = (String) binding.spinnerChannel.getSelectedItem();
                if ("SMS".equals(channel) || "WhatsApp".equals(channel)) {
                    binding.inputRecipient.setText(phone);
                }
            }
        }
    }

    private void setupListeners() {
        binding.btnSend.setOnClickListener(v -> sendCommunication());
        
        // Update recipient based on channel type
        binding.spinnerChannel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int childPos = binding.spinnerChild.getSelectedItemPosition();
                if (childPos >= 0 && childPos < childList.size()) {
                    autoFillParentInfo(childList.get(childPos));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * Sets up message templates for common notifications
     */
    private void setupMessageTemplates() {
        // Pre-fill with template
        binding.inputMessage.setText("");
        binding.inputMessage.setHint("Enter message for parent...\n\nExamples:\n" +
            "• Your child's vaccination is due\n" +
            "• Please visit the health center\n" +
            "• Immunization completed successfully");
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
            Toast.makeText(this, "Please enter parent/recipient", Toast.LENGTH_SHORT).show();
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
        ChildEntity child = childList.get(childIndex);

        // Full message with child context
        String fullMessage = "Re: " + child.name + "\n" + message;

        // Disable button while sending
        binding.btnSend.setEnabled(false);
        binding.btnSend.setText("Sending...");

        // If SMS is selected, try to send real SMS first
        if ("SMS".equals(channel)) {
            sendRealSms(recipient, fullMessage, childId, child, channel);
        } else {
            // For other channels, just save to database
            saveReminderToDatabase(childId, child, channel, recipient, fullMessage);
        }
    }

    /**
     * Send real SMS via Africa's Talking API
     */
    private void sendRealSms(String phoneNumber, String message, String childId, 
                             ChildEntity child, String channel) {
        SmsManager smsManager = SmsManager.getInstance(this);
        
        if (!smsManager.isConfigured()) {
            // SMS not configured, show warning and save to database anyway
            Toast.makeText(this, 
                "⚠️ SMS API not configured. Message saved but not sent.\n" +
                "Go to Settings → SMS Settings to configure.", 
                Toast.LENGTH_LONG).show();
            saveReminderToDatabase(childId, child, channel, phoneNumber, message);
            return;
        }

        smsManager.sendSms(phoneNumber, message, new SmsManager.SmsCallback() {
            @Override
            public void onSuccess(String messageId, String cost) {
                runOnUiThread(() -> {
                    Toast.makeText(SendCommunicationActivity.this,
                        "✅ SMS sent successfully!\nCost: " + cost, 
                        Toast.LENGTH_SHORT).show();
                    // Save to database with sent status
                    saveReminderToDatabase(childId, child, channel, phoneNumber, message, "sent", messageId);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(SendCommunicationActivity.this,
                        "❌ SMS failed: " + error + "\nMessage saved locally.", 
                        Toast.LENGTH_LONG).show();
                    // Save to database with failed status
                    saveReminderToDatabase(childId, child, channel, phoneNumber, message, "failed", null);
                });
            }
        });
    }

    /**
     * Save reminder to database (for tracking)
     */
    private void saveReminderToDatabase(String childId, ChildEntity child, String channel, 
                                        String recipient, String message) {
        saveReminderToDatabase(childId, child, channel, recipient, message, "sent", null);
    }

    private void saveReminderToDatabase(String childId, ChildEntity child, String channel, 
                                        String recipient, String message, String status, 
                                        String externalMessageId) {
        ReminderEntity reminder = new ReminderEntity();
        reminder.childId = childId;
        reminder.channel = channel;
        reminder.recipient = recipient;
        reminder.message = message;
        reminder.status = status;
        reminder.scheduledAt = System.currentTimeMillis();
        reminder.sentAt = System.currentTimeMillis();
        
        // Set parent as recipient ID if available
        if (child.guardianId != null) {
            reminder.recipientId = child.guardianId;
        }

        reminderRepository.insertReminder(reminder, new ReminderRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    binding.btnSend.setEnabled(true);
                    binding.btnSend.setText("Send");
                    finish();
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    binding.btnSend.setEnabled(true);
                    binding.btnSend.setText("Send");
                    Toast.makeText(SendCommunicationActivity.this,
                        "Error saving message: " + error.getMessage(), Toast.LENGTH_SHORT).show();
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
