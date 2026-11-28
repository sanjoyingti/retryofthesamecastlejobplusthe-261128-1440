package com.aibuilt.retryofthesamecastlejobplusthe.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.FilterChip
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
import com.aibuilt.retryofthesamecastlejobplusthe.data.JobRecord
import com.aibuilt.retryofthesamecastlejobplusthe.viewmodel.JobsViewModel
import java.time.LocalDate
import java.util.UUID

private val editorStatuses = listOf("Interested", "Applied", "Interview", "Offer", "Rejected", "Withdrawn")
private const val INVALID_LINK = "invalid://"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(viewModel: JobsViewModel, jobId: String?, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isNew = jobId == null
    val existing = jobId?.let { id -> state.jobs.firstOrNull { it.id == id } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Add a job" else "Edit job") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                }
            )
        }
    ) { padding ->
        when {
            !isNew && state.isLoading -> Column(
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

            !isNew && existing == null -> Column(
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

            else -> EditorForm(
                existing = existing,
                isNew = isNew,
                onSave = { record -> viewModel.saveJob(record) },
                onDone = onBack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

@Composable
private fun EditorForm(
    existing: JobRecord?,
    isNew: Boolean,
    onSave: (JobRecord) -> Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var company by rememberSaveable { mutableStateOf(existing?.company.orEmpty()) }
    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var location by rememberSaveable { mutableStateOf(existing?.location.orEmpty()) }
    var link by rememberSaveable { mutableStateOf(existing?.link.orEmpty()) }
    var status by rememberSaveable { mutableStateOf(existing?.status ?: "Interested") }
    var dateText by rememberSaveable { mutableStateOf(existing?.date ?: LocalDate.now().toString()) }
    var notes by rememberSaveable { mutableStateOf(existing?.notes.orEmpty()) }
    var validation by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = company,
            onValueChange = { company = it; validation = null },
            label = { Text("Company *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; validation = null },
            label = { Text("Job title *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = link,
            onValueChange = { link = it; validation = null },
            label = { Text("Job link (optional)") },
            supportingText = { Text("For example: example.com/job") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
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

        Text("Status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            editorStatuses.forEach { option ->
                FilterChip(
                    selected = status == option,
                    onClick = { status = option },
                    label = { Text(option) }
                )
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        validation?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                val cleanCompany = company.trim()
                val cleanTitle = title.trim()
                val cleanDate = dateText.trim()
                val normalizedLink = normalizeLink(link)
                val validDate = runCatching { LocalDate.parse(cleanDate) }.isSuccess
                val problem = when {
                    cleanCompany.isBlank() -> "Enter a company name."
                    cleanTitle.isBlank() -> "Enter a job title."
                    !validDate -> "Enter the date as year-month-day, for example ${LocalDate.now()}."
                    normalizedLink == INVALID_LINK -> "Check the job link, for example https://example.com/job."
                    else -> null
                }
                validation = problem
                if (problem == null) {
                    val record = JobRecord(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        company = cleanCompany,
                        title = cleanTitle,
                        location = location.trim(),
                        link = normalizedLink,
                        status = status,
                        date = cleanDate,
                        notes = notes.trim(),
                        retryFocus = existing?.retryFocus.orEmpty(),
                        attempt = existing?.attempt ?: 1
                    )
                    if (onSave(record)) {
                        onDone()
                    } else {
                        validation = "This job could not be saved. Please try again."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isNew) "Save job" else "Save changes")
        }

        Spacer(Modifier.height(24.dp))
    }
}

private fun normalizeLink(raw: String): String {
    val value = raw.trim()
    if (value.isEmpty()) return ""
    val lower = value.lowercase()
    val withScheme = if (lower.startsWith("http://") || lower.startsWith("https://")) {
        value
    } else {
        "https://$value"
    }
    val host = withScheme.substringAfter("://").substringBefore('/')
    return if (host.contains('.') && !host.contains(' ')) withScheme else INVALID_LINK
}
