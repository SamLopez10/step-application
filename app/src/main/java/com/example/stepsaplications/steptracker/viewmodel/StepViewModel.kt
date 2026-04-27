package com.example.stepsaplications.steptracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stepsaplications.steptracker.controller.StepController
import com.example.stepsaplications.steptracker.data.StepDatabase
import com.example.stepsaplications.steptracker.data.StepRecord
import com.example.stepsaplications.steptracker.sensor.StepSensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StepViewModel(application: Application) : AndroidViewModel(application) {

    private val db = StepDatabase.getDatabase(application)
    private val controller = StepController(db.stepDao())
    private val sensorManager = StepSensorManager(application)

    private val _currentSteps = MutableStateFlow(0)
    val currentSteps: StateFlow<Int> = _currentSteps.asStateFlow()

    private val _history = MutableStateFlow<List<StepRecord>>(emptyList())
    val history: StateFlow<List<StepRecord>> = _history.asStateFlow()

    private val todayTimestamp = controller.getTodayTimestamp()

    init {
        loadInitialData()
        observeHistory()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val todayRecord = controller.getTodaySteps(todayTimestamp)
            val initialSteps = todayRecord?.steps ?: 0
            _currentSteps.value = initialSteps
            
            sensorManager.resetStepCount(initialSteps)
            sensorManager.startListening { steps ->
                _currentSteps.value = steps
                saveSteps(steps)
            }
        }
    }

    private fun observeHistory() {
        viewModelScope.launch {
            controller.getHistory().collect {
                _history.value = it
            }
        }
    }

    private fun saveSteps(steps: Int) {
        viewModelScope.launch {
            controller.updateSteps(todayTimestamp, steps)
        }
    }

    override fun onCleared() {
        super.onCleared()
        sensorManager.stopListening()
    }
}
