package com.example.data.local

import androidx.room.TypeConverter
import org.json.JSONArray

class BoutiqueConverters {
  @TypeConverter
  fun fromStringList(value: List<String>): String {
    val array = JSONArray()
    value.forEach { array.put(it) }
    return array.toString()
  }

  @TypeConverter
  fun toStringList(value: String): List<String> {
    if (value.isBlank()) return emptyList()
    return try {
      val array = JSONArray(value)
      buildList(array.length()) {
        for (i in 0 until array.length()) {
          val item = array.optString(i)
          if (item.isNotBlank()) add(item)
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }
}
