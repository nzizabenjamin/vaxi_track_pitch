package com.finalprojectgroupae.immunization.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.ChildDetailActivity;
import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.databinding.FragmentChildrenRecordsBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ChildRecordsAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment for displaying children records with search, pagination, and role-based filtering.
 * - Admin/CHW: Shows all children
 * - Parent/Guardian: Shows only their child's record
 */
public class ChildrenRecordsFragment extends Fragment {

    public static final String TAG = "ChildrenRecordsFragment";

    private FragmentChildrenRecordsBinding binding;
    private ChildRecordsAdapter adapter;
    private ChildRepository childRepository;
    private AuthManager authManager;
    
    private List<ChildEntity> allChildren = new ArrayList<>();
    private List<ChildEntity> filteredChildren = new ArrayList<>();
    private String currentSearchQuery = "";
    
    // Pagination settings
    private static final int PAGE_SIZE = 20;
    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean hasMoreData = true;
    
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChildrenRecordsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        authManager = new AuthManager(requireContext());
        childRepository = new ChildRepository(requireContext());
        
        setupRecyclerView();
        setupSearch();
        
        // First sync from cloud to get latest data from all devices
        syncFromCloudThenLoad();
    }

    /**
     * Syncs from cloud first, then loads children
     */
    private void syncFromCloudThenLoad() {
        binding.loadingProgress.setVisibility(View.VISIBLE);
        
        // Sync from cloud to get data created on other devices
        childRepository.syncFromCloud(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> result) {
                handler.post(() -> {
                    binding.loadingProgress.setVisibility(View.GONE);
                    // Now load children (which will include cloud data)
                    loadChildren();
                });
            }

            @Override
            public void onError(Exception error) {
                handler.post(() -> {
                    binding.loadingProgress.setVisibility(View.GONE);
                    // Still load local data even if cloud sync fails
                    loadChildren();
                });
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new ChildRecordsAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.recyclerChildren.setLayoutManager(layoutManager);
        binding.recyclerChildren.setAdapter(adapter);
        
        // Set click listener for child items
        adapter.setOnChildClickListener(child -> {
            Intent intent = ChildDetailActivity.newIntent(requireContext(), child.id);
            startActivity(intent);
        });
        
        // Pagination: Load more when scrolling near bottom
        binding.recyclerChildren.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager == null) return;
                
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                
                // Load more when user scrolls to last 5 items
                if (!isLoading && hasMoreData && 
                    (firstVisibleItemPosition + visibleItemCount) >= (totalItemCount - 5)) {
                    loadMoreChildren();
                }
            }
        });
    }

    private void setupSearch() {
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || 
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                performSearch(binding.searchEditText.getText().toString());
                hideKeyboard();
                return true;
            }
            return false;
        });
        
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Cancel previous search
                if (searchRunnable != null) {
                    handler.removeCallbacks(searchRunnable);
                }
                
                // Debounce search - wait 300ms after user stops typing
                searchRunnable = () -> performSearch(s.toString());
                handler.postDelayed(searchRunnable, 300);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void performSearch(String query) {
        currentSearchQuery = query != null ? query.trim() : "";
        currentPage = 0;
        hasMoreData = true;
        filterAndDisplayChildren();
    }

    private void loadChildren() {
        String role = authManager.getActiveRole();
        String username = authManager.getActiveUsername();
        
        if (role == null) {
            showEmptyState();
            return;
        }
        
        binding.loadingProgress.setVisibility(View.VISIBLE);
        
        if (AuthManager.ROLE_PARENT.equals(role) || AuthManager.ROLE_HEALTH_OFFICER.equals(role)) {
            // For parents/guardians, show only their child
            if (username != null) {
                childRepository.getChildByGuardianId(username, new ChildRepository.RepositoryCallback<ChildEntity>() {
                    @Override
                    public void onSuccess(ChildEntity result) {
                        handler.post(() -> {
                            binding.loadingProgress.setVisibility(View.GONE);
                            if (result != null) {
                                allChildren.clear();
                                allChildren.add(result);
                                filterAndDisplayChildren();
                            } else {
                                // Try getting children by guardian ID (plural)
                                childRepository.getChildrenByGuardianId(username, new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
                                    @Override
                                    public void onSuccess(List<ChildEntity> results) {
                                        handler.post(() -> {
                                            binding.loadingProgress.setVisibility(View.GONE);
                                            allChildren.clear();
                                            if (results != null) {
                                                allChildren.addAll(results);
                                            }
                                            filterAndDisplayChildren();
                                        });
                                    }

                                    @Override
                                    public void onError(Exception error) {
                                        handler.post(() -> {
                                            binding.loadingProgress.setVisibility(View.GONE);
                                            showEmptyState();
                                        });
                                    }
                                });
                            }
                        });
                    }

                    @Override
                    public void onError(Exception error) {
                        handler.post(() -> {
                            binding.loadingProgress.setVisibility(View.GONE);
                            showEmptyState();
                        });
                    }
                });
            } else {
                binding.loadingProgress.setVisibility(View.GONE);
                showEmptyState();
            }
        } else {
            // For Admin/CHW, show all children
            childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
                @Override
                public void onSuccess(List<ChildEntity> result) {
                    handler.post(() -> {
                        binding.loadingProgress.setVisibility(View.GONE);
                        allChildren.clear();
                        if (result != null) {
                            allChildren.addAll(result);
                        }
                        filterAndDisplayChildren();
                    });
                }

                @Override
                public void onError(Exception error) {
                    handler.post(() -> {
                        binding.loadingProgress.setVisibility(View.GONE);
                        showEmptyState();
                        android.util.Log.e(TAG, "Error loading children", error);
                    });
                }
            });
        }
    }

    private void filterAndDisplayChildren() {
        // Filter by search query
        filteredChildren.clear();
        
        if (currentSearchQuery.isEmpty()) {
            filteredChildren.addAll(allChildren);
        } else {
            String queryLower = currentSearchQuery.toLowerCase();
            for (ChildEntity child : allChildren) {
                if (matchesSearch(child, queryLower)) {
                    filteredChildren.add(child);
                }
            }
        }
        
        // Update UI
        updateChildrenList();
        updateChildrenCount();
        
        if (filteredChildren.isEmpty()) {
            showEmptyState();
        } else {
            hideEmptyState();
        }
    }

    private boolean matchesSearch(ChildEntity child, String query) {
        if (child == null) return false;
        
        return (child.name != null && child.name.toLowerCase().contains(query)) ||
               (child.village != null && child.village.toLowerCase().contains(query)) ||
               (child.caregiver != null && child.caregiver.toLowerCase().contains(query)) ||
               (child.dueVaccine != null && child.dueVaccine.toLowerCase().contains(query)) ||
               (child.status != null && child.status.toLowerCase().contains(query));
    }

    private void updateChildrenList() {
        // For pagination, show only current page's items
        int endIndex = Math.min((currentPage + 1) * PAGE_SIZE, filteredChildren.size());
        List<ChildEntity> pageData = filteredChildren.subList(0, endIndex);
        
        adapter.submitList(new ArrayList<>(pageData));
        hasMoreData = endIndex < filteredChildren.size();
    }

    private void loadMoreChildren() {
        if (isLoading || !hasMoreData) return;
        
        isLoading = true;
        binding.loadingProgress.setVisibility(View.VISIBLE);
        
        // Simulate loading delay for smooth UX
        handler.postDelayed(() -> {
            currentPage++;
            updateChildrenList();
            isLoading = false;
            binding.loadingProgress.setVisibility(View.GONE);
        }, 300);
    }

    private void updateChildrenCount() {
        String countText = String.valueOf(filteredChildren.size());
        binding.childrenCount.setText(countText);
    }

    private void showEmptyState() {
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.recyclerChildren.setVisibility(View.GONE);
    }

    private void hideEmptyState() {
        binding.emptyState.setVisibility(View.GONE);
        binding.recyclerChildren.setVisibility(View.VISIBLE);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && binding.searchEditText != null) {
            imm.hideSoftInputFromWindow(binding.searchEditText.getWindowToken(), 0);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (searchRunnable != null) {
            handler.removeCallbacks(searchRunnable);
        }
        binding = null;
    }
}

