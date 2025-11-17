package com.finalprojectgroupae.immunization.data

import androidx.annotation.DrawableRes
import com.finalprojectgroupae.immunization.R
import java.time.LocalDate
import java.time.LocalTime

data class Caregiver(
    val name: String,
    val phone: String,
    val channel: String
)

enum class ImmunizationStatus {
    DUE, OVERDUE, COMPLETE
}

data class ChildProfile(
    val id: String,
    val fullName: String,
    val village: String,
    val birthDate: LocalDate,
    val caregiver: Caregiver,
    val nextVaccine: String,
    val nextDueDate: LocalDate,
    val status: ImmunizationStatus,
    @DrawableRes val illustration: Int
)

data class Appointment(
    val id: String,
    val childName: String,
    val vaccine: String,
    val facility: String,
    val date: LocalDate,
    val time: LocalTime,
    val mode: String
)

data class Reminder(
    val id: String,
    val channel: String,
    val message: String,
    val scheduledFor: LocalDate,
    val status: String
)

object DemoRepository {
    private val caregivers = listOf(
        Caregiver("Alice Uwimana", "+250 788 000 111", "SMS"),
        Caregiver("Patrick Habimana", "+250 783 555 999", "WhatsApp"),
        Caregiver("Consolee Mukamana", "+250 789 222 333", "Push")
    )

    val children = listOf(
        ChildProfile(
            id = "CH-001",
            fullName = "Uwase Aline",
            village = "Gahanga",
            birthDate = LocalDate.of(2022, 9, 15),
            caregiver = caregivers[0],
            nextVaccine = "Penta-3",
            nextDueDate = LocalDate.now().plusDays(2),
            status = ImmunizationStatus.DUE,
            illustration = R.drawable.illustration_home
        ),
        ChildProfile(
            id = "CH-002",
            fullName = "Kwizera Bosco",
            village = "Kinyinya",
            birthDate = LocalDate.of(2021, 12, 2),
            caregiver = caregivers[1],
            nextVaccine = "Measles 1",
            nextDueDate = LocalDate.now().minusDays(3),
            status = ImmunizationStatus.OVERDUE,
            illustration = R.drawable.illustration_child_detail
        ),
        ChildProfile(
            id = "CH-003",
            fullName = "Ineza Divine",
            village = "Rugarama",
            birthDate = LocalDate.of(2020, 6, 8),
            caregiver = caregivers[2],
            nextVaccine = "Booster",
            nextDueDate = LocalDate.now().plusWeeks(3),
            status = ImmunizationStatus.COMPLETE,
            illustration = R.drawable.illustration_dashboard
        )
    )

    val appointments = listOf(
        Appointment(
            id = "AP-1001",
            childName = "Uwase Aline",
            vaccine = "Penta-3",
            facility = "Gahanga HC",
            date = LocalDate.now().plusDays(2),
            time = LocalTime.of(10, 30),
            mode = "Outreach"
        ),
        Appointment(
            id = "AP-1002",
            childName = "Kwizera Bosco",
            vaccine = "Measles 1",
            facility = "Kinyinya HC",
            date = LocalDate.now().plusDays(5),
            time = LocalTime.of(9, 15),
            mode = "Facility"
        )
    )

    val reminders = listOf(
        Reminder(
            id = "RM-01",
            channel = "SMS",
            message = "Aline is due for Penta-3 on ${LocalDate.now().plusDays(2)}.",
            scheduledFor = LocalDate.now().plusDays(1),
            status = "Scheduled"
        ),
        Reminder(
            id = "RM-02",
            channel = "Push",
            message = "Bosco missed Measles 1. Schedule catch-up.",
            scheduledFor = LocalDate.now(),
            status = "Sent"
        ),
        Reminder(
            id = "RM-03",
            channel = "WhatsApp",
            message = "Divine booster confirmed. Keep card safe!",
            scheduledFor = LocalDate.now().minusDays(1),
            status = "Delivered"
        )
    )
}

