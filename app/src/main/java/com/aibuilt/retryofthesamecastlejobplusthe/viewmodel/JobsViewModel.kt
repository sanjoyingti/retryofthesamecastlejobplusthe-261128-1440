package com.aibuilt.retryofthesamecastlejobplusthe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aibuilt.retryofthesamecastlejobplusthe.data.JobRecord
import com.aibuilt.retryofthesamecastlejobplusthe.data.JobsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class JobsUiState(
    val jobs: List<JobRecord> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val search: String = "",
    val statusFilter: String = "All"
)

class JobsViewModel(private val repository: JobsRepository) : ViewModel() {

    private val _state = MutableStateFlow(JobsUiState())
    val state: StateFlow<JobsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            repository.load()
                .onSuccess { jobs ->
                    _state.update { current ->
                        current.copy(jobs = jobs, isLoading = false, error = null)
                    }
                }
                .onFailure {
                    _state.update { current ->
                        current.copy(
                            isLoading = false,
                            error = "Your saved jobs could not be opened. Tap the refresh button to try again."
                        )
                    }
                }
        }
    }

    fun setSearch(value: String) {
        _state.update { it.copy(search = value) }
    }

    fun setStatusFilter(value: String) {
        _state.update { it.copy(statusFilter = value) }
    }

    fun jobById(jobId: String): JobRecord? = _state.value.jobs.firstOrNull { it.id == jobId }

    fun saveJob(record: JobRecord): Boolean {
        val current = _state.value.jobs
        val index = current.indexOfFirst { it.id == record.id }
        val updated = if (index >= 0) {
            current.toMutableList().also { it[index] = record }
        } else {
            listOf(record) + current
        }
        _state.update { it.copy(jobs = updated, error = null) }
        persist(updated, "This job could not be saved on this phone. Please try again.")
        return true
    }

    fun updateStatus(jobId: String, status: String): Boolean {
        val current = _state.value.jobs
        val index = current.indexOfFirst { it.id == jobId }
        if (index < 0) return false
        val updated = current.toMutableList().also { list ->
            list[index] = list[index].copy(status = status)
        }
        _state.update { it.copy(jobs = updated, error = null) }
        persist(updated, "The new status could not be saved. Please try again.")
        return true
    }

    fun deleteJob(jobId: String): Boolean {
        val current = _state.value.jobs
        if (current.none { it.id == jobId }) return false
        val updated = current.filterNot { it.id == jobId }
        _state.update { it.copy(jobs = updated, error = null) }
        persist(updated, "The job could not be deleted. Please try again.")
        return true
    }

    fun createRetry(jobId: String, focus: String, date: String): Boolean {
        val original = _state.value.jobs.firstOrNull { it.id == jobId } ?: return false
        val retry = original.copy(
            id = UUID.randomUUID().toString(),
            date = date,
            status = "Applied",
            retryFocus = focus.trim(),
            attempt = original.attempt + 1
        )
        val updated = listOf(retry) + _state.value.jobs
        _state.update { it.copy(jobs = updated, error = null) }
        persist(updated, "The new attempt could not be saved. Please try again.")
        return true
    }

    private fun persist(jobs: List<JobRecord>, failureMessage: String) {
        viewModelScope.launch {
            repository.save(jobs)
                .onFailure {
                    _state.update { current -> current.copy(error = failureMessage) }
                }
                .onSuccess {
                    _state.update { current ->
                        if (current.error == failureMessage) current.copy(error = null) else current
                    }
                }
        }
    }

    companion object {
        fun factory(repository: JobsRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { JobsViewModel(repository) }
        }
    }
}
