package com.finalprojectgroupae.immunization;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.databinding.ActivityWelcomeBinding;
import com.finalprojectgroupae.immunization.utils.LanguageManager;
import com.finalprojectgroupae.immunization.utils.ThemeManager;

/**
 * Welcome/Landing page where users select their role before logging in.
 * 
 * Features:
 * - Role selection cards (Admin, CHW, Parent)
 * - Language selection
 * - Navigates to LoginActivity with pre-selected role
 */
public class WelcomeActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED_ROLE = "selected_role";
    
    private ActivityWelcomeBinding binding;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context context = LanguageManager.applyLanguage(newBase);
        super.attachBaseContext(context != null ? context : newBase);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRoleCards();
        setupLanguageButton();
    }

    private void setupRoleCards() {
        // Admin card click
        binding.cardAdmin.setOnClickListener(v -> {
            navigateToLogin(AuthManager.ROLE_ADMIN);
        });

        // CHW card click
        binding.cardChw.setOnClickListener(v -> {
            navigateToLogin(AuthManager.ROLE_CHW);
        });

        // Parent card click
        binding.cardParent.setOnClickListener(v -> {
            navigateToLogin(AuthManager.ROLE_PARENT);
        });
    }

    private void navigateToLogin(String role) {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(EXTRA_SELECTED_ROLE, role);
        startActivity(intent);
    }

    private void setupLanguageButton() {
        updateLanguageButtonText();
        binding.btnLanguage.setOnClickListener(v -> showLanguageDialog());
    }

    private void updateLanguageButtonText() {
        String currentLanguage = LanguageManager.getLanguage(this);
        String displayName = LanguageManager.getLanguageDisplayName(currentLanguage);
        binding.btnLanguage.setText("🌐 " + displayName);
    }

    private void showLanguageDialog() {
        String currentLanguage = LanguageManager.getLanguage(this);
        String[] languages = {
            LanguageManager.LANGUAGE_ENGLISH,
            LanguageManager.LANGUAGE_KINYARWANDA,
            LanguageManager.LANGUAGE_FRENCH
        };
        String[] languageNames = {
            getString(R.string.language_english),
            getString(R.string.language_kinyarwanda),
            getString(R.string.language_french)
        };

        int selectedIndex = 0;
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(currentLanguage)) {
                selectedIndex = i;
                break;
            }
        }

        new AlertDialog.Builder(this)
            .setTitle(getString(R.string.settings_language))
            .setSingleChoiceItems(languageNames, selectedIndex, (dialog, which) -> {
                String selectedLanguage = languages[which];
                LanguageManager.setLanguage(this, selectedLanguage);
                dialog.dismiss();
                recreate();
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}

