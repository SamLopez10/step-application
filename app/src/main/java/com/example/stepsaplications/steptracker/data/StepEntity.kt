package com.example.stepsaplications.steptracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "step_records")
data class StepRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long,
    val steps: Int
)
