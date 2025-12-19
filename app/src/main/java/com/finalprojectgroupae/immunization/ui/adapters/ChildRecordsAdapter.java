package com.finalprojectgroupae.immunization.ui.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.databinding.ItemChildCardBinding;
import com.finalprojectgroupae.immunization.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying children records in a RecyclerView.
 * Supports large datasets with efficient view recycling.
 */
public class ChildRecordsAdapter extends RecyclerView.Adapter<ChildRecordsAdapter.ChildViewHolder> {

    private final List<ChildEntity> items = new ArrayList<>();
    private OnChildClickListener listener;

    public interface OnChildClickListener {
        void onChildClick(ChildEntity child);
    }

    public void setOnChildClickListener(OnChildClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<ChildEntity> children) {
        items.clear();
        if (children != null) {
            items.addAll(children);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChildViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemChildCardBinding binding = ItemChildCardBinding.inflate(inflater, parent, false);
        return new ChildViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChildViewHolder holder, int position) {
        ChildEntity child = items.get(position);
        holder.bind(child);
        
        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChildClick(child);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ChildViewHolder extends RecyclerView.ViewHolder {
        private final ItemChildCardBinding binding;

        ChildViewHolder(ItemChildCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ChildEntity child) {
            Context context = binding.getRoot().getContext();
            
            // Set child name
            binding.textChildName.setText(child.name != null ? child.name : "Unknown");
            
            // Set due info
            String dueInfo = "";
            if (child.dueVaccine != null && !child.dueVaccine.isEmpty()) {
                dueInfo = child.dueVaccine;
            }
            if (child.dueDate != null && !child.dueDate.isEmpty()) {
                if (!dueInfo.isEmpty()) {
                    dueInfo += " • ";
                }
                dueInfo += child.dueDate;
            }
            binding.textDueInfo.setText(dueInfo.isEmpty() ? "No upcoming vaccines" : dueInfo);
            
            // Set caregiver
            String caregiverText = "Caregiver: " + (child.caregiver != null ? child.caregiver : "N/A");
            binding.textCaregiver.setText(caregiverText);
            
            // Set village
            binding.textVillage.setText(child.village != null ? child.village : "N/A");
            
            // Set status
            String status = child.status != null ? child.status : "pending";
            binding.textStatus.setText(status.toUpperCase());
            
            // Set status color
            int colorRes = getStatusColorRes(status);
            int color = ContextCompat.getColor(context, colorRes);
            ViewCompat.setBackgroundTintList(binding.textStatus, ColorStateList.valueOf(color));

            // Load child photo with exception handling
            try {
                String photoPath = child.photoPath;
                ImageLoader.loadPhoto(context, binding.imageChildPhoto, photoPath);
            } catch (Exception e) {
                android.util.Log.e("ChildRecordsAdapter", "Error loading photo for child: " + child.name, e);
            }
        }

        private int getStatusColorRes(String status) {
            if (status == null) return R.color.colorPrimary;
            
            switch (status.toLowerCase()) {
                case "due":
                    return R.color.colorDue;
                case "overdue":
                    return R.color.colorOverdue;
                case "immunized":
                case "completed":
                    return R.color.colorCompleted;
                case "pending":
                default:
                    return R.color.colorPrimary;
            }
        }
    }
}

