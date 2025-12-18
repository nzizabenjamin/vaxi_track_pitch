package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityNotifyChwBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Activity for Admin to send notifications to Community Health Workers (CHW).
 * Supports SMS, Push, and WhatsApp channels.
 */
public class NotifyCHWActivity extends AppCompatActivity {

    private ActivityNotifyChwBinding binding;
    private AuthManager authManager;
    private UserDao userDao;
    private ReminderRepository reminderRepository;
    private List<UserEntity> chwList = new ArrayList<>();
    private List<String> chwNames = new ArrayList<>();

    // Message templates
    private static final String TEMPLATE_OVERDUE = "URGENT: You have overdue children in your area. Please review and follow up immediately. Check the app for details.";
    private static final String TEMPLATE_OUTREACH = "Reminder: Outreach session scheduled for this week. Please prepare your equipment and child roster. Contact admin for any changes.";
    private static final String TEMPLATE_REPORT = "Monthly report deadline approaching. Please submit your immunization data through the app before end of week.";
    private static final String TEMPLATE_MEETING = "Team meeting scheduled for tomorrow at the health center. Attendance is mandatory. Bring your activity reports.";
    private static final String TEMPLATE_VACCINE = "Vaccine stock update required. Please check your remaining doses and submit request if supplies are low.";

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        
        authManager = new AuthManager(this);
        
        // Check if user is admin
        if (!AuthManager.ROLE_ADMIN.equals(authManager.getActiveRole())) {
            Toast.makeText(this, "Access denied. Admin only.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        binding = ActivityNotifyChwBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Notify CHW");
        }

        userDao = AppDatabase.getInstance(this).userDao();
        reminderRepository = new ReminderRepository(this);
        
        setupNotificationTypes();
        setupChannelToggle();
        setupTemplateChips();
        setupListeners();
        loadCHWs();
    }

    private void setupNotificationTypes() {
        String[] types = {
            "General Announcement",
            "Urgent Alert",
            "Reminder",
            "Schedule Update",
            "Training Notice",
            "Report Request"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerNotificationType.setAdapter(adapter);
    }

    private void setupChannelToggle() {
        // Default to SMS
        binding.channelToggle.check(R.id.btnSms);
    }

    private void setupTemplateChips() {
        binding.chipOverdue.setOnClickListener(v -> {
            binding.inputMessage.setText(TEMPLATE_OVERDUE);
            binding.spinnerNotificationType.setSelection(1); // Urgent Alert
        });

        binding.chipOutreach.setOnClickListener(v -> {
            binding.inputMessage.setText(TEMPLATE_OUTREACH);
            binding.spinnerNotificationType.setSelection(3); // Schedule Update
        });

        binding.chipReport.setOnClickListener(v -> {
            binding.inputMessage.setText(TEMPLATE_REPORT);
            binding.spinnerNotificationType.setSelection(5); // Report Request
        });

        binding.chipMeeting.setOnClickListener(v -> {
            binding.inputMessage.setText(TEMPLATE_MEETING);
            binding.spinnerNotificationType.setSelection(4); // Training Notice
        });

        binding.chipVaccine.setOnClickListener(v -> {
            binding.inputMessage.setText(TEMPLATE_VACCINE);
            binding.spinnerNotificationType.setSelection(2); // Reminder
        });
    }

    private void setupListeners() {
        binding.btnSendToSelected.setOnClickListener(v -> sendToSelectedCHW());
        binding.btnSendToAll.setOnClickListener(v -> sendToAllCHWs());
    }

    private void loadCHWs() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<UserEntity> allUsers = userDao.getAllUsers();
                List<UserEntity> chws = new ArrayList<>();
                List<String> names = new ArrayList<>();
                
                for (UserEntity user : allUsers) {
                    if (AuthManager.ROLE_CHW.equals(user.role)) {
                        chws.add(user);
                        names.add(user.name + " (@" + user.username + ")");
                    }
                }
                
                runOnUiThread(() -> {
                    chwList.clear();
                    chwList.addAll(chws);
                    chwNames.clear();
                    chwNames.addAll(names);
                    
                    if (names.isEmpty()) {
                        names.add("No CHWs registered");
                    }
                    
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, names);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerChw.setAdapter(adapter);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading CHWs", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String getSelectedChannel() {
        int checkedId = binding.channelToggle.getCheckedButtonId();
        if (checkedId == R.id.btnSms) return "SMS";
        if (checkedId == R.id.btnPush) return "PUSH";
        if (checkedId == R.id.btnWhatsapp) return "WHATSAPP";
        return "SMS";
    }

    private void sendToSelectedCHW() {
        if (chwList.isEmpty()) {
            Toast.makeText(this, "No CHWs registered", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedIndex = binding.spinnerChw.getSelectedItemPosition();
        if (selectedIndex < 0 || selectedIndex >= chwList.size()) {
            Toast.makeText(this, "Please select a CHW", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = binding.inputMessage.getText() != null ?
            binding.inputMessage.getText().toString().trim() : "";
        if (TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        UserEntity selectedChw = chwList.get(selectedIndex);
        String channel = getSelectedChannel();
        String notificationType = (String) binding.spinnerNotificationType.getSelectedItem();

        sendNotification(selectedChw, channel, notificationType, message);
    }

    private void sendToAllCHWs() {
        if (chwList.isEmpty()) {
            Toast.makeText(this, "No CHWs registered", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = binding.inputMessage.getText() != null ?
            binding.inputMessage.getText().toString().trim() : "";
        if (TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        String channel = getSelectedChannel();
        String notificationType = (String) binding.spinnerNotificationType.getSelectedItem();

        binding.btnSendToAll.setEnabled(false);
        binding.btnSendToAll.setText("Sending...");

        Executors.newSingleThreadExecutor().execute(() -> {
            int successCount = 0;
            for (UserEntity chw : chwList) {
                try {
                    ReminderEntity reminder = createReminder(chw, channel, notificationType, message);
                    reminderRepository.insertReminderSync(reminder);
                    successCount++;
                } catch (Exception e) {
                    android.util.Log.e("NotifyCHW", "Error sending to " + chw.username, e);
                }
            }

            final int finalCount = successCount;
            runOnUiThread(() -> {
                Toast.makeText(this, 
                    "Notification sent to " + finalCount + " CHWs", 
                    Toast.LENGTH_LONG).show();
                binding.btnSendToAll.setEnabled(true);
                binding.btnSendToAll.setText("Send to All CHWs");
                binding.inputMessage.setText("");
            });
        });
    }

    private void sendNotification(UserEntity chw, String channel, String type, String message) {
        binding.btnSendToSelected.setEnabled(false);
        binding.btnSendToSelected.setText("Sending...");

        ReminderEntity reminder = createReminder(chw, channel, type, message);

        reminderRepository.insertReminder(reminder, new ReminderRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    Toast.makeText(NotifyCHWActivity.this,
                        "Notification sent to " + chw.name,
                        Toast.LENGTH_LONG).show();
                    binding.btnSendToSelected.setEnabled(true);
                    binding.btnSendToSelected.setText("Send to Selected");
                    binding.inputMessage.setText("");
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(NotifyCHWActivity.this,
                        "Error: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
                    binding.btnSendToSelected.setEnabled(true);
                    binding.btnSendToSelected.setText("Send to Selected");
                });
            }
        });
    }

    private ReminderEntity createReminder(UserEntity chw, String channel, String type, String message) {
        ReminderEntity reminder = new ReminderEntity();
        reminder.childId = "CHW_NOTIFICATION"; // Special marker for CHW notifications
        reminder.channel = channel;
        reminder.recipient = chw.username;
        reminder.message = "[" + type + "] " + message;
        reminder.status = "sent";
        reminder.scheduledAt = System.currentTimeMillis();
        reminder.sentAt = System.currentTimeMillis();
        return reminder;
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

