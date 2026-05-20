package com.example.a212300_drnazatul_lab5.data

import kotlinx.coroutines.flow.Flow

class WorkRepository(private val workDao: WorkDao) {
    val allJobs: Flow<List<JobEntry>> = workDao.getAllJobs()
    val allAppliedJobs: Flow<List<AppliedJobEntity>> = workDao.getAllAppliedJobs()

    suspend fun insertInitialJobs(jobs: List<JobEntry>) {
        workDao.insertJobs(jobs)
    }

    suspend fun submitApplication(jobId: Int, name: String, phone: String) {
        val entity = AppliedJobEntity(
            jobId = jobId,
            applicantName = name,
            applicantPhone = phone
        )
        workDao.insertAppliedJob(entity)
    }

    suspend fun removeApplication(jobId: Int, name: String, phone: String) {
        workDao.deleteAppliedJob(jobId, name, phone)
    }
}