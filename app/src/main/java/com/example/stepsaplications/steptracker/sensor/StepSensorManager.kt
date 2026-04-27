package com.example.stepsaplications.steptracker.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class StepSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var onStepDetected: ((Int) -> Unit)? = null
    
    // Simple step detection variables
    private var magnitudePrevious = 0f
    private val threshold = 12f // Adjust based on testing
    private var stepCount = 0

    fun startListening(onStep: (Int) -> Unit) {
        onStepDetected = onStep
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val magnitude = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
            val delta = magnitude - magnitudePrevious
            magnitudePrevious = magnitude

            if (delta > threshold) {
                stepCount++
                onStepDetected?.invoke(stepCount)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    
    fun resetStepCount(initialSteps: Int) {
        stepCount = initialSteps
    }
}
