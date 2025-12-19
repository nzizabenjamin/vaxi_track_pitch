package com.finalprojectgroupae.immunization;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.databinding.ActivityMainBinding;
import com.finalprojectgroupae.immunization.ui.ChildrenRecordsFragment;
import com.finalprojectgroupae.immunization.ui.DashboardFragment;
import com.finalprojectgroupae.immunization.ui.HomeFragment;
import com.finalprojectgroupae.immunization.ui.ParentDashboardFragment;
import com.finalprojectgroupae.immunization.ui.RemindersFragment;
import com.finalprojectgroupae.immunization.ui.ScheduleFragment;

public class MainActivity extends AppCompatActivity {

    private static final int MENU_ACTION_REGISTER_CHILD = 1001;
    private static final int MENU_ACTION_RECORD_IMMUNIZATION = 1002;
    private static final int MENU_ACTION_MANAGE_APPOINTMENTS = 1003;
    private static final int MENU_ACTION_SEND_COMMUNICATION = 1004;
    private static final int MENU_ACTION_CARE_PLANS = 1005;
    private static final int MENU_ACTION_REPORTING = 1006;
    private static final int MENU_ACTION_REGISTER_CHW = 1007;
    private static final int MENU_ACTION_NOTIFY_CHW = 1008;

    private ActivityMainBinding binding;
    private AuthManager authManager;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context context = com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase);
        if (context != null) {
            super.attachBaseContext(context);
        } else {
            super.attachBaseContext(newBase);
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        authManager = new AuthManager(this);
        if (!authManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setTitle(R.string.app_name);

        // Configure navigation based on user role
        String role = authManager.getActiveRole();
        configureNavigationForRole(role);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Show ParentDashboardFragment for parents, HomeFragment for others
                if (AuthManager.ROLE_PARENT.equals(role)) {
                    openFragment(new ParentDashboardFragment(), ParentDashboardFragment.TAG);
                } else {
                    openFragment(new HomeFragment(), HomeFragment.TAG);
                }
            } else if (id == R.id.nav_notifications) {
                // Children Records tab - shows children records with search and pagination
                openFragment(new ChildrenRecordsFragment(), ChildrenRecordsFragment.TAG);
            } else if (id == R.id.nav_schedule) {
                openFragment(new ScheduleFragment(), ScheduleFragment.TAG);
            } else if (id == R.id.nav_reminders) {
                openFragment(new RemindersFragment(), RemindersFragment.TAG);
            } else if (id == R.id.nav_dashboard) {
                openFragment(new DashboardFragment(), DashboardFragment.TAG);
            } else {
                return false;
            }
            return true;
        });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void openFragment(@NonNull Fragment fragment, @NonNull String tag) {
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment, tag)
                .commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        
        // Add role-specific menu items
        String role = authManager.getActiveRole();
        if (AuthManager.ROLE_CHW.equals(role) || AuthManager.ROLE_ADMIN.equals(role)) {
            menu.add(0, MENU_ACTION_REGISTER_CHILD, 0, "Register Child")
                .setIcon(android.R.drawable.ic_menu_add)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
            menu.add(0, MENU_ACTION_RECORD_IMMUNIZATION, 0, "Record Immunization")
                .setIcon(android.R.drawable.ic_menu_edit)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            menu.add(0, MENU_ACTION_MANAGE_APPOINTMENTS, 0, "Manage Appointments")
                .setIcon(android.R.drawable.ic_menu_my_calendar)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            menu.add(0, MENU_ACTION_SEND_COMMUNICATION, 0, "Send Communication")
                .setIcon(android.R.drawable.ic_menu_send)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            menu.add(0, MENU_ACTION_CARE_PLANS, 0, "Care Plans")
                .setIcon(android.R.drawable.ic_menu_view)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
        
        if (AuthManager.ROLE_ADMIN.equals(role)) {
            menu.add(0, MENU_ACTION_REGISTER_CHW, 0, "Register CHW")
                .setIcon(android.R.drawable.ic_menu_add)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            menu.add(0, MENU_ACTION_NOTIFY_CHW, 0, "Notify CHW")
                .setIcon(android.R.drawable.ic_menu_send)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            menu.add(0, MENU_ACTION_REPORTING, 0, "Reports")
                .setIcon(android.R.drawable.ic_menu_report_image)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
        
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_logout) {
            authManager.logout();
            navigateToLogin();
            return true;
        } else if (id == MENU_ACTION_REGISTER_CHILD) {
            Intent intent = new Intent(this, RegisterChildActivity.class);
            startActivity(intent);
            return true;
        } else if (id == MENU_ACTION_RECORD_IMMUNIZATION) {
            Intent intent = new Intent(this, RecordImmunizationActivity.class);
            startActivity(intent);
            return true;
        } else if (id == MENU_ACTION_MANAGE_APPOINTMENTS) {
            Intent intent = new Intent(this, ManageAppointmentsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == MENU_ACTION_SEND_COMMUNICATION) {
            Intent intent = new Intent(this, SendCommunicationActivity.class);
            startActivity(intent);
            return true;
        } else if (id == MENU_ACTION_CARE_PLANS) {
            Intent intent = new Intent(this, CarePlanActivity.class);
            startActivity(intent);
            return true;
        } else if (id == MENU_ACTION_REGISTER_CHW) {
            Intent intent = new Intent(this, RegisterCHWActivity.class);
            startActivity(intent);
            return true;
        } else if (id == MENU_ACTION_NOTIFY_CHW) {
            Intent intent = new Intent(this, NotifyCHWActivity.class);
            startActivity(intent);
            return true;
        } else if (id == MENU_ACTION_REPORTING) {
            Intent intent = new Intent(this, ReportingActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Configures navigation menu items based on user role.
     * Parents can only see immunization history and reminders.
     * CHW and Admin can see all features.
     */
    private void configureNavigationForRole(String role) {
        if (AuthManager.ROLE_PARENT.equals(role)) {
            // Hide certain navigation items for parents
            binding.bottomNav.getMenu().findItem(R.id.nav_dashboard).setVisible(false);
            binding.bottomNav.getMenu().findItem(R.id.nav_schedule).setVisible(false);
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void navigateToTab(@IdRes int menuItemId) {
        if (binding != null) {
            binding.bottomNav.setSelectedItemId(menuItemId);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}

