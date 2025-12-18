package com.finalprojectgroupae.immunization.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.ImmunizationScheduleManager;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying small vaccination cards in a horizontal RecyclerView.
 */
public class VaccinationCardAdapter extends RecyclerView.Adapter<VaccinationCardAdapter.VaccineViewHolder> {

    private List<ImmunizationScheduleManager.ScheduledVaccine> vaccines = new ArrayList<>();
    private OnVaccineClickListener listener;

    public interface OnVaccineClickListener {
        void onVaccineClick(ImmunizationScheduleManager.ScheduledVaccine vaccine);
    }

    public VaccinationCardAdapter() {}

    public VaccinationCardAdapter(OnVaccineClickListener listener) {
        this.listener = listener;
    }

    public void setVaccines(List<ImmunizationScheduleManager.ScheduledVaccine> vaccines) {
        this.vaccines = vaccines != null ? vaccines : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VaccineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vaccination_card, parent, false);
        return new VaccineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaccineViewHolder holder, int position) {
        ImmunizationScheduleManager.ScheduledVaccine vaccine = vaccines.get(position);
        holder.bind(vaccine);
    }

    @Override
    public int getItemCount() {
        return vaccines.size();
    }

    class VaccineViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final ImageView vaccineIcon;
        private final TextView vaccineName;
        private final TextView vaccineStatus;

        VaccineViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            vaccineIcon = itemView.findViewById(R.id.vaccineIcon);
            vaccineName = itemView.findViewById(R.id.vaccineName);
            vaccineStatus = itemView.findViewById(R.id.vaccineStatus);
        }

        void bind(ImmunizationScheduleManager.ScheduledVaccine vaccine) {
            // Set vaccine name (shortened)
            String shortName = vaccine.vaccineCode;
            if (shortName.contains("-")) {
                shortName = shortName.split("-")[0];
            }
            vaccineName.setText(shortName);

            // Set status and color
            String status = vaccine.status;
            vaccineStatus.setText(status);

            int statusColor;
            int cardStrokeColor;
            switch (status.toLowerCase()) {
                case "overdue":
                    statusColor = itemView.getContext().getResources().getColor(R.color.colorError, null);
                    cardStrokeColor = R.color.colorError;
                    break;
                case "due":
                    statusColor = itemView.getContext().getResources().getColor(R.color.colorWarning, null);
                    cardStrokeColor = R.color.colorWarning;
                    break;
                case "completed":
                    statusColor = itemView.getContext().getResources().getColor(R.color.colorSuccess, null);
                    cardStrokeColor = R.color.colorSuccess;
                    break;
                default:
                    statusColor = itemView.getContext().getResources().getColor(R.color.text_secondary, null);
                    cardStrokeColor = R.color.colorOutline;
            }
            vaccineStatus.setTextColor(statusColor);
            cardView.setStrokeColor(itemView.getContext().getResources().getColor(cardStrokeColor, null));

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVaccineClick(vaccine);
                }
            });
        }
    }
}

