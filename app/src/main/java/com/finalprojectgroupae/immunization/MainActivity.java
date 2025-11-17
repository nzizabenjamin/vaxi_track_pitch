package com.finalprojectgroupae.immunization;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.finalprojectgroupae.immunization.databinding.ActivityMainBinding;
import com.finalprojectgroupae.immunization.ui.ChildDetailFragment;
import com.finalprojectgroupae.immunization.ui.DashboardFragment;
import com.finalprojectgroupae.immunization.ui.HomeFragment;
import com.finalprojectgroupae.immunization.ui.RemindersFragment;
import com.finalprojectgroupae.immunization.ui.ScheduleFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setTitle(R.string.app_name);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                openFragment(new HomeFragment(), HomeFragment.TAG);
            } else if (id == R.id.nav_child_detail) {
                openFragment(new ChildDetailFragment(), ChildDetailFragment.TAG);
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
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}

