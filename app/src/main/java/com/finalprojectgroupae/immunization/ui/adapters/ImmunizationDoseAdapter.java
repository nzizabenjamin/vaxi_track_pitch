package com.finalprojectgroupae.immunization.ui.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.ImmunizationScheduleManager;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Adapter for displaying immunization doses with checkboxes.
 * Allows tracking of given vs. not given doses.
 */
public class ImmunizationDoseAdapter extends RecyclerView.Adapter<ImmunizationDoseAdapter.DoseViewHolder> {

    private List<ImmunizationScheduleManager.ScheduledVaccine> doses = new ArrayList<>();
    private Set<String> completedDoses = new HashSet<>();
    private OnDoseCheckedListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private boolean isEditable = true;

    public interface OnDoseCheckedListener {
        void onDoseChecked(ImmunizationScheduleManager.ScheduledVaccine dose, boolean isChecked);
    }

    public ImmunizationDoseAdapter() {}

    public ImmunizationDoseAdapter(OnDoseCheckedListener listener) {
        this.listener = listener;
    }

    public void setDoses(List<ImmunizationScheduleManager.ScheduledVaccine> doses) {
        this.doses = doses != null ? doses : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setCompletedDoses(Set<String> completedDoses) {
        this.completedDoses = completedDoses != null ? completedDoses : new HashSet<>();
        notifyDataSetChanged();
    }

    public void setEditable(boolean editable) {
        this.isEditable = editable;
        notifyDataSetChanged();
    }

    public Set<String> getCompletedDoses() {
        return new HashSet<>(completedDoses);
    }

    public int getCompletedCount() {
        return completedDoses.size();
    }

    public int getTotalCount() {
        return doses.size();
    }

    public int getCompletionPercentage() {
        if (doses.isEmpty()) return 0;
        return (completedDoses.size() * 100) / doses.size();
    }

    @NonNull
    @Override
    public DoseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_immunization_dose, parent, false);
        return new DoseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoseViewHolder holder, int position) {
        ImmunizationScheduleManager.ScheduledVaccine dose = doses.get(position);
        holder.bind(dose);
    }

    @Override
    public int getItemCount() {
        return doses.size();
    }

    class DoseViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final CheckBox checkboxDose;
        private final TextView vaccineName;
        private final TextView doseDetails;
        private final TextView dueDate;
        private final TextView statusBadge;

        DoseViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.doseCard);
            checkboxDose = itemView.findViewById(R.id.checkboxDose);
            vaccineName = itemView.findViewById(R.id.vaccineName);
            doseDetails = itemView.findViewById(R.id.doseDetails);
            dueDate = itemView.findViewById(R.id.dueDate);
            statusBadge = itemView.findViewById(R.id.statusBadge);
        }

        void bind(ImmunizationScheduleManager.ScheduledVaccine dose) {
            String doseKey = dose.vaccineCode + "-" + dose.doseNumber;
            boolean isCompleted = completedDoses.contains(doseKey);

            // Set vaccine name
            vaccineName.setText(dose.vaccineName);

            // Set dose details
            String ageLabel = getAgeLabel(dose);
            doseDetails.setText("Dose " + dose.doseNumber + " • " + ageLabel);

            // Set due date
            if (dose.dueDate != null) {
                dueDate.setText("Due: " + dateFormat.format(dose.dueDate));
                dueDate.setVisibility(View.VISIBLE);
            } else {
                dueDate.setVisibility(View.GONE);
            }

            // Set checkbox state
            checkboxDose.setOnCheckedChangeListener(null); // Clear listener first
            checkboxDose.setChecked(isCompleted);
            checkboxDose.setEnabled(isEditable);

            // Update visual state based on completion
            updateVisualState(isCompleted, dose.status);

            // Set checkbox listener
            checkboxDose.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    completedDoses.add(doseKey);
                } else {
                    completedDoses.remove(doseKey);
                }
                
                updateVisualState(isChecked, dose.status);
                
                if (listener != null) {
                    listener.onDoseChecked(dose, isChecked);
                }
            });

            // Card click toggles checkbox
            cardView.setOnClickListener(v -> {
                if (isEditable) {
                    checkboxDose.setChecked(!checkboxDose.isChecked());
                }
            });
        }

        private void updateVisualState(boolean isCompleted, String status) {
            if (isCompleted) {
                // Completed state
                statusBadge.setText("GIVEN");
                statusBadge.setBackgroundTintList(
                    ContextCompat.getColorStateList(itemView.getContext(), R.color.colorSuccess));
                cardView.setStrokeColor(
                    ContextCompat.getColor(itemView.getContext(), R.color.colorSuccess));
                vaccineName.setPaintFlags(vaccineName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                vaccineName.setAlpha(0.7f);
            } else {
                // Not completed
                vaccineName.setPaintFlags(vaccineName.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                vaccineName.setAlpha(1.0f);

                switch (status.toLowerCase()) {
                    case "overdue":
                        statusBadge.setText("OVERDUE");
                        statusBadge.setBackgroundTintList(
                            ContextCompat.getColorStateList(itemView.getContext(), R.color.colorError));
                        cardView.setStrokeColor(
                            ContextCompat.getColor(itemView.getContext(), R.color.colorError));
                        break;
                    case "due":
                        statusBadge.setText("DUE");
                        statusBadge.setBackgroundTintList(
                            ContextCompat.getColorStateList(itemView.getContext(), R.color.colorWarning));
                        cardView.setStrokeColor(
                            ContextCompat.getColor(itemView.getContext(), R.color.colorWarning));
                        break;
                    default:
                        statusBadge.setText("UPCOMING");
                        statusBadge.setBackgroundTintList(
                            ContextCompat.getColorStateList(itemView.getContext(), R.color.colorPrimary));
                        cardView.setStrokeColor(
                            ContextCompat.getColor(itemView.getContext(), R.color.colorOutline));
                        break;
                }
            }
        }

        private String getAgeLabel(ImmunizationScheduleManager.ScheduledVaccine dose) {
            if (dose.ageInWeeks == 0) {
                return "At Birth";
            } else if (dose.ageInMonths < 3) {
                return dose.ageInWeeks + " weeks";
            } else {
                return dose.ageInMonths + " months";
            }
        }
    }
}

