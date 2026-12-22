package com.icestream.iptv.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class FavoritesStore(context: Context) {

    private val prefs = context.getSharedPreferences("icestream_favorites", Context.MODE_PRIVATE)

    fun load(): List<Channel> {
        val raw = prefs.getString("favorites", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val obj = array.getJSONObject(index)
                Channel(
                    name = obj.getString("name"),
                    url = obj.getString("url"),
                    logoUrl = obj.optString("logo").takeIf { it.isNotBlank() },
                    group = obj.optString("group").takeIf { it.isNotBlank() }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(channels: List<Channel>) {
        val array = JSONArray()
        channels.forEach { channel ->
            val obj = JSONObject()
            obj.put("name", channel.name)
            obj.put("url", channel.url)
            obj.put("logo", channel.logoUrl ?: "")
            obj.put("group", channel.group ?: "")
            array.put(obj)
        }
        prefs.edit().putString("favorites", array.toString()).apply()
    }
}
