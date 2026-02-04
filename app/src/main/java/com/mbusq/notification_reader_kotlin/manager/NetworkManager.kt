package com.mbusq.notification_reader_kotlin.manager

import android.util.Log
import com.mbusq.notification_reader_kotlin.model.NotificationData
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

object NetworkManager {
    private val client = OkHttpClient()
    private const val BASE_URL = "http://192.168.1.205:5000"

    fun sendNotificationData(data: NotificationData) {
        val url = "$BASE_URL/notifications"

        val json = JSONObject()
        json.put("packageName", data.packageName)
        json.put("id", data.id)
        json.put("key", data.key)
        json.put("tag", data.tag)
        json.put("postTime", data.postTime)
        json.put("isClearable", data.isClearable)
        json.put("category", data.category)
        json.put("title", data.title)
        json.put("text", data.text)
        json.put("latitude", data.latitude)
        json.put("longitude", data.longitude)

        data.mediaInfo?.let {
            val mediaJson = JSONObject()
            mediaJson.put("title", it.title)
            mediaJson.put("artist", it.artist)
            mediaJson.put("album", it.album)
            mediaJson.put("duration", it.duration)
            mediaJson.put("state", it.state)
            mediaJson.put("currentTime", it.currentTime)
            json.put("mediaInfo", mediaJson)
        }

        data.messages?.let { msgs ->
            val msgsArray = JSONArray()
            msgs.forEach { msg ->
                val msgJson = JSONObject()
                msgJson.put("sender", msg.sender)
                msgJson.put("text", msg.text)
                msgJson.put("timestamp", msg.timestamp)
                msgsArray.put(msgJson)
            }
            json.put("messages", msgsArray)
        }

        val jsonMediaType = "application/json; charset=utf-8".toMediaType()
        val body = json.toString().toRequestBody(jsonMediaType)

        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("NetworkManager", "Failed to send data: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    Log.d("NetworkManager", "Data sent successfully! Server responded: ${response.code}")
                } else {
                    Log.e("NetworkManager", "Server error: ${response.code}")
                }
                response.close()
            }
        })
    }
}
