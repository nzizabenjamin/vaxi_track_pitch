package com.finalprojectgroupae.immunization.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finalprojectgroupae.immunization.data.Appointment
import com.finalprojectgroupae.immunization.data.ChildProfile
import com.finalprojectgroupae.immunization.data.ImmunizationStatus
import com.finalprojectgroupae.immunization.data.Reminder

@Composable
fun ChildRosterCard(
    child: ChildProfile,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = onClick?.let { modifier.clickable(onClick = it) } ?: modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(child.fullName, style = MaterialTheme.typography.titleMedium)
                Text(child.village, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Next: ${child.nextVaccine} • ${child.nextDueDate}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StatusBadge(status = child.status)
            }
            Image(
                painter = painterResource(id = child.illustration),
                contentDescription = null,
                modifier = Modifier
                    .height(80.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun StatusBadge(status: ImmunizationStatus) {
    val (text, color) = when (status) {
        ImmunizationStatus.DUE -> "Due soon" to MaterialTheme.colorScheme.tertiary
        ImmunizationStatus.OVERDUE -> "Overdue" to MaterialTheme.colorScheme.error
        ImmunizationStatus.COMPLETE -> "Completed" to MaterialTheme.colorScheme.primary
    }
    Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier
            .padding(top = 8.dp)
            .clip(CircleShape)
            .background(color)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Composable
fun AppointmentCard(appointment: Appointment) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = appointment.childName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${appointment.vaccine} • ${appointment.mode}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${appointment.facility} • ${appointment.date} at ${appointment.time}",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun ReminderCard(reminder: Reminder) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(reminder.channel, style = MaterialTheme.typography.titleSmall)
            Text(reminder.message, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Scheduled: ${reminder.scheduledFor} • ${reminder.status}",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(colors)
                )
                .padding(20.dp)
        ) {
            Text(title, color = Color.White, style = MaterialTheme.typography.labelLarge)
            Text(value, color = Color.White, style = MaterialTheme.typography.displaySmall)
            Text(subtitle, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

