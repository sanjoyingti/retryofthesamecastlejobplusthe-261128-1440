package com.aibuilt.retryofthesamecastlejobplusthe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aibuilt.retryofthesamecastlejobplusthe.viewmodel.JobsViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetryScreen(
    viewModel: JobsViewModel,
    jobId: String,
    onBack: () -> Unit,
    onCreated: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val job = state.jobs.firstOrNull { it.id == jobId }

    var focus by rememberSaveable { mutableStateOf("") }
    var dateText by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var validation by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Try again") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading && job == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Opening this job…")
            }

            job == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "This job is no longer in your list.",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Back to your jobs") }
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = job.company,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = job.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Attempt ${job.attempt} is saved. This starts attempt ${job.attempt + 1}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = focus,
                    onValueChange = { focus = it; validation = null },
                    label = { Text("What will you do differently?") },
                    supportingText = { Text("A short note, for example: ask a former colleague for a referral.") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it; validation = null },
                    label = { Text("Date *") },
                    supportingText = { Text("Year-month-day, for example ${LocalDate.now()}") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                TextButton(onClick = {
                    dateText = LocalDate.now().toString()
                    validation = null
                }) {
                    Text("Use today's date")
                }

                validation?.let { message ->
                    Text(message, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = {
                        val cleanDate = dateText.trim()
                        val validDate = runCatching { LocalDate.parse(cleanDate) }.isSuccess
                        if (!validDate) {
                            validation = "Enter the date as year-month-day, for example ${LocalDate.now()}."
                        } else if (viewModel.createRetry(job.id, focus, cleanDate)) {
                            validation = null
                            onCreated()
                        } else {
                            validation = "The new attempt could not be saved. Please try again."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null)
                    Spacer(Modifier.height(0.dp))
                    Text("  Start new attempt")
                }

                Text(
                    text = "Your earlier attempt stays in the list so you can compare them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
