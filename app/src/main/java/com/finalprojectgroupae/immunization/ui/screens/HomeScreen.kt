package com.finalprojectgroupae.immunization.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finalprojectgroupae.immunization.R
import com.finalprojectgroupae.immunization.data.ChildProfile
import com.finalprojectgroupae.immunization.data.ImmunizationStatus
import com.finalprojectgroupae.immunization.ui.components.ChildRosterCard

@Composable
fun HomeScreen(
    children: List<ChildProfile>,
    onChildSelected: (ChildProfile) -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HeroHeader(
                    dueCount = children.count { it.status != ImmunizationStatus.COMPLETE },
                    onOpenSchedule = onOpenSchedule,
                    onOpenReminders = onOpenReminders,
                    onOpenDashboard = onOpenDashboard
                )
            }
            item {
                Text(
                    text = "Priority roster",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            items(children) { child ->
                ChildRosterCard(
                    child = child,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp)),
                    onClick = { onChildSelected(child) }
                )
            }
        }
    }
}

@Composable
private fun HeroHeader(
    dueCount: Int,
    onOpenSchedule: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(32.dp))
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary
                    )
                )
            )
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Hello, CHW Ruth", color = Color.White)
                Text(
                    "You have $dueCount children to follow up.",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionChip(text = "Schedule", onClick = onOpenSchedule)
                    ActionChip(text = "Reminders", onClick = onOpenReminders)
                    ActionChip(text = "Dashboard", onClick = onOpenDashboard)
                }
            }
            Image(
                painter = painterResource(R.drawable.illustration_home),
                contentDescription = null,
                modifier = Modifier
                    .height(110.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
        }
    }
}

@Composable
private fun ActionChip(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(50),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text)
    }
}

