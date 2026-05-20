package com.example.a212300_drnazatul_lab5

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212300_drnazatul_lab5.data.AppliedJob
import com.example.a212300_drnazatul_lab5.data.JobEntry
import com.example.a212300_drnazatul_lab5.data.WorkRepository
import com.example.a212300_drnazatul_lab5.data.WorkUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WorkViewModel(private val repository: WorkRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(WorkUiState())
    val uiState: StateFlow<WorkUiState> = _uiState.asStateFlow()

    init {
        // Pre-populate database tables with baseline values
        viewModelScope.launch {
            val initialJobs = listOf(
                JobEntry(1, "Senior Android Developer", "TechNova Solutions", "RM 8,000 - 12,000", "Looking for an experienced Android developer proficient in Kotlin and Jetpack Compose to lead our mobile team."),
                JobEntry(2, "UI/UX Designer", "Creative Pulse", "RM 4,500 - 6,000", "Join our creative team to design intuitive and stunning user interfaces for modern web and mobile applications."),
                JobEntry(3, "Data Analyst", "DataViz Corp", "RM 7,500 - 10,000", "Analyze complex datasets to provide actionable insights. Experience with Python, SQL, and Tableau is required."),
                JobEntry(4, "Product Manager", "Startup Hub", "RM 5,500 - 8,000", "Drive product vision and strategy. Work closely with engineering and design teams to deliver high-quality products."),
                JobEntry(5, "Backend Developer", "CloudScale", "RM 6,500 - 9,500", "Develop and maintain scalable server-side applications using Node.js and PostgreSQL in a cloud environment.")
            )
            repository.insertInitialJobs(initialJobs)
        }

        // Collect and sync available jobs stream
        viewModelScope.launch {
            repository.allJobs.collect { jobs ->
                _uiState.update { it.copy(allJobs = jobs, filteredJobs = jobs) }
            }
        }

        // Combine and map applied relational job records directly into local state models
        viewModelScope.launch {
            combine(repository.allAppliedJobs, repository.allJobs) { appliedEntities, jobsList ->
                appliedEntities.mapNotNull { entity ->
                    val matchingJob = jobsList.find { it.id == entity.jobId }
                    matchingJob?.let { job ->
                        AppliedJob(
                            job = job,
                            applicantName = entity.applicantName,
                            applicantPhone = entity.applicantPhone
                        )
                    }
                }
            }.collect { mappedAppliedJobs ->
                _uiState.update { it.copy(appliedJobs = mappedAppliedJobs) }
            }
        }
    }

    fun removeApplication(appliedJob: AppliedJob) {
        viewModelScope.launch {
            repository.removeApplication(
                appliedJob.job.id,
                appliedJob.applicantName,
                appliedJob.applicantPhone
            )
        }
    }

    fun updateSearchText(text: String) {
        _uiState.update { it.copy(searchText = text) }
    }

    fun performSearch() {
        _uiState.update { currentState ->
            val query = currentState.searchText
            val filtered = if (query.isEmpty()) {
                currentState.allJobs
            } else {
                currentState.allJobs.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.company.contains(query, ignoreCase = true)
                }
            }
            currentState.copy(displayedSearch = query, filteredJobs = filtered)
        }
    }

    fun selectJob(job: JobEntry) {
        _uiState.update { it.copy(selectedJob = job) }
    }

    fun submitApplication(name: String, phone: String) {
        val currentJob = _uiState.value.selectedJob
        if (currentJob != null) {
            viewModelScope.launch {
                repository.submitApplication(currentJob.id, name, phone)
                _uiState.update { currentState ->
                    currentState.copy(
                        lastApplicantName = name,
                        lastApplicantPhone = phone
                    )
                }
            }
        }
    }
}