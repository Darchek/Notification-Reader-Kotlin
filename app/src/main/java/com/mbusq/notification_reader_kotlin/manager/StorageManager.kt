package com.mbusq.notification_reader_kotlin.manager

import android.content.Context
import com.mbusq.notification_reader_kotlin.model.NotificationData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object StorageManager {
    private const val MAX_ENTRIES = 100
    private val scope = CoroutineScope(Dispatchers.IO)

    fun saveNotification(context: Context, data: NotificationData) {
        /*val db = AppDatabase.getDatabase(context)
        scope.launch {
            db.notificationDao().insert(data)
            db.notificationDao().trim(MAX_ENTRIES)
        }
        
         */
    }

    fun getRecentNotifications(context: Context, callback: (List<NotificationData>) -> Unit) {
        /*val db = AppDatabase.getDatabase(context)
        scope.launch {
            val list = db.notificationDao().getRecentNotifications(MAX_ENTRIES)
            callback(list)
        }
        */

    }
}
