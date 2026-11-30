package io.nekohasekai.sagernet.fmt.json;

import androidx.room.TypeConverter;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import moe.matsuri.nb4a.utils.JavaUtil;
import moe.matsuri.nb4a.utils.JsonUtil;

public class JsonConverters {

    @TypeConverter
    public static String toJson(Object value) {
        if (value instanceof Collection) {
            if (((Collection<?>) value).isEmpty()) return "";
        }
        return JsonUtil.toJson(value);
    }

    @TypeConverter
    public static List toList(String value) {
        if (JavaUtil.isNullOrBlank(value)) return CollectionsKt.listOf();
        return JsonUtil.parseToList(value);
    }

    @TypeConverter
    public static Set toSet(String value) {
        if (JavaUtil.isNullOrBlank(value)) return SetsKt.setOf();
        return JsonUtil.parseToSet(value);
    }

}
