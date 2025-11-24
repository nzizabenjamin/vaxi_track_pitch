package com.beeqan.vaxi_track.models

import androidx.compose.ui.graphics.Color

/**
 * Data class representing a child in the vaccination tracking system
 * Matches the existing ChildInfo structure but expands for full app usage
 */
data class Child(
    val id: String,
    val name: String,
    val dateOfBirth: String,
    val gender: String,
    val parentName: String,
    val contactNumber: String,
    val initial: String = "",
    val color: Color = Color(0xFF667eea)
) {
    // Helper function to calculate age from DOB
    fun calculateAge(): String {
        return try {
            val birthYear = dateOfBirth.takeLast(4).toInt()
            val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            val age = currentYear - birthYear
            "$age years old"
        } catch (e: Exception) {
            "Unknown age"
        }
    }

    // Generate initial from name
    fun generateInitial(): String {
        return name.split(" ").map { it.firstOrNull()?.toString() ?: "" }.joinToString("")
    }
}