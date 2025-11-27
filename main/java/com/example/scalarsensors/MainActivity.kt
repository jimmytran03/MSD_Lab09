package com.example.scalarsensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Column {
                Text(text = accelerometer.value)
                Text(text = gyroscope.value)
                Text(text = magnetic.value)
                Text(text = gravity.value)
                Text(text = linear.value)
                Text(text = rotation.value)
            }
        }

        // register the sensors
        registerSensors()

        // as we are only registering one sensor we will register it directly here
        var sm: SensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        if(sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null)
            sm.registerListener(rotation_listener, sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR), SensorManager.SENSOR_DELAY_UI)
    }

    // private function that will register our listeners for the sensors
    private fun registerSensors() {
        // get the sensor manager
        var sm: SensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        // check if we have a default sensor for the accelerometer sensor and if so register it
        if(sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null)
            sm.registerListener(acceleration_listener, sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_UI)

        // check if we have a default sensor for the gyroscope sensor and if so register it
        if(sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null)
            sm.registerListener(gyroscope_listener, sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE), SensorManager.SENSOR_DELAY_UI)

        // check if we have a default sensor for the magnetometer sensor and if so register it
        if(sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null)
            sm.registerListener(magnetic_listener, sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD), SensorManager.SENSOR_DELAY_UI)

        // check if we have a default sensor for the gravity virtual sensor and if so register it
        if(sm.getDefaultSensor(Sensor.TYPE_GRAVITY) != null)
            sm.registerListener(gravity_listener, sm.getDefaultSensor(Sensor.TYPE_GRAVITY), SensorManager.SENSOR_DELAY_UI)

        // check if we have a default sensor for the linear acceleration virtual sensor and if so register it
        if(sm.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION) != null)
            sm.registerListener(linear_listener, sm.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION), SensorManager.SENSOR_DELAY_UI)
    }

    // listener that will calculate the rotation vector based on the sensor values provided
    private var rotation_listener: SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {

            // unlike the other sensors we need to do a bit of work with the vector we have received in order to get the orientation.
            // first thing we need it to extract the rotation matrix from the vector and then using that
            // rotation matrix we can determine the orientation. the rotation matrix is a 4x4 matrix as a single dimension array
            // and the orientation vector is four elements long
            var rotation_matrix: FloatArray = FloatArray(size = 16) {0f}
            var orientation_vector: FloatArray = FloatArray(size = 4) {0f}
            SensorManager.getRotationMatrixFromVector(rotation_matrix, event!!.values)
            SensorManager.getOrientation(rotation_matrix, orientation_vector)

            // currently the orientation values are unitless but we will now convert them into degrees in order to make them
            // meaningful and much easier to interpret
            orientation_vector[0] = Math.toDegrees(orientation_vector[0].toDouble()).toFloat()
            orientation_vector[1] = Math.toDegrees(orientation_vector[1].toDouble()).toFloat()
            orientation_vector[2] = Math.toDegrees(orientation_vector[2].toDouble()).toFloat()

            rotation.value = "rotation (bearing degrees) Z: ${String.format("%.2f", orientation_vector[0])} ms-2\n" +
                    "rotation (pitch degrees) X: ${String.format("%.2f", orientation_vector[1])} ms-2\n" +
                    "rotation (roll degrees) Y: ${String.format("%.2f", orientation_vector[2])} ms-2\n"
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // we will do nothing here for the moment
        }
    }

    // sensor listener for the accelerometer sensor
    private var acceleration_listener: SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            accelerometer.value = "accelerometer X: ${String.format("%.2f",event!!.values[0])} ms-2\n" +
                    "accelerometer Y: ${String.format("%.2f",event!!.values[1])} ms-2\n" +
                    "accelerometer Z: ${String.format("%.2f",event!!.values[2])} ms-2\n"
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    }

    // sensor listener for the gyroscope sensor
    private var gyroscope_listener: SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            gyroscope.value = "gyroscope X: ${String.format("%.2f",event!!.values[0])} rad/s\n" +
                    "gyroscope Y: ${String.format("%.2f",event!!.values[1])} rad/s\n" +
                    "gyroscope Z: ${String.format("%.2f",event!!.values[2])} rad/s\n"
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    }

    // sensor listener for the magnetic sensor
    private var magnetic_listener: SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            magnetic.value = "magnetometer X: ${String.format("%.2f",event!!.values[0])} μT\n" +
                    "magnetometer Y: ${String.format("%.2f",event!!.values[1])} μT\n" +
                    "magnetometer Z: ${String.format("%.2f",event!!.values[2])} μT\n"
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    }

    // sensor listener for the gravity virtual sensor
    private var gravity_listener: SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            gravity.value = "gravity X: ${String.format("%.2f",event!!.values[0])} ms-2\n" +
                    "gravity Y: ${String.format("%.2f",event!!.values[1])} ms-2\n" +
                    "gravity Z: ${String.format("%.2f",event!!.values[2])} ms-2\n"
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    }

    // sensor listener for the linear accelerometer virtual sensor
    private var linear_listener: SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            linear.value = "linear X: ${String.format("%.2f",event!!.values[0])} ms-2\n" +
                    "linear Y: ${String.format("%.2f",event!!.values[1])} ms-2\n" +
                    "linear Z: ${String.format("%.2f",event!!.values[2])} ms-2\n"
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    }

    // variable that will hold the current text state of the rotation vector
    private var rotation = mutableStateOf("rotation vector: N/A")

    // strings that will display the current values of the sensors
    private var accelerometer = mutableStateOf("Accelerometer: N/A")
    private var gyroscope = mutableStateOf("Gyroscope: N/A")
    private var magnetic = mutableStateOf("Magnetic Field: N/A")
    private var gravity = mutableStateOf("Gravity: N/A")
    private var linear = mutableStateOf("Linear Acceleration: N/A")
}
