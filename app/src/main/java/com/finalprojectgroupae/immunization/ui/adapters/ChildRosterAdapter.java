package com.finalprojectgroupae.immunization.ui.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.databinding.ItemChildCardBinding;

import java.util.ArrayList;
import java.util.List;

public class ChildRosterAdapter extends RecyclerView.Adapter<ChildRosterAdapter.ChildViewHolder> {

    private final List<Patient> items = new ArrayList<>();

    public void submitList(List<Patient> patients) {
        items.clear();
        if (patients != null) {
            items.addAll(patients);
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
        holder.bind(items.get(position));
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

        void bind(Patient patient) {
            // Update UI with Patient data
            binding.textChildName.setText(patient.getFullName());
            // For now, these fields are not directly from Patient, will be updated later
            binding.textDueInfo.setText("Age: " + patient.getAgeInMonths() + " months");
            binding.textCaregiver.setText("Guardian ID: " + patient.getGuardianId());
            binding.textVillage.setText(""); // No direct equivalent in Patient model
            binding.textStatus.setText("");   // No direct equivalent in Patient model

            // Remove status color for now as it's not directly in Patient model
            // int color = ContextCompat.getColor(context, patient.getStatusColorRes());
            // ViewCompat.setBackgroundTintList(binding.textStatus, ColorStateList.valueOf(color));
        }
    }
}

