package com.finalprojectgroupae.immunization.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.model.CarePlan;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying care plans.
 */
public class CarePlanAdapter extends RecyclerView.Adapter<CarePlanAdapter.ViewHolder> {

    private List<CarePlan> items;
    private final OnCarePlanClickListener clickListener;

    public interface OnCarePlanClickListener {
        void onCarePlanClick(CarePlan carePlan);
    }

    public CarePlanAdapter(List<CarePlan> items, OnCarePlanClickListener clickListener) {
        this.items = items != null ? items : new ArrayList<>();
        this.clickListener = clickListener;
    }

    public void updateItems(List<CarePlan> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_care_plan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CarePlan item = items.get(position);
        holder.textPatientName.setText(item.getPatientName());
        holder.textStatus.setText(item.getStatus());
        holder.textNextDueVaccine.setText(item.getNextDueVaccine());
        holder.textNextDueDate.setText(item.getNextDueDate());
        if (item.getNotes() != null && !item.getNotes().isEmpty()) {
            holder.textNotes.setText(item.getNotes());
            holder.textNotes.setVisibility(View.VISIBLE);
        } else {
            holder.textNotes.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onCarePlanClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textPatientName;
        TextView textStatus;
        TextView textNextDueVaccine;
        TextView textNextDueDate;
        TextView textNotes;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textPatientName = itemView.findViewById(R.id.textPatientName);
            textStatus = itemView.findViewById(R.id.textStatus);
            textNextDueVaccine = itemView.findViewById(R.id.textNextDueVaccine);
            textNextDueDate = itemView.findViewById(R.id.textNextDueDate);
            textNotes = itemView.findViewById(R.id.textNotes);
        }
    }
}

