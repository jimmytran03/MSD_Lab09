package com.example.gps_location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    // latitude / longitude text state
    var latitude = mutableStateOf("Latitude: N/A")
    var longitude = mutableStateOf("Longitude: N/A")

    // permission request states
    var requested_ops = mutableStateOf(false)
    var denied_ops = mutableStateOf(false)

    // tracking state
    var started_tracking = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            Column {
                Text(text = latitude.value)
                Text(text = longitude.value)

                Button(
                    onClick = {
                        if (started_tracking.value)
                            removeLocationListener()
                        else
                            addLocationListener()
                    }
                ) {
                    if (started_tracking.value)
                        Text("Stop GPS tracking")
                    else
                        Text("Start GPS tracking")
                }
            }

            // launcher for permission requests
            val permission_launcher =
                rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->

                    val granted = results.values.reduce { acc, next -> acc && next }

                    if (!granted) {
                        denied_ops.value = true
                    }

                    requested_ops.value = false
                }

            if (requested_ops.value) {
                permission_launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }

            if (denied_ops.value) {
                showWhyNotificationNeeded {
                    denied_ops.value = false
                }
            }
        }
    }

    // start listening for GPS updates
    private fun addLocationListener() {

        // check permission
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requested_ops.value = true
            return
        }

        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 0f, location_listener)

        started_tracking.value = true
    }

    // stop GPS listening
    private fun removeLocationListener() {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        lm.removeUpdates(location_listener)

        latitude.value = "Latitude: N/A"
        longitude.value = "Longitude: N/A"

        started_tracking.value = false
    }

    // location listener
    private val location_listener = LocationListener { location: Location ->
        latitude.value = "Latitude: ${location.latitude}"
        longitude.value = "Longitude: ${location.longitude}"
    }

    @Composable
    fun showWhyNotificationNeeded(onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(text = "Location Permission") },
            text = {
                Text(
                    text = "This app requires access to the coarse and fine location permissions " +
                            "to track the location of this device. " +
                            "You can enable this permission in your system settings."
                )
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("Dismiss")
                }
            }
        )
    }
}
