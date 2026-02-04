package com.mbusq.notification_reader_kotlin.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "notifications")
data class NotificationData(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val packageName: String,
    val id: Int,
    val key: String,
    val tag: String?,
    val postTime: Long,
    val isClearable: Boolean,
    val category: String?,
    val title: String?,
    val text: String?,
    val messages: List<MessageData>? = null,
    val mediaInfo: MediaInfo? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class MessageData(
    val sender: String?,
    val text: String?,
    val timestamp: Long
)

data class MediaInfo(
    val title: String?,
    val artist: String?,
    val album: String?,
    val duration: Long,
    val state: Int?,
    val currentTime: Long
)

class Converters {
    @TypeConverter
    fun fromMessageDataList(value: List<MessageData>?): String? {
        val gson = Gson()
        val type = object : TypeToken<List<MessageData>>() {}.type
        return gson.toJson(value, type)
    }

    @TypeConverter
    fun toMessageDataList(value: String?): List<MessageData>? {
        val gson = Gson()
        val type = object : TypeToken<List<MessageData>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromMediaInfo(value: MediaInfo?): String? {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun toMediaInfo(value: String?): MediaInfo? {
        val gson = Gson()
        return gson.fromJson(value, MediaInfo::class.java)
    }
}
