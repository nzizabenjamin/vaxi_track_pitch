package com.finalprojectgroupae.immunization;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.databinding.ActivitySettingsBinding;
import com.finalprojectgroupae.immunization.utils.LanguageManager;
import com.finalprojectgroupae.immunization.utils.ThemeManager;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings_title);
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings_container, new SettingsFragment())
                    .commit();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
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

    public static class SettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences, rootKey);

            SwitchPreferenceCompat darkModePreference = findPreference("dark_mode");
            if (darkModePreference != null) {
                // Set initial state based on current theme
                int currentMode = ThemeManager.getThemeMode(requireContext());
                darkModePreference.setChecked(currentMode == AppCompatDelegate.MODE_NIGHT_YES);

                darkModePreference.setOnPreferenceChangeListener((preference, newValue) -> {
                    boolean isDarkMode = (Boolean) newValue;
                    int themeMode = isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
                    ThemeManager.setThemeMode(requireContext(), themeMode);
                    // Recreate activity to apply theme immediately
                    if (getActivity() != null) {
                        getActivity().recreate();
                    }
                    return true;
                });
            }

            Preference systemThemePreference = findPreference("system_theme");
            if (systemThemePreference != null) {
                systemThemePreference.setOnPreferenceClickListener(preference -> {
                    ThemeManager.setThemeMode(requireContext(), AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    if (darkModePreference != null) {
                        darkModePreference.setChecked(false);
                    }
                    // Recreate activity to apply theme immediately
                    if (getActivity() != null) {
                        getActivity().recreate();
                    }
                    return true;
                });
            }

            // Language selection
            Preference languagePreference = findPreference("language");
            if (languagePreference != null) {
                String currentLanguage = LanguageManager.getLanguage(requireContext());
                languagePreference.setSummary(LanguageManager.getLanguageDisplayName(currentLanguage));
                
                languagePreference.setOnPreferenceClickListener(preference -> {
                    showLanguageDialog();
                    return true;
                });
            }

            // SMS Settings (only visible for Admin)
            Preference smsSettingsPreference = findPreference("sms_settings");
            if (smsSettingsPreference != null) {
                AuthManager authManager = new AuthManager(requireContext());
                String role = authManager.getActiveRole();
                
                if (AuthManager.ROLE_ADMIN.equals(role)) {
                    smsSettingsPreference.setVisible(true);
                    smsSettingsPreference.setOnPreferenceClickListener(preference -> {
                        Intent intent = new Intent(requireContext(), SmsSettingsActivity.class);
                        startActivity(intent);
                        return true;
                    });
                } else {
                    smsSettingsPreference.setVisible(false);
                }
            }
        }

        private void showLanguageDialog() {
            String currentLanguage = LanguageManager.getLanguage(requireContext());
            String[] languages = {
                LanguageManager.LANGUAGE_ENGLISH,
                LanguageManager.LANGUAGE_KINYARWANDA,
                LanguageManager.LANGUAGE_FRENCH
            };
            String[] languageNames = {
                LanguageManager.getLanguageDisplayName(LanguageManager.LANGUAGE_ENGLISH),
                LanguageManager.getLanguageDisplayName(LanguageManager.LANGUAGE_KINYARWANDA),
                LanguageManager.getLanguageDisplayName(LanguageManager.LANGUAGE_FRENCH)
            };
            
            int selectedIndex = 0;
            for (int i = 0; i < languages.length; i++) {
                if (languages[i].equals(currentLanguage)) {
                    selectedIndex = i;
                    break;
                }
            }
            
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.settings_language))
                .setSingleChoiceItems(languageNames, selectedIndex, (dialog, which) -> {
                    String selectedLanguage = languages[which];
                    LanguageManager.setLanguage(requireContext(), selectedLanguage);
                    
                    // Update summary
                    Preference languagePreference = findPreference("language");
                    if (languagePreference != null) {
                        languagePreference.setSummary(LanguageManager.getLanguageDisplayName(selectedLanguage));
                    }
                    
                    dialog.dismiss();
                    
                    // Recreate activity to apply language immediately
                    if (getActivity() != null) {
                        getActivity().recreate();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        }
    }
}

