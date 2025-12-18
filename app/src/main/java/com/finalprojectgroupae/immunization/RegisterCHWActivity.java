package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;
import com.finalprojectgroupae.immunization.databinding.ActivityRegisterChwBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Activity for Admin to register Community Health Workers (CHW).
 * Only accessible by users with ROLE_ADMIN.
 */
public class RegisterCHWActivity extends AppCompatActivity {

    private ActivityRegisterChwBinding binding;
    private AuthManager authManager;
    private UserDao userDao;
    private CHWAdapter chwAdapter;
    private List<UserEntity> chwList = new ArrayList<>();

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        
        authManager = new AuthManager(this);
        
        // Check if user is admin
        if (!AuthManager.ROLE_ADMIN.equals(authManager.getActiveRole())) {
            Toast.makeText(this, "Access denied. Admin only.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        binding = ActivityRegisterChwBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Register CHW");
        }

        userDao = AppDatabase.getInstance(this).userDao();
        
        setupRecyclerView();
        setupListeners();
        loadExistingCHWs();
    }

    private void setupRecyclerView() {
        chwAdapter = new CHWAdapter(chwList);
        binding.recyclerChws.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerChws.setAdapter(chwAdapter);
    }

    private void setupListeners() {
        binding.btnRegisterChw.setOnClickListener(v -> registerCHW());
    }

    private void registerCHW() {
        String name = binding.inputChwName.getText() != null ? 
            binding.inputChwName.getText().toString().trim() : "";
        String username = binding.inputChwUsername.getText() != null ? 
            binding.inputChwUsername.getText().toString().trim().toLowerCase() : "";
        String password = binding.inputChwPassword.getText() != null ? 
            binding.inputChwPassword.getText().toString().trim() : "";
        String phone = binding.inputChwPhone.getText() != null ? 
            binding.inputChwPhone.getText().toString().trim() : "";
        String village = binding.inputChwVillage.getText() != null ? 
            binding.inputChwVillage.getText().toString().trim() : "";

        // Validate inputs
        if (TextUtils.isEmpty(name)) {
            binding.inputChwName.setError("Name is required");
            binding.inputChwName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(username)) {
            binding.inputChwUsername.setError("Username is required");
            binding.inputChwUsername.requestFocus();
            return;
        }

        if (username.length() < 3) {
            binding.inputChwUsername.setError("Username must be at least 3 characters");
            binding.inputChwUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.inputChwPassword.setError("Password is required");
            binding.inputChwPassword.requestFocus();
            return;
        }

        if (password.length() < 3) {
            binding.inputChwPassword.setError("Password must be at least 3 characters");
            binding.inputChwPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            binding.inputChwPhone.setError("Phone number is required");
            binding.inputChwPhone.requestFocus();
            return;
        }

        // Show loading
        binding.btnRegisterChw.setEnabled(false);
        binding.btnRegisterChw.setText("Registering...");

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // Check if username already exists
                UserEntity existing = userDao.getUserByUsername(username);
                if (existing != null) {
                    runOnUiThread(() -> {
                        binding.inputChwUsername.setError("Username already exists");
                        binding.inputChwUsername.requestFocus();
                        resetButton();
                    });
                    return;
                }

                // Create the CHW user with additional info in name
                String displayName = "CHW - " + name + " (" + village + ")";
                UserEntity chwUser = new UserEntity(
                    username,
                    displayName,
                    password,
                    AuthManager.ROLE_CHW
                );
                
                userDao.insertUser(chwUser);

                runOnUiThread(() -> {
                    Toast.makeText(this, 
                        "CHW registered successfully!\nUsername: " + username, 
                        Toast.LENGTH_LONG).show();
                    
                    // Clear form
                    binding.inputChwName.setText("");
                    binding.inputChwUsername.setText("");
                    binding.inputChwPassword.setText("");
                    binding.inputChwPhone.setText("");
                    binding.inputChwVillage.setText("");
                    binding.inputChwEmail.setText("");
                    
                    resetButton();
                    loadExistingCHWs();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    resetButton();
                });
            }
        });
    }

    private void resetButton() {
        binding.btnRegisterChw.setEnabled(true);
        binding.btnRegisterChw.setText("Register CHW");
    }

    private void loadExistingCHWs() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<UserEntity> allUsers = userDao.getAllUsers();
                List<UserEntity> chws = new ArrayList<>();
                
                for (UserEntity user : allUsers) {
                    if (AuthManager.ROLE_CHW.equals(user.role)) {
                        chws.add(user);
                    }
                }
                
                runOnUiThread(() -> {
                    chwList.clear();
                    chwList.addAll(chws);
                    chwAdapter.notifyDataSetChanged();
                    
                    binding.chwCount.setText(chws.size() + " CHWs");
                    
                    if (chws.isEmpty()) {
                        binding.emptyChws.setVisibility(View.VISIBLE);
                        binding.recyclerChws.setVisibility(View.GONE);
                    } else {
                        binding.emptyChws.setVisibility(View.GONE);
                        binding.recyclerChws.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading CHWs", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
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

    /**
     * Simple adapter for displaying CHW list
     */
    private static class CHWAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<CHWAdapter.CHWViewHolder> {
        private final List<UserEntity> chws;

        CHWAdapter(List<UserEntity> chws) {
            this.chws = chws;
        }

        @Override
        public CHWViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new CHWViewHolder(view);
        }

        @Override
        public void onBindViewHolder(CHWViewHolder holder, int position) {
            UserEntity chw = chws.get(position);
            holder.text1.setText(chw.name);
            holder.text2.setText("@" + chw.username);
        }

        @Override
        public int getItemCount() {
            return chws.size();
        }

        static class CHWViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            android.widget.TextView text1, text2;

            CHWViewHolder(android.view.View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}

