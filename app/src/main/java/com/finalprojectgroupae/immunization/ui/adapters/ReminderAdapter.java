package com.finalprojectgroupae.immunization.ui.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.enums.NotificationType;
import com.finalprojectgroupae.immunization.databinding.ItemReminderBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private final List<Notification> items = new ArrayList<>();

    public void submitList(List<Notification> notifications) {
        items.clear();
        if (notifications != null) {
            items.addAll(notifications);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemReminderBinding binding = ItemReminderBinding.inflate(inflater, parent, false);
        return new ReminderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ReminderViewHolder extends RecyclerView.ViewHolder {

        private final ItemReminderBinding binding;

        ReminderViewHolder(ItemReminderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Notification notification) {
            Context context = binding.getRoot().getContext();
            
            // Map NotificationType to channel name
            String channel = notification.getType() != null ? notification.getType().toString() : "Unknown";
            binding.textChannel.setText(channel);
            
            // Recipient is guardian ID (could be improved to show guardian name)
            binding.textRecipient.setText("Guardian ID: " + notification.getRecipientId());
            
            // Message
            binding.textMessage.setText(notification.getMessage());
            
            // Status
            binding.textStatus.setText(notification.getStatus() != null ? notification.getStatus().toString() : "Unknown");
            
            // Color based on notification type
            int colorRes = getColorForNotificationType(notification.getType());
            int color = ContextCompat.getColor(context, colorRes);
            ViewCompat.setBackgroundTintList(binding.textChannel, ColorStateList.valueOf(color));
        }
        
        private int getColorForNotificationType(NotificationType type) {
            if (type == null) {
                return R.color.colorOnSurface;
            }
            switch (type) {
                case SMS:
                    return R.color.blue_700;
                case EMAIL:
                    return R.color.green_700;
                case PUSH:
                    return R.color.amber_700;
                case WHATSAPP:
                    return R.color.green_700;
                case IN_APP:
                    return R.color.blue_700;
                default:
                    return R.color.colorOnSurface;
            }
        }
    }
}

