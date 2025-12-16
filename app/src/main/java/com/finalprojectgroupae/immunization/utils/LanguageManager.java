package com.finalprojectgroupae.immunization.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import java.util.Locale;

public class LanguageManager {
    private static final String PREFS_NAME = "language_prefs";
    private static final String KEY_LANGUAGE = "language";
    
    public static final String LANGUAGE_ENGLISH = "en";
    public static final String LANGUAGE_KINYARWANDA = "rw";
    public static final String LANGUAGE_FRENCH = "fr";
    
    /**
     * Applies the saved language preference to the context.
     */
    public static void applyLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String language = prefs.getString(KEY_LANGUAGE, LANGUAGE_ENGLISH);
        setLocale(context, language);
    }
    
    /**
     * Sets the language and saves it to preferences.
     */
    public static void setLanguage(Context context, String languageCode) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply();
        setLocale(context, languageCode);
    }
    
    /**
     * Gets the current language preference.
     */
    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANGUAGE_ENGLISH);
    }
    
    /**
     * Sets the locale for the given context.
     */
    private static void setLocale(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
        } else {
            configuration.locale = locale;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        }
    }
    
    /**
     * Updates the configuration context with the selected language.
     * This should be called before setContentView in activities.
     */
    public static Context updateContext(Context context) {
        String language = getLanguage(context);
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
            return context.createConfigurationContext(configuration);
        } else {
            configuration.locale = locale;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            return context;
        }
    }
    
    /**
     * Gets the display name for a language code.
     */
    public static String getLanguageDisplayName(String languageCode) {
        switch (languageCode) {
            case LANGUAGE_KINYARWANDA:
                return "Ikinyarwanda";
            case LANGUAGE_FRENCH:
                return "Français";
            case LANGUAGE_ENGLISH:
            default:
                return "English";
        }
    }
}

