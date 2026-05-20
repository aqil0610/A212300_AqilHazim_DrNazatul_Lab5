package com.example.a212300_drnazatul_lab5.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class JobEntry(
    @PrimaryKey val id: Int,
    val title: String,
    val company: String,
    val salary: String,
    val description: String
)