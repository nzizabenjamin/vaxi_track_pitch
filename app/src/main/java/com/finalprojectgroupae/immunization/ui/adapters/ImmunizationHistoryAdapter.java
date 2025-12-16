package com.finalprojectgroupae.immunization.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.ViewImmunizationHistoryActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying immunization history items.
 */
public class ImmunizationHistoryAdapter extends RecyclerView.Adapter<ImmunizationHistoryAdapter.ViewHolder> {

    private List<ViewImmunizationHistoryActivity.ImmunizationHistoryItem> items;

    public ImmunizationHistoryAdapter(List<ViewImmunizationHistoryActivity.ImmunizationHistoryItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public void updateItems(List<ViewImmunizationHistoryActivity.ImmunizationHistoryItem> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_immunization_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ViewImmunizationHistoryActivity.ImmunizationHistoryItem item = items.get(position);
        holder.textVaccineName.setText(item.vaccineName);
        holder.textDate.setText(item.administeredDate);
        
        if (item.lotNumber != null && !item.lotNumber.isEmpty()) {
            holder.textLotNumber.setText("Lot: " + item.lotNumber);
            holder.textLotNumber.setVisibility(View.VISIBLE);
        } else {
            holder.textLotNumber.setVisibility(View.GONE);
        }
        
        if (item.hasAdverseEvent) {
            holder.textAdverseEvent.setVisibility(View.VISIBLE);
            if (item.adverseEventDescription != null && !item.adverseEventDescription.isEmpty()) {
                holder.textAdverseEvent.setText("⚠ Adverse Event: " + item.adverseEventDescription);
            } else {
                holder.textAdverseEvent.setText("⚠ Adverse Event Reported");
            }
        } else {
            holder.textAdverseEvent.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textVaccineName;
        TextView textDate;
        TextView textLotNumber;
        TextView textAdverseEvent;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textVaccineName = itemView.findViewById(R.id.textVaccineName);
            textDate = itemView.findViewById(R.id.textDate);
            textLotNumber = itemView.findViewById(R.id.textLotNumber);
            textAdverseEvent = itemView.findViewById(R.id.textAdverseEvent);
        }
    }
}

