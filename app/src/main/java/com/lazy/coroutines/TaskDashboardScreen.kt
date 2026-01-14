package com.lazy.coroutines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TaskDashboardScreen(
    viewModel: TaskDashboardViewModel
) {
    val taskStates by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.statusBars.asPaddingValues())
            .padding(WindowInsets.navigationBars.asPaddingValues())
            .padding(16.dp),
    ) {

        Text(
            text = "Task Dashboard (Coroutines + StateFlow)",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            enabled = taskStates.canStartProcesses,
            onClick = viewModel::allRequestWorks
        ) {
            Text("All Tasks Work")
        }
        Button(
            enabled = taskStates.canStartProcesses,
            onClick = viewModel::userFails
        ) {
            Text("User Fails")
        }
        Button(
            enabled = taskStates.canStartProcesses,
            onClick = viewModel::notificationFailsRecommendationCanceled
        ) {
            Text("Notification Fails Recommendation Canceled")
        }
        Button(
            enabled = taskStates.canStartProcesses,
            onClick = viewModel::notificationFailsRecommendationWorks
        ) {
            Text("Notification Fails Recommendation Works")
        }

        TaskCard(
            task = "User",
            state = taskStates.user,
        )
        TaskCard(
            task = "Notification",
            state = taskStates.notifications,
        )
        TaskCard(
            task = "Recommendation",
            state = taskStates.recommendations,
        )
    }
}

@Composable
fun TaskCard(
    task: String,
    state: TaskState
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = task)

            Text(
                text = when (state) {
                    TaskState.Idle -> "Idle"
                    TaskState.Loading -> "Loading..."
                    is TaskState.Success -> "Success: ${state.value}"
                    is TaskState.Error -> "Error: ${state.message}"
                    TaskState.Cancelled -> "Cancelled"
                }
            )
        }
    }
}

//user -> notifications and recommendations

//request everything with no problem
//user fails -> impact each state and react
//user works -> one of the others fails and cancel everything
//user works -> one of the others fails and the other works