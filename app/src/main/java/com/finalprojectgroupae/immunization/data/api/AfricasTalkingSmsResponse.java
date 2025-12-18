package com.finalprojectgroupae.immunization.data.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Response model for Africa's Talking SMS API
 */
public class AfricasTalkingSmsResponse {

    @SerializedName("SMSMessageData")
    private SmsMessageData smsMessageData;

    public SmsMessageData getSmsMessageData() {
        return smsMessageData;
    }

    public boolean isSuccess() {
        return smsMessageData != null && 
               smsMessageData.getRecipients() != null && 
               !smsMessageData.getRecipients().isEmpty();
    }

    public String getMessage() {
        return smsMessageData != null ? smsMessageData.getMessage() : "Unknown error";
    }

    public static class SmsMessageData {
        @SerializedName("Message")
        private String message;

        @SerializedName("Recipients")
        private List<Recipient> recipients;

        public String getMessage() {
            return message;
        }

        public List<Recipient> getRecipients() {
            return recipients;
        }
    }

    public static class Recipient {
        @SerializedName("statusCode")
        private int statusCode;

        @SerializedName("number")
        private String number;

        @SerializedName("status")
        private String status;

        @SerializedName("cost")
        private String cost;

        @SerializedName("messageId")
        private String messageId;

        public int getStatusCode() {
            return statusCode;
        }

        public String getNumber() {
            return number;
        }

        public String getStatus() {
            return status;
        }

        public String getCost() {
            return cost;
        }

        public String getMessageId() {
            return messageId;
        }

        public boolean isSuccess() {
            // Status codes: 100 = Processed, 101 = Sent, 102 = Queued
            return statusCode >= 100 && statusCode <= 102;
        }
    }
}

