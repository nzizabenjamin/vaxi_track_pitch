package com.beeqan.vaxi_track.models

/**
 * Data class representing a vaccine in the immunization schedule
 */
data class Vaccine(
    val id: String,
    val name: String,
    val status: VaccineStatus,
    val dueDate: String,
    val administeredDate: String? = null,
    val description: String = "",
    val doseNumber: Int = 1,
    val isMandatory: Boolean = true
) {
    fun isOverdue(): Boolean {
        // Simple overdue check - in real app, compare with current date
        return status == VaccineStatus.OVERDUE
    }

    fun getStatusColor(): androidx.compose.ui.graphics.Color {
        return when (status) {
            VaccineStatus.COMPLETED -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
            VaccineStatus.UPCOMING -> androidx.compose.ui.graphics.Color(0xFF2196F3)
            VaccineStatus.OVERDUE -> androidx.compose.ui.graphics.Color(0xFFF44336)
            VaccineStatus.SCHEDULED -> androidx.compose.ui.graphics.Color(0xFFFF9800)
        }
    }
}

/**
 * Enum representing the status of a vaccination
 */
enum class VaccineStatus {
    COMPLETED, UPCOMING, OVERDUE, SCHEDULED
}