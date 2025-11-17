package com.finalprojectgroupae.immunization.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finalprojectgroupae.immunization.R
import com.finalprojectgroupae.immunization.data.ChildProfile
import com.finalprojectgroupae.immunization.data.ImmunizationStatus
import com.finalprojectgroupae.immunization.ui.components.ChildRosterCard

@Composable
fun DashboardScreen(
    children: List<ChildProfile>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val due = children.count { it.status == ImmunizationStatus.DUE }
    val overdue = children.count { it.status == ImmunizationStatus.OVERDUE }
    val complete = children.count { it.status == ImmunizationStatus.COMPLETE }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Coverage dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBox(title = "Due", value = due.toString(), color = MaterialTheme.colorScheme.tertiary)
                MetricBox(title = "Overdue", value = overdue.toString(), color = MaterialTheme.colorScheme.error)
                MetricBox(title = "Complete", value = complete.toString(), color = MaterialTheme.colorScheme.primary)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(children) { child ->
                    ChildRosterCard(child = child)
                }
            }
        }
    }
}

@Composable
private fun MetricBox(title: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall)
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = color
        )
    }
}

