package com.example.stepsaplications.steptracker.controller

import com.example.stepsaplications.steptracker.data.StepDao
import com.example.stepsaplications.steptracker.data.StepRecord
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class StepController(private val stepDao: StepDao) {

    fun getHistory(): Flow<List<StepRecord>> = stepDao.getAllRecords()

    suspend fun getTodaySteps(date: Long): StepRecord? {
        return stepDao.getRecordByDate(date)
    }

    suspend fun updateSteps(date: Long, steps: Int) {
        val existingRecord = stepDao.getRecordByDate(date)
        if (existingRecord != null) {
            stepDao.updateRecord(existingRecord.copy(steps = steps))
        } else {
            stepDao.insertRecord(StepRecord(date = date, steps = steps))
        }
    }
    
    fun getTodayTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
