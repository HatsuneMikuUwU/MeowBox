package io.nekohasekai.sagernet.fmt.json

import androidx.room.TypeConverter
import moe.matsuri.nb4a.utils.JsonUtil

object JsonConverters {

    @JvmStatic
    @TypeConverter
    fun toJson(value: Any?): String {
        if (value is Collection<*> && value.isEmpty()) return ""
        return JsonUtil.toJson(value)
    }

    @JvmStatic
    @TypeConverter
    fun toList(value: String?): List<Any?> {
        if (value.isNullOrBlank()) return emptyList()
        return JsonUtil.parseToList(value)
    }

    @JvmStatic
    @TypeConverter
    fun toSet(value: String?): Set<Any?> {
        if (value.isNullOrBlank()) return emptySet()
        return JsonUtil.parseToSet(value)
    }
}
