package com.example.md_project_3132335_vsevolod_yushchuk.sensor

//Vsevolod Yushchuk
//3132335
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class AccelerometerManager(
    context: Context,
    private val onShake: () -> Unit
) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)



    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var initialized = false
    private var lastShakeTime = 0L

    override fun onSensorChanged(event: SensorEvent?) {

        event ?: return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        if (!initialized) {
            lastX = x
            lastY = y
            lastZ = z
            initialized = true
            return
        }

        val deltaX = kotlin.math.abs(x - lastX)
        val deltaY = kotlin.math.abs(y - lastY)
        val deltaZ = kotlin.math.abs(z - lastZ)

        lastX = x
        lastY = y
        lastZ = z

        if (deltaX > 4f || deltaY > 4f || deltaZ > 4f) {

            val now = System.currentTimeMillis()

            if (now - lastShakeTime > 1000) {
                lastShakeTime = now
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }
}