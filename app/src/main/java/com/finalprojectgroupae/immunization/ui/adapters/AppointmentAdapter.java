package com.finalprojectgroupae.immunization.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.data.model.Appointment;
import com.finalprojectgroupae.immunization.databinding.ItemAppointmentBinding;

import java.util.ArrayList;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private final List<Appointment> items = new ArrayList<>();

    public void submitList(List<Appointment> appointments) {
        items.clear();
        if (appointments != null) {
            items.addAll(appointments);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemAppointmentBinding binding = ItemAppointmentBinding.inflate(inflater, parent, false);
        return new AppointmentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {

        private final ItemAppointmentBinding binding;

        AppointmentViewHolder(ItemAppointmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Appointment appointment) {
            binding.textAppointmentTitle.setText(appointment.getAppointmentId()); // Using ID for now
            binding.textAppointmentLocation.setText(appointment.getPatientId()); // Using Patient ID for now
            // Format date for display
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
            String formattedDate = sdf.format(appointment.getAppointmentDate());
            binding.textAppointmentDate.setText(formattedDate);
            binding.textAppointmentMode.setText(appointment.getStatus());

            // Remove status color for now as it's not directly in Appointment model
            // int color = ContextCompat.getColor(context, appointment.getModeColorRes());
            // ViewCompat.setBackgroundTintList(binding.textAppointmentMode, ColorStateList.valueOf(color));
        }
    }
}

