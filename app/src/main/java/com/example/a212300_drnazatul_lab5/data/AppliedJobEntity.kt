package com.example.a212300_drnazatul_lab5.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applied_jobs")
data class AppliedJobEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobId: Int,
    val applicantName: String,
    val applicantPhone: String
)