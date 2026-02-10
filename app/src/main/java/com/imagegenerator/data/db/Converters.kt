package com.imagegenerator.data.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room类型转换器
 */
class Converters {
    private val gson = Gson()

    /**
     * 字符串列表转JSON字符串
     */
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return if (value == null) null else {
            gson.toJson(value)
        }
    }

    /**
     * JSON字符串转字符串列表
     */
    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return if (value == null) null else {
            val listType = object : TypeToken<List<String>>() {}.type
            gson.fromJson(value, listType)
        }
    }
}
