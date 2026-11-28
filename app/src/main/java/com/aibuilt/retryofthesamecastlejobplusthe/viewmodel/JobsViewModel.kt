package com.aibuilt.retryofthesamecastlejobplusthe.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.aibuilt.retryofthesamecastlejobplusthe.data.JobRecord
import com.aibuilt.retryofthesamecastlejobplusthe.data.JobsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.UUID

data class JobsUiState(
    val jobs: List<JobRecord> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val search: String = "",
    val statusFilter: String = "All"
)

class JobsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = JobsRepository(application)
    private val mutableState = MutableStateFlow(JobsUiState())
    val state: StateFlow<JobsUiState> = mutableState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        mutableState.value = mutableState.value.copy(isLoading = true, error = null)
        runCatching { repository.load() }
            .onSuccess { jobs ->
                mutableState.value = mutableState.value.copy(
                    jobs = jobs.sortedWith(compareByDescending<JobRecord> { it.date }.thenBy { it.company }),
                    isLoading = false,
                    error = null
                )
            }
            .onFailure {
                mutableState.value = mutableState.value.copy(
                    jobs = emptyList(),
                    isLoading = false,
                    error = "Your saved jobs could not be opened. You can try again."
                )
            }
    }

    fun setSearch(value: String) {
        mutableState.value = mutableState.value.copy(search = value)
    }

    fun setStatusFilter(value: String) {
        mutableState.value = mutableState.value.copy(statusFilter = value)
    }

    fun saveJob(job: JobRecord): Boolean {
        val current = mutableState.value.jobs
        val updated = if (current.any { it.id == job.id }) {
            current.map { if (it.id == job.id) job else it }
        } else {
            current + job
        }
        return persist(updated)
    }

    fun updateStatus(jobId: String, status: String): Boolean {
        val updated = mutableState.value.jobs.map {
            if (it.id == jobId) it.copy(status = status) else it
        }
        return persist(updated)
    }

    fun deleteJob(jobId: String): Boolean {
        return persist(mutableState.value.jobs.filterNot { it.id == jobId })
    }

    fun createRetry(original: JobRecord, focus: String): Boolean {
        val retry = original.copy(
            id = UUID.randomUUID().toString(),
            status = "Applied",
            date = LocalDate.now().toString(),
            retryFocus = focus.trim(),
            attempt = original.attempt + 1
        )
        return persist(mutableState.value.jobs + retry)
    }

    fun jobById(id: String): JobRecord? = mutableState.value.jobs.firstOrNull { it.id == id }

    private fun persist(records: List<JobRecord>): Boolean {
        return runCatching { repository.save(records) }
            .onSuccess {
                mutableState.value = mutableState.value.copy(
                    jobs = records.sortedWith(compareByDescending<JobRecord> { it.date }.thenBy { it.company }),
                    error = null
                )
            }
            .onFailure {
                mutableState.value = mutableState.value.copy(
                    error = "Your change could not be saved. Please try again."
                )
            }
            .isSuccess
    }
}
