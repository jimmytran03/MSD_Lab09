package com.example.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Column {
                TextButton(onClick = { triggerNotifcation() }) {
                    Text("Trigger Notification")
                }
            }

            val permission_launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) {
                if(!it)
                    denied_notification.value = true
                requested_notification.value = false
            }
            if(requested_notification.value)
                permission_launcher.launch(Manifest.permission.POST_NOTIFICATIONS)

            if(denied_notification.value) {
                showWhyNotificationNeeded {
                    denied_notification.value = false
                }
            }
        }
    }

    // track if we have asked for the permission and if it was denied
    var requested_notification = mutableStateOf(false)
    var denied_notification = mutableStateOf(false)

    private fun triggerNotifcation() {
        // first we need to get access to the notification manager
        var nm: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // if we are using a version of android that is oreo and abover we will need a notification channel for sending the message
        // android prior to oreo did not require this
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nc = NotificationChannel(
                "MY_CHANNEL_ID",
                "My Notification",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            // configure the channel
            nc.description = "description of our channel"
            nc.vibrationPattern = longArrayOf(0, 1000)
            nc.enableVibration(true)
            nm.createNotificationChannel(nc)
        }

        // build and show the notification
        var nb: NotificationCompat.Builder = NotificationCompat.Builder(this, "MY_CHANNEL_ID")
        nb.setDefaults(Notification.DEFAULT_ALL)
        nb.setWhen(System.currentTimeMillis())
        nb.setSmallIcon(R.mipmap.ic_launcher)
        nb.setTicker("My notification ticker text")
        nb.setContentTitle("Notificaiton title")
        nb.setContentText("The long text of the notification itself")
        nb.setContentInfo("The content info text")

        // before we make the notifications check that we have the permsiion firs, if we have it then make the notificaotion if not
        // then alter the class variable indicationg that we need to request the permsission
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
            nm.notify(1, nb.build())
        else
            requested_notification.value =true
    }
}

@Composable
fun showWhyNotificationNeeded(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(text = "Notification Permission") },
        text = { Text(text = "This app requires access to the Notifications permission so that the Trigger Notification button can show a no") },
        confirmButton = {
            TextButton(onClick = { onDismiss() }) {
                Text(text = "Dismiss")
            }
        }
    )
}
