package moe.matsuri.nb4a.utils

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import moe.matsuri.nb4a.SingBoxOptions
import java.lang.reflect.Modifier
import java.lang.reflect.ParameterizedType
import java.util.LinkedHashMap
import java.util.LinkedHashSet

/**
 * Unified JSON engine powered by kotlinx-serialization-json (replacing legacy Gson).
 */
object JsonUtil {

    val prettyJson: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = false
    }

    val compactJson: Json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = false
    }

    @JvmStatic
    fun toJson(value: Any?): String =
        prettyJson.encodeToString(JsonElement.serializer(), toJsonElement(value))

    @JvmStatic
    fun toCompactJson(value: Any?): String =
        compactJson.encodeToString(JsonElement.serializer(), toJsonElement(value))

    @JvmStatic
    fun prettyPrint(rawJson: String): String {
        val el = prettyJson.parseToJsonElement(rawJson)
        return prettyJson.encodeToString(JsonElement.serializer(), el)
    }

    @JvmStatic
    fun parseJsonElement(rawJson: String?): JsonElement? {
        if (rawJson.isNullOrBlank()) return null
        return compactJson.parseToJsonElement(rawJson)
    }

    @JvmStatic
    fun parseJsonObject(rawJson: String?): JsonObject? {
        val el = parseJsonElement(rawJson) ?: return null
        return el as? JsonObject
    }

    @JvmStatic
    fun parseToMap(rawJson: String?): MutableMap<String, Any?> {
        val obj = parseJsonObject(rawJson) ?: return LinkedHashMap()
        return jsonObjectToMap(obj)
    }

    @JvmStatic
    fun parseToList(rawJson: String?): List<Any?> {
        val el = parseJsonElement(rawJson) as? JsonArray ?: return emptyList()
        return el.map { jsonElementToAny(it) }
    }

    @JvmStatic
    fun parseToSet(rawJson: String?): Set<Any?> {
        val el = parseJsonElement(rawJson) as? JsonArray ?: return emptySet()
        return el.mapTo(LinkedHashSet()) { jsonElementToAny(it) }
    }

    @JvmStatic
    fun toMap(value: Any?): MutableMap<String, Any?> {
        val el = toJsonElement(value)
        return if (el is JsonObject) jsonObjectToMap(el) else LinkedHashMap()
    }

    @JvmStatic
    fun singBoxOptionToMap(src: SingBoxOptions.SingBoxOption): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = if (src is SingBoxOptions.CustomSingBoxOption) {
            parseToMap(src.config)
        } else {
            val rawObj = pojoToJsonObject(src)
            jsonObjectToMap(rawObj)
        }
        if (src._hack_config_map != null && src._hack_config_map.isNotEmpty()) {
            Util.mergeMap(map, src._hack_config_map)
        }
        val customCfg = src._hack_custom_config
        if (!customCfg.isNullOrBlank()) {
            Util.mergeJSON(map, customCfg)
        }
        return map
    }

    @JvmStatic
    fun toJsonElement(value: Any?): JsonElement = when (value) {
        null -> JsonNull
        is JsonElement -> value
        is Boolean -> JsonPrimitive(value)
        is Number -> JsonPrimitive(value)
        is String -> JsonPrimitive(value)
        is Char -> JsonPrimitive(value.toString())
        is Enum<*> -> JsonPrimitive(value.name)
        is SingBoxOptions.SingBoxOption -> mapToJsonObject(singBoxOptionToMap(value))
        is Map<*, *> -> mapToJsonObject(value)
        is Iterable<*> -> JsonArray(value.map { toJsonElement(it) })
        is Array<*> -> JsonArray(value.map { toJsonElement(it) })
        is IntArray -> JsonArray(value.map { JsonPrimitive(it) })
        is LongArray -> JsonArray(value.map { JsonPrimitive(it) })
        is DoubleArray -> JsonArray(value.map { JsonPrimitive(it) })
        is FloatArray -> JsonArray(value.map { JsonPrimitive(it) })
        is BooleanArray -> JsonArray(value.map { JsonPrimitive(it) })
        is ByteArray -> JsonArray(value.map { JsonPrimitive(it.toInt()) })
        else -> pojoToJsonObject(value)
    }

    private fun mapToJsonObject(map: Map<*, *>): JsonObject {
        val out = LinkedHashMap<String, JsonElement>()
        for ((k, v) in map) {
            if (k == null || v == null) continue
            out[k.toString()] = toJsonElement(v)
        }
        return JsonObject(out)
    }

    private fun pojoToJsonObject(obj: Any): JsonObject {
        val out = LinkedHashMap<String, JsonElement>()
        var cls: Class<*>? = obj.javaClass
        val hierarchy = mutableListOf<Class<*>>()
        while (cls != null && cls != Any::class.java) {
            hierarchy.add(cls)
            cls = cls.superclass
        }
        for (c in hierarchy.asReversed()) {
            for (field in c.declaredFields) {
                val mods = field.modifiers
                if (Modifier.isStatic(mods) || Modifier.isTransient(mods)) continue
                if (field.isSynthetic) continue
                field.isAccessible = true
                val value = field.get(obj) ?: continue
                val key = field.getAnnotation(JsonName::class.java)?.value ?: field.name
                out[key] = toJsonElement(value)
            }
        }
        return JsonObject(out)
    }

    fun jsonObjectToMap(obj: JsonObject): MutableMap<String, Any?> {
        val out = LinkedHashMap<String, Any?>()
        for ((k, v) in obj) {
            out[k] = jsonElementToAny(v)
        }
        return out
    }

    fun jsonElementToAny(el: JsonElement): Any? = when (el) {
        is JsonNull -> null
        is JsonPrimitive -> {
            if (el.isString) {
                el.content
            } else {
                el.booleanOrNull ?: el.longOrNull ?: el.doubleOrNull ?: el.content
            }
        }
        is JsonArray -> el.mapTo(ArrayList(el.size)) { jsonElementToAny(it) }
        is JsonObject -> jsonObjectToMap(el)
    }

    @JvmStatic
    fun <T : Any> fromJsonToObject(rawJson: String, clazz: Class<T>): T {
        val obj = parseJsonObject(rawJson) ?: JsonObject(emptyMap())
        val instance = clazz.getDeclaredConstructor().apply { isAccessible = true }.newInstance()
        var cls: Class<*>? = clazz
        while (cls != null && cls != Any::class.java) {
            for (field in cls.declaredFields) {
                val mods = field.modifiers
                if (Modifier.isStatic(mods) || Modifier.isTransient(mods) || field.isSynthetic) continue
                val key = field.getAnnotation(JsonName::class.java)?.value ?: field.name
                val el = obj[key] ?: continue
                if (el is JsonNull) continue
                field.isAccessible = true
                val converted = convertElementForField(el, field.type, field.genericType)
                if (converted != null) {
                    field.set(instance, converted)
                }
            }
            cls = cls.superclass
        }
        return instance
    }

    private fun convertElementForField(el: JsonElement, type: Class<*>, genericType: java.lang.reflect.Type): Any? {
        if (JsonElement::class.java.isAssignableFrom(type)) return el
        if (type == String::class.java) {
            return if (el is JsonPrimitive) el.content else compactJson.encodeToString(JsonElement.serializer(), el)
        }
        if (type == Boolean::class.java || type == java.lang.Boolean::class.java) {
            return (el as? JsonPrimitive)?.booleanOrNull ?: (el as? JsonPrimitive)?.content?.toBooleanStrictOrNull()
        }
        if (type == Int::class.java || type == java.lang.Integer::class.java) {
            return (el as? JsonPrimitive)?.longOrNull?.toInt() ?: (el as? JsonPrimitive)?.content?.toIntOrNull()
        }
        if (type == Long::class.java || type == java.lang.Long::class.java) {
            return (el as? JsonPrimitive)?.longOrNull ?: (el as? JsonPrimitive)?.content?.toLongOrNull()
        }
        if (type == Double::class.java || type == java.lang.Double::class.java) {
            return (el as? JsonPrimitive)?.doubleOrNull ?: (el as? JsonPrimitive)?.content?.toDoubleOrNull()
        }
        if (List::class.java.isAssignableFrom(type) && el is JsonArray) {
            val elemType = (genericType as? ParameterizedType)?.actualTypeArguments?.firstOrNull() as? Class<*>
            return el.map { item ->
                if (elemType == String::class.java && item is JsonPrimitive) item.content
                else jsonElementToAny(item)
            }
        }
        if (Map::class.java.isAssignableFrom(type) && el is JsonObject) {
            return jsonObjectToMap(el)
        }
        if (type == Any::class.java) {
            return jsonElementToAny(el)
        }
        return null
    }
}
