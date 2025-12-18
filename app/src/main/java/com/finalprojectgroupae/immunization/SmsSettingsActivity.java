package com.finalprojectgroupae.immunization;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.databinding.ActivitySmsSettingsBinding;
import com.finalprojectgroupae.immunization.utils.SmsManager;

/**
 * Activity for configuring Africa's Talking SMS API credentials
 * 
 * Only accessible by Admin users
 */
public class SmsSettingsActivity extends AppCompatActivity {

    private ActivitySmsSettingsBinding binding;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context context = com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase);
        super.attachBaseContext(context != null ? context : newBase);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySmsSettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("SMS Configuration");
        }

        loadCurrentSettings();
        setupListeners();
    }

    private void loadCurrentSettings() {
        SharedPreferences prefs = getSharedPreferences("sms_config", MODE_PRIVATE);
        
        String apiKey = prefs.getString("api_key", "");
        String username = prefs.getString("username", "sandbox");
        boolean useSandbox = prefs.getBoolean("use_sandbox", true);
        String senderId = prefs.getString("sender_id", "");

        binding.inputApiKey.setText(apiKey);
        binding.inputUsername.setText(username);
        binding.switchSandbox.setChecked(useSandbox);
        binding.inputSenderId.setText(senderId);

        updateStatusText();
    }

    private void setupListeners() {
        binding.btnSave.setOnClickListener(v -> saveSettings());
        binding.btnTestSms.setOnClickListener(v -> sendTestSms());
        
        binding.switchSandbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                binding.sandboxHint.setText("🧪 Using SANDBOX - SMS won't be delivered to real phones");
            } else {
                binding.sandboxHint.setText("⚠️ Using PRODUCTION - Real SMS will be sent and charged");
            }
        });

        binding.btnHelp.setOnClickListener(v -> showHelpDialog());
    }

    private void saveSettings() {
        String apiKey = binding.inputApiKey.getText().toString().trim();
        String username = binding.inputUsername.getText().toString().trim();
        boolean useSandbox = binding.switchSandbox.isChecked();
        String senderId = binding.inputSenderId.getText().toString().trim();

        if (apiKey.isEmpty()) {
            binding.apiKeyLayout.setError("API Key is required");
            return;
        }
        if (username.isEmpty()) {
            binding.usernameLayout.setError("Username is required");
            return;
        }

        // Save using SmsManager
        SmsManager.configure(this, apiKey, username, useSandbox);
        
        // Save sender ID separately
        if (!senderId.isEmpty()) {
            SmsManager.getInstance(this).setSenderId(senderId);
        }

        Toast.makeText(this, "SMS settings saved successfully!", Toast.LENGTH_SHORT).show();
        updateStatusText();
    }

    private void sendTestSms() {
        String testPhone = binding.inputTestPhone.getText().toString().trim();
        
        if (testPhone.isEmpty()) {
            binding.testPhoneLayout.setError("Enter a phone number to test");
            return;
        }

        binding.btnTestSms.setEnabled(false);
        binding.btnTestSms.setText("Sending...");

        SmsManager smsManager = SmsManager.getInstance(this);
        
        if (!smsManager.isConfigured()) {
            Toast.makeText(this, "Please save your settings first", Toast.LENGTH_SHORT).show();
            binding.btnTestSms.setEnabled(true);
            binding.btnTestSms.setText("Send Test SMS");
            return;
        }

        String testMessage = "Test SMS from Immunization Tracker App. If you received this, SMS is working! 🎉";
        
        smsManager.sendSms(testPhone, testMessage, new SmsManager.SmsCallback() {
            @Override
            public void onSuccess(String messageId, String cost) {
                runOnUiThread(() -> {
                    binding.btnTestSms.setEnabled(true);
                    binding.btnTestSms.setText("Send Test SMS");
                    Toast.makeText(SmsSettingsActivity.this, 
                        "✅ Test SMS sent successfully!\nMessage ID: " + messageId + "\nCost: " + cost, 
                        Toast.LENGTH_LONG).show();
                    binding.statusText.setText("✅ SMS is working! Last test successful.");
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    binding.btnTestSms.setEnabled(true);
                    binding.btnTestSms.setText("Send Test SMS");
                    Toast.makeText(SmsSettingsActivity.this, 
                        "❌ Test failed: " + error, 
                        Toast.LENGTH_LONG).show();
                    binding.statusText.setText("❌ Last test failed: " + error);
                });
            }
        });
    }

    private void updateStatusText() {
        SmsManager smsManager = SmsManager.getInstance(this);
        binding.statusText.setText(smsManager.getConfigurationStatus());
    }

    private void showHelpDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("How to Set Up Africa's Talking")
            .setMessage(
                "1. Go to https://africastalking.com\n\n" +
                "2. Create a free account\n\n" +
                "3. In your dashboard, create an 'Application'\n\n" +
                "4. Go to Settings → API Key and copy your key\n\n" +
                "5. For testing:\n" +
                "   - Username: sandbox\n" +
                "   - Use sandbox API key\n" +
                "   - Enable 'Use Sandbox' switch\n\n" +
                "6. For production:\n" +
                "   - Use your app username\n" +
                "   - Use production API key\n" +
                "   - Disable 'Use Sandbox' switch\n" +
                "   - Add credits to your account\n\n" +
                "Pricing (Rwanda): ~2 RWF per SMS"
            )
            .setPositiveButton("Got it", null)
            .setNeutralButton("Open Website", (dialog, which) -> {
                android.content.Intent browserIntent = new android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://africastalking.com")
                );
                startActivity(browserIntent);
            })
            .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

