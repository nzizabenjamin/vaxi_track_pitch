package com.finalprojectgroupae.immunization.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;

import com.finalprojectgroupae.immunization.data.api.AfricasTalkingService;
import com.finalprojectgroupae.immunization.data.api.AfricasTalkingSmsResponse;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * SMS Manager for sending real SMS messages via Africa's Talking API
 * 
 * Setup Instructions:
 * 1. Go to https://africastalking.com and create an account
 * 2. Create an application in your dashboard
 * 3. Copy your API Key
 * 4. For testing, use username "sandbox" and sandbox API key
 * 5. For production, use your actual username and live API key
 * 
 * To configure in the app:
 * - Call SmsManager.configure(context, apiKey, username, useSandbox)
 * - Or set values in SharedPreferences under "sms_config"
 */
public class SmsManager {

    private static final String TAG = "SmsManager";
    private static final String PREFS_NAME = "sms_config";
    private static final String KEY_API_KEY = "api_key";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USE_SANDBOX = "use_sandbox";
    private static final String KEY_SENDER_ID = "sender_id";

    private static SmsManager instance;
    private final Context context;
    private AfricasTalkingService apiService;
    private AfricasTalkingService sandboxService;

    private String apiKey;
    private String username;
    private boolean useSandbox = true; // Default to sandbox for safety
    private String senderId = null; // Optional custom sender ID

    public interface SmsCallback {
        void onSuccess(String messageId, String cost);
        void onError(String error);
    }

    private SmsManager(Context context) {
        this.context = context.getApplicationContext();
        loadConfiguration();
        initializeServices();
    }

    public static synchronized SmsManager getInstance(Context context) {
        if (instance == null) {
            instance = new SmsManager(context);
        }
        return instance;
    }

    /**
     * Configure the SMS Manager with Africa's Talking credentials
     * 
     * @param context Application context
     * @param apiKey Your Africa's Talking API key
     * @param username Your Africa's Talking username (or "sandbox" for testing)
     * @param useSandbox Whether to use sandbox environment
     */
    public static void configure(Context context, String apiKey, String username, boolean useSandbox) {
        SmsManager manager = getInstance(context);
        manager.apiKey = apiKey;
        manager.username = username;
        manager.useSandbox = useSandbox;
        manager.saveConfiguration();
        Log.d(TAG, "SMS Manager configured. Sandbox mode: " + useSandbox);
    }

    /**
     * Set a custom sender ID (must be registered with Africa's Talking)
     */
    public void setSenderId(String senderId) {
        this.senderId = senderId;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_SENDER_ID, senderId).apply();
    }

    private void loadConfiguration() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        apiKey = prefs.getString(KEY_API_KEY, "");
        username = prefs.getString(KEY_USERNAME, "sandbox");
        useSandbox = prefs.getBoolean(KEY_USE_SANDBOX, true);
        senderId = prefs.getString(KEY_SENDER_ID, null);
    }

    private void saveConfiguration() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putString(KEY_API_KEY, apiKey)
            .putString(KEY_USERNAME, username)
            .putBoolean(KEY_USE_SANDBOX, useSandbox)
            .apply();
    }

    private void initializeServices() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(logging)
            .build();

        // Production service
        Retrofit productionRetrofit = new Retrofit.Builder()
            .baseUrl(AfricasTalkingService.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build();
        apiService = productionRetrofit.create(AfricasTalkingService.class);

        // Sandbox service
        Retrofit sandboxRetrofit = new Retrofit.Builder()
            .baseUrl(AfricasTalkingService.SANDBOX_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build();
        sandboxService = sandboxRetrofit.create(AfricasTalkingService.class);
    }

    /**
     * Check if SMS is properly configured
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() && 
               username != null && !username.isEmpty();
    }

    /**
     * Send an SMS message
     * 
     * @param phoneNumber Recipient phone number (will be formatted to international format)
     * @param message The message to send
     * @param callback Callback for success/error
     */
    public void sendSms(String phoneNumber, String message, SmsCallback callback) {
        if (!isConfigured()) {
            callback.onError("SMS not configured. Please set up Africa's Talking credentials.");
            return;
        }

        // Format phone number to international format
        String formattedNumber = formatPhoneNumber(phoneNumber);
        if (formattedNumber == null) {
            callback.onError("Invalid phone number format");
            return;
        }

        AfricasTalkingService service = useSandbox ? sandboxService : apiService;
        
        Call<AfricasTalkingSmsResponse> call;
        if (senderId != null && !senderId.isEmpty()) {
            call = service.sendSms(apiKey, username, formattedNumber, message, senderId);
        } else {
            call = service.sendSms(apiKey, username, formattedNumber, message);
        }

        Log.d(TAG, "Sending SMS to: " + formattedNumber);
        Log.d(TAG, "Message: " + message);
        Log.d(TAG, "Using sandbox: " + useSandbox);

        call.enqueue(new Callback<AfricasTalkingSmsResponse>() {
            @Override
            public void onResponse(@NonNull Call<AfricasTalkingSmsResponse> call, 
                                   @NonNull Response<AfricasTalkingSmsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AfricasTalkingSmsResponse smsResponse = response.body();
                    if (smsResponse.isSuccess()) {
                        AfricasTalkingSmsResponse.Recipient recipient = 
                            smsResponse.getSmsMessageData().getRecipients().get(0);
                        Log.d(TAG, "SMS sent successfully. MessageId: " + recipient.getMessageId());
                        callback.onSuccess(recipient.getMessageId(), recipient.getCost());
                    } else {
                        String error = smsResponse.getMessage();
                        Log.e(TAG, "SMS failed: " + error);
                        callback.onError(error);
                    }
                } else {
                    String error = "SMS request failed: " + response.code();
                    Log.e(TAG, error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(@NonNull Call<AfricasTalkingSmsResponse> call, 
                                  @NonNull Throwable t) {
                String error = "Network error: " + t.getMessage();
                Log.e(TAG, error, t);
                callback.onError(error);
            }
        });
    }

    /**
     * Send SMS to multiple recipients
     */
    public void sendBulkSms(String[] phoneNumbers, String message, SmsCallback callback) {
        StringBuilder numbers = new StringBuilder();
        for (int i = 0; i < phoneNumbers.length; i++) {
            String formatted = formatPhoneNumber(phoneNumbers[i]);
            if (formatted != null) {
                if (numbers.length() > 0) numbers.append(",");
                numbers.append(formatted);
            }
        }

        if (numbers.length() == 0) {
            callback.onError("No valid phone numbers provided");
            return;
        }

        // Use the same logic as single SMS
        if (!isConfigured()) {
            callback.onError("SMS not configured");
            return;
        }

        AfricasTalkingService service = useSandbox ? sandboxService : apiService;
        Call<AfricasTalkingSmsResponse> call = service.sendSms(
            apiKey, username, numbers.toString(), message
        );

        call.enqueue(new Callback<AfricasTalkingSmsResponse>() {
            @Override
            public void onResponse(@NonNull Call<AfricasTalkingSmsResponse> call,
                                   @NonNull Response<AfricasTalkingSmsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AfricasTalkingSmsResponse smsResponse = response.body();
                    if (smsResponse.isSuccess()) {
                        int count = smsResponse.getSmsMessageData().getRecipients().size();
                        callback.onSuccess(count + " messages sent", "");
                    } else {
                        callback.onError(smsResponse.getMessage());
                    }
                } else {
                    callback.onError("Bulk SMS failed: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<AfricasTalkingSmsResponse> call,
                                  @NonNull Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    /**
     * Format phone number to international format (+250...)
     */
    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return null;
        }

        // Remove spaces, dashes, and other formatting
        String cleaned = phoneNumber.replaceAll("[\\s\\-\\(\\)]", "");

        // Already in international format
        if (cleaned.startsWith("+")) {
            return cleaned;
        }

        // Starts with country code without +
        if (cleaned.startsWith("250") && cleaned.length() >= 12) {
            return "+" + cleaned;
        }

        // Local Rwanda number (starts with 07 or 78, etc.)
        if (cleaned.startsWith("07") || cleaned.startsWith("78") || 
            cleaned.startsWith("79") || cleaned.startsWith("72") || 
            cleaned.startsWith("73")) {
            return "+25" + cleaned;
        }

        // Just digits, assume Rwanda
        if (cleaned.length() == 9 && (cleaned.startsWith("7"))) {
            return "+250" + cleaned;
        }

        // Return as-is with + prefix
        if (cleaned.length() >= 10) {
            return "+" + cleaned;
        }

        return null;
    }

    /**
     * Get current configuration status for debugging
     */
    public String getConfigurationStatus() {
        StringBuilder status = new StringBuilder();
        status.append("SMS Configuration:\n");
        status.append("- Configured: ").append(isConfigured()).append("\n");
        status.append("- Username: ").append(username).append("\n");
        status.append("- Sandbox Mode: ").append(useSandbox).append("\n");
        status.append("- Sender ID: ").append(senderId != null ? senderId : "Default").append("\n");
        status.append("- API Key: ").append(apiKey != null && !apiKey.isEmpty() ? "Set" : "Not set");
        return status.toString();
    }
}

