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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aibuilt.retryofthesamecastlejobplusthe.viewmodel.JobsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetryScreen(
    viewModel: JobsViewModel,
    jobId: String,
    onBack: () -> Unit,
    onCreated: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val original = state.jobs.firstOrNull { it.id == jobId }
    var focus by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Try this job again") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                }
            )
        }
    ) { padding ->
        when {
            original == null && state.isLoading -> Column(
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

            original == null -> Column(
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = original.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(original.company, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "This creates attempt ${original.attempt + 1}. The current attempt stays in your list.",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = focus,
                    onValueChange = { focus = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("What will you improve? *") },
                    supportingText = { Text("For example: tailor my resume, or follow up sooner.") },
                    minLines = 4
                )

                error?.let { message ->
                    Text(message, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = {
                        if (focus.trim().isBlank()) {
                            error = "Add one thing you will do differently."
                        } else if (viewModel.createRetry(original, focus)) {
                            error = null
                            onCreated()
                        } else {
                            error = "The new attempt could not be saved. Please try again."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save new attempt")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
