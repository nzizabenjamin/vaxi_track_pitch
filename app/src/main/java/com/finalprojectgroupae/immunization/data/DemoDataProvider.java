package com.finalprojectgroupae.immunization.data;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.model.Appointment;
import com.finalprojectgroupae.immunization.data.model.Child;
import com.finalprojectgroupae.immunization.data.model.DashboardStat;
import com.finalprojectgroupae.immunization.data.model.Reminder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class DemoDataProvider {

    private DemoDataProvider() {
    }

    public static List<Child> getPriorityChildren() {
        return new ArrayList<>(Arrays.asList(
                new Child(
                        "CH-120",
                        "Amina Gathoni",
                        "Grace Gathoni",
                        "Kisiwa",
                        "Penta-3",
                        "Due 18 Jun",
                        "Overdue 4 days",
                        11,
                        R.color.colorWarning
                ),
                new Child(
                        "CH-121",
                        "Mwikali Otieno",
                        "Joseph Otieno",
                        "Makutano",
                        "MR-1",
                        "Due 20 Jun",
                        "Due soon",
                        15,
                        R.color.colorAccent
                ),
                new Child(
                        "CH-089",
                        "Brian Kipchirchir",
                        "Mary Kipchirchir",
                        "Baricho",
                        "OPV Booster",
                        "Completed 12 Jun",
                        "Completed",
                        24,
                        R.color.colorSuccess
                ),
                new Child(
                        "CH-132",
                        "Anita Wanja",
                        "Samuel Wanja",
                        "Kisiwa",
                        "PCV Booster",
                        "Due 22 Jun",
                        "Due soon",
                        18,
                        R.color.colorAccent
                )
        ));
    }

    public static Child getFeaturedChild() {
        List<Child> children = getPriorityChildren();
        return children.isEmpty() ? null : children.get(0);
    }

    public static List<Appointment> getUpcomingAppointments() {
        return Arrays.asList(
                new Appointment(
                        "Village 12 Outreach",
                        "Kisiwa Community Hall",
                        "Mon • 17 Jun",
                        "09:00 AM",
                        "Outreach team",
                        R.color.colorPrimary
                ),
                new Appointment(
                        "Clinic follow-up",
                        "Makutano Health Centre",
                        "Tue • 18 Jun",
                        "11:30 AM",
                        "Facility visit",
                        R.color.colorSecondary
                ),
                new Appointment(
                        "Mobile cold-chain drop",
                        "Baricho Market",
                        "Thu • 20 Jun",
                        "08:00 AM",
                        "Logistics",
                        R.color.colorAccent
                )
        );
    }

    public static List<Reminder> getReminderQueue() {
        return Arrays.asList(
                new Reminder(
                        "SMS",
                        "Grace Gathoni (+2547 11 222 333)",
                        "Amina is overdue for Penta-3. Outreach visit on Mon 17 Jun.",
                        "Scheduled via FHIR Communication",
                        R.color.colorPrimary
                ),
                new Reminder(
                        "Push",
                        "Makutano Facility",
                        "Confirm session readiness for 20 Jun clinic day.",
                        "Acknowledged",
                        R.color.colorSecondary
                ),
                new Reminder(
                        "WhatsApp",
                        "Village CHW Team",
                        "3 defaulters require home visit before Friday.",
                        "Pending send",
                        R.color.colorAccent
                )
        );
    }

    public static List<DashboardStat> getDashboardStats() {
        return Arrays.asList(
                new DashboardStat("Due today", "12", "4 infants • 8 toddlers", R.color.colorPrimary),
                new DashboardStat("Overdue", "4", "Escalated to CHW", R.color.colorWarning),
                new DashboardStat("Completed", "38", "Last 7 days", R.color.colorSuccess),
                new DashboardStat("Outreach sessions", "6", "Next 14 days", R.color.colorSecondary)
        );
    }

    public static List<String> getChildTimeline() {
        return Arrays.asList(
                "BCG • Completed at birth clinic",
                "Penta-1 • Completed 14 Feb",
                "Penta-2 • Completed 14 Apr",
                "Penta-3 • Due 18 Jun",
                "MR-1 • Scheduled 20 Jun"
        );
    }

    public static List<String> getCarePlanNotes() {
        return Collections.singletonList("Catch-up plan approved by FHIR PlanDefinition v2.1");
    }
}

