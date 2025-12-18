package com.finalprojectgroupae.immunization.data.api;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * Africa's Talking SMS API Service
 * 
 * To use this service, you need:
 * 1. Create an account at https://africastalking.com
 * 2. Get your API Key from the dashboard
 * 3. Create an application and get the username
 * 4. For sandbox testing, use username "sandbox"
 * 
 * Pricing (Rwanda):
 * - SMS: ~2 RWF per message
 * - Bulk discounts available
 */
public interface AfricasTalkingService {

    // Production endpoint
    String BASE_URL = "https://api.africastalking.com/";
    
    // Sandbox endpoint for testing
    String SANDBOX_URL = "https://api.sandbox.africastalking.com/";

    /**
     * Send SMS to one or more recipients
     * 
     * @param apiKey Your Africa's Talking API key
     * @param username Your Africa's Talking username (use "sandbox" for testing)
     * @param to Recipient phone number(s) in international format (+250...)
     *           Multiple numbers can be comma-separated
     * @param message The SMS message content (max 160 chars for 1 SMS)
     * @param from Optional sender ID (must be registered with Africa's Talking)
     * @return SMS send response
     */
    @FormUrlEncoded
    @POST("version1/messaging")
    Call<AfricasTalkingSmsResponse> sendSms(
        @Header("apiKey") String apiKey,
        @Field("username") String username,
        @Field("to") String to,
        @Field("message") String message,
        @Field("from") String from
    );

    /**
     * Send SMS without custom sender ID
     */
    @FormUrlEncoded
    @POST("version1/messaging")
    Call<AfricasTalkingSmsResponse> sendSms(
        @Header("apiKey") String apiKey,
        @Field("username") String username,
        @Field("to") String to,
        @Field("message") String message
    );
}

