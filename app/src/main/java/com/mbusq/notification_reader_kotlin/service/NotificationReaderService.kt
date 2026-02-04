package com.mbusq.notification_reader_kotlin.service

import android.Manifest
import android.app.Notification
import android.content.pm.PackageManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Bundle
import android.os.Parcelable
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.os.BundleCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.mbusq.notification_reader_kotlin.manager.NetworkManager
import com.mbusq.notification_reader_kotlin.manager.StorageManager
import com.mbusq.notification_reader_kotlin.model.MessageData
import com.mbusq.notification_reader_kotlin.model.NotificationData
import com.mbusq.notification_reader_kotlin.model.MediaInfo

class NotificationReaderService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotificationReader", "System has successfully bound to our service!")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            val notificationData = parseNotification(sbn)

            // Save to database
            StorageManager.saveNotification(this, notificationData)

            getCurrentLocation(notificationData)
            Log.d("NotificationReader", ">>> RECEIVED! From: ${notificationData.packageName} | Title: ${notificationData.title} | Text: ${notificationData.text}")
        } catch (e: Exception) {
            Log.e("NotificationReader", "Error processing notification", e)
        }
    }

    private fun parseNotification(sbn: StatusBarNotification): NotificationData {
        val packageName = sbn.packageName
        val id = sbn.id
        val key = sbn.key
        val tag = sbn.tag
        val postTime = sbn.postTime
        val isClearable = sbn.isClearable
        val extras = sbn.notification.extras
        val category = sbn.notification.category

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()

        val mediaInfo = getMediaInfo(extras)

        val messages = mutableListOf<MessageData>()
        val rawMessages = BundleCompat.getParcelableArray(
            extras,
            Notification.EXTRA_MESSAGES,
            Parcelable::class.java
        )
        if (rawMessages != null) {
            for (message in rawMessages) {
                val mBundle = message as Bundle
                val sender = mBundle.getCharSequence("sender")?.toString()
                val mText = mBundle.getCharSequence("text")?.toString()
                val timestamp = mBundle.getLong("time")
                messages.add(MessageData(sender, mText, timestamp))
            }
        }

        return NotificationData(
            packageName = packageName,
            id = id,
            key = key,
            tag = tag,
            postTime = postTime,
            isClearable = isClearable,
            category = category,
            title = title,
            text = text,
            messages = messages.ifEmpty { null },
            mediaInfo = mediaInfo
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // Handle logic if needed
    }

    private fun getCurrentLocation(notificationData: NotificationData) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            NetworkManager.sendNotificationData(notificationData)
            return
        }

        val locationRequest = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .build()

        fusedLocationClient.getCurrentLocation(locationRequest, null)
            .addOnSuccessListener { location ->
                val updatedData = if (location != null) {
                    notificationData.copy(latitude = location.latitude, longitude = location.longitude)
                } else {
                    notificationData
                }
                NetworkManager.sendNotificationData(updatedData)
            }
            .addOnFailureListener {
                NetworkManager.sendNotificationData(notificationData)
            }
    }

    private fun getMediaInfo(extras: Bundle): MediaInfo? {
        val token = extras.getParcelable(Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java)

        if (token != null) {
            val controller = MediaController(applicationContext, token)
            val metadata = controller.metadata
            val playbackState = controller.playbackState

            var title: String? = null
            var artist: String? = null
            var album: String? = null
            var duration: Long = 0
            var state: Int? = null
            var currentTime: Long = 0

            if (metadata != null) {
                title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
                artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)
                album = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM)
                duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION)
            }

            if (playbackState != null) {
                state = playbackState.state
                val lastPos = playbackState.position
                val lastUpdate = playbackState.lastPositionUpdateTime
                val speed = playbackState.playbackSpeed

                currentTime = if (state == PlaybackState.STATE_PLAYING && lastUpdate > 0) {
                    val timeDiff = SystemClock.elapsedRealtime() - lastUpdate
                    lastPos + (timeDiff * speed).toLong()
                } else {
                    lastPos
                }
            }

            return MediaInfo(title, artist, album, duration, state, currentTime)
        }
        return null
    }

}