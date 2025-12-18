package com.finalprojectgroupae.immunization.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Country codes with phone number validation rules.
 * Contains country name, dial code, flag emoji, and expected digit count.
 */
public class CountryCode {
    public final String name;
    public final String code;        // e.g., "RW" for Rwanda
    public final String dialCode;    // e.g., "+250"
    public final String flag;        // emoji flag
    public final int minDigits;      // minimum phone digits (excluding country code)
    public final int maxDigits;      // maximum phone digits (excluding country code)

    public CountryCode(String name, String code, String dialCode, String flag, int minDigits, int maxDigits) {
        this.name = name;
        this.code = code;
        this.dialCode = dialCode;
        this.flag = flag;
        this.minDigits = minDigits;
        this.maxDigits = maxDigits;
    }

    @Override
    public String toString() {
        return flag + " " + dialCode + " (" + name + ")";
    }

    public String getDisplayText() {
        return flag + " " + dialCode;
    }

    public String getFullDisplay() {
        return flag + " " + name + " (" + dialCode + ")";
    }

    /**
     * Validates a phone number for this country
     * @param phoneNumber The phone number without country code
     * @return true if valid
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return false;
        String cleaned = phoneNumber.replaceAll("[^0-9]", "");
        return cleaned.length() >= minDigits && cleaned.length() <= maxDigits;
    }

    /**
     * Gets the full phone number with country code
     */
    public String getFullPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return dialCode;
        String cleaned = phoneNumber.replaceAll("[^0-9]", "");
        return dialCode + cleaned;
    }

    /**
     * Get list of common countries with their phone codes
     * Prioritizes African countries, especially East Africa
     */
    public static List<CountryCode> getCountryList() {
        List<CountryCode> countries = new ArrayList<>();
        
        // East African Countries (Priority)
        countries.add(new CountryCode("Rwanda", "RW", "+250", "🇷🇼", 9, 9));
        countries.add(new CountryCode("Uganda", "UG", "+256", "🇺🇬", 9, 9));
        countries.add(new CountryCode("Kenya", "KE", "+254", "🇰🇪", 9, 10));
        countries.add(new CountryCode("Tanzania", "TZ", "+255", "🇹🇿", 9, 9));
        countries.add(new CountryCode("Burundi", "BI", "+257", "🇧🇮", 8, 8));
        countries.add(new CountryCode("DR Congo", "CD", "+243", "🇨🇩", 9, 9));
        countries.add(new CountryCode("South Sudan", "SS", "+211", "🇸🇸", 9, 9));
        
        // Other African Countries
        countries.add(new CountryCode("Ethiopia", "ET", "+251", "🇪🇹", 9, 9));
        countries.add(new CountryCode("Nigeria", "NG", "+234", "🇳🇬", 10, 10));
        countries.add(new CountryCode("South Africa", "ZA", "+27", "🇿🇦", 9, 9));
        countries.add(new CountryCode("Ghana", "GH", "+233", "🇬🇭", 9, 9));
        countries.add(new CountryCode("Cameroon", "CM", "+237", "🇨🇲", 9, 9));
        countries.add(new CountryCode("Senegal", "SN", "+221", "🇸🇳", 9, 9));
        countries.add(new CountryCode("Ivory Coast", "CI", "+225", "🇨🇮", 10, 10));
        countries.add(new CountryCode("Zambia", "ZM", "+260", "🇿🇲", 9, 9));
        countries.add(new CountryCode("Zimbabwe", "ZW", "+263", "🇿🇼", 9, 9));
        countries.add(new CountryCode("Malawi", "MW", "+265", "🇲🇼", 9, 9));
        countries.add(new CountryCode("Mozambique", "MZ", "+258", "🇲🇿", 9, 9));
        countries.add(new CountryCode("Angola", "AO", "+244", "🇦🇴", 9, 9));
        countries.add(new CountryCode("Egypt", "EG", "+20", "🇪🇬", 10, 10));
        countries.add(new CountryCode("Morocco", "MA", "+212", "🇲🇦", 9, 9));
        countries.add(new CountryCode("Algeria", "DZ", "+213", "🇩🇿", 9, 9));
        countries.add(new CountryCode("Tunisia", "TN", "+216", "🇹🇳", 8, 8));
        
        // International Countries
        countries.add(new CountryCode("United States", "US", "+1", "🇺🇸", 10, 10));
        countries.add(new CountryCode("United Kingdom", "GB", "+44", "🇬🇧", 10, 10));
        countries.add(new CountryCode("France", "FR", "+33", "🇫🇷", 9, 9));
        countries.add(new CountryCode("Germany", "DE", "+49", "🇩🇪", 10, 11));
        countries.add(new CountryCode("Belgium", "BE", "+32", "🇧🇪", 9, 9));
        countries.add(new CountryCode("Netherlands", "NL", "+31", "🇳🇱", 9, 9));
        countries.add(new CountryCode("Canada", "CA", "+1", "🇨🇦", 10, 10));
        countries.add(new CountryCode("Australia", "AU", "+61", "🇦🇺", 9, 9));
        countries.add(new CountryCode("India", "IN", "+91", "🇮🇳", 10, 10));
        countries.add(new CountryCode("China", "CN", "+86", "🇨🇳", 11, 11));
        countries.add(new CountryCode("Japan", "JP", "+81", "🇯🇵", 10, 10));
        countries.add(new CountryCode("Brazil", "BR", "+55", "🇧🇷", 10, 11));
        countries.add(new CountryCode("UAE", "AE", "+971", "🇦🇪", 9, 9));
        countries.add(new CountryCode("Saudi Arabia", "SA", "+966", "🇸🇦", 9, 9));
        countries.add(new CountryCode("Qatar", "QA", "+974", "🇶🇦", 8, 8));
        
        return countries;
    }

    /**
     * Find country by country code (e.g., "RW")
     */
    public static CountryCode findByCode(String code) {
        for (CountryCode country : getCountryList()) {
            if (country.code.equals(code)) {
                return country;
            }
        }
        return getCountryList().get(0); // Default to Rwanda
    }

    /**
     * Find country by dial code (e.g., "+250")
     */
    public static CountryCode findByDialCode(String dialCode) {
        for (CountryCode country : getCountryList()) {
            if (country.dialCode.equals(dialCode)) {
                return country;
            }
        }
        return getCountryList().get(0); // Default to Rwanda
    }

    /**
     * Get default country (Rwanda)
     */
    public static CountryCode getDefault() {
        return getCountryList().get(0);
    }
}

