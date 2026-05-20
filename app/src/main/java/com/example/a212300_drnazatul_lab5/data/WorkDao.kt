package com.example.a212300_drnazatul_lab5.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkDao {
    @Query("SELECT * FROM jobs")
    fun getAllJobs(): Flow<List<JobEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<JobEntry>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAppliedJob(appliedJob: AppliedJobEntity)

    @Query("SELECT * FROM applied_jobs")
    fun getAllAppliedJobs(): Flow<List<AppliedJobEntity>>

    @Query("DELETE FROM applied_jobs WHERE jobId = :jobId AND applicantName = :name AND applicantPhone = :phone")
    suspend fun deleteAppliedJob(jobId: Int, name: String, phone: String)
}