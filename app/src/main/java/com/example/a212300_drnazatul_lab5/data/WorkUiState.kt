package com.example.a212300_drnazatul_lab5.data

// Holds the application record for UI rendering
data class AppliedJob(
    val job: JobEntry,
    val applicantName: String,
    val applicantPhone: String
)

data class WorkUiState(
    val searchText: String = "",
    val displayedSearch: String = "",
    val allJobs: List<JobEntry> = emptyList(),
    val filteredJobs: List<JobEntry> = emptyList(),
    val selectedJob: JobEntry? = null,
    val selectedMenu: String = "Home",

    // Fields to handle the applied jobs list and confirmation data
    val appliedJobs: List<AppliedJob> = emptyList(),
    val lastApplicantName: String = "",
    val lastApplicantPhone: String = ""
)