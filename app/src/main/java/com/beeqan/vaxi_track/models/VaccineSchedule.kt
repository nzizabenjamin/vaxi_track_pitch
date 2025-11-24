package com.beeqan.vaxi_track.models

/**
 * Data class representing the complete vaccination schedule for a child
 */
data class VaccineSchedule(
    val childId: String,
    val vaccines: List<Vaccine>,
    val completionPercentage: Int,
    val nextDueVaccine: Vaccine?,
    val lastUpdated: String
) {
    fun getCompletedCount(): Int = vaccines.count { it.status == VaccineStatus.COMPLETED }
    fun getUpcomingCount(): Int = vaccines.count { it.status == VaccineStatus.UPCOMING }
    fun getOverdueCount(): Int = vaccines.count { it.status == VaccineStatus.OVERDUE }
}