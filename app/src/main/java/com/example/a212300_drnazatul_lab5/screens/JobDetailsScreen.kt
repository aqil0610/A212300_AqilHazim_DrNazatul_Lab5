package com.example.a212300_drnazatul_lab5.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a212300_drnazatul_lab5.data.JobEntry

@Composable
fun JobDetailsScreen(
    job: JobEntry?,
    onApplyClicked: () -> Unit
) {
    if (job == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = job.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = job.company,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = "Salary: ${job.salary}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text(text = "Job Description", style = MaterialTheme.typography.titleMedium)
        Text(text = job.description, style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = onApplyClicked, modifier = Modifier.fillMaxWidth()) {
            Text("Apply Now")
        }
    }
}