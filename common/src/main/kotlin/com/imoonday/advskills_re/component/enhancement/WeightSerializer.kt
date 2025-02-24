package com.imoonday.advskills_re.component.enhancement

import com.google.gson.*
import com.google.gson.reflect.*
import com.mojang.logging.*
import java.lang.reflect.*

object WeightSerializer : JsonDeserializer<Weight>, JsonSerializer<Weight> {

    private val LOGGER = LogUtils.getLogger()

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): Weight {
        try {
            when {
                json.isJsonPrimitive -> return Weight.Fixed(json.asInt)
                json.isJsonObject -> {
                    val obj = json.asJsonObject
                    when {
                        obj.has("min") && obj.has("max") ->
                            return Weight.Random(IntRange(obj.get("min").asInt, obj.get("max").asInt))

                        obj.has("multiplier") -> return Weight.Multiplier(obj.get("multiplier").asDouble)
                        obj.has("map") -> {
                            val map = context.deserialize<Map<Int, Int>>(
                                obj.get("map"),
                                object : TypeToken<Map<Int, Int>>() {}.type
                            )
                            val default = obj.get("default").asInt
                            return Weight.Custom(map, default)
                        }

                        obj.has("expression") -> return Weight.Expression(obj.get("expression").asString)
                        obj.has("filePath") -> return Weight.File(obj.get("filePath").asString)
                        obj.has("start") && obj.has("increment") ->
                            return Weight.Incremental(obj.get("start").asInt, obj.get("increment").asInt)
                    }
                }
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to deserialize weight: $json", e)
        }
        return Weight.Fixed(0)
    }

    override fun serialize(src: Weight, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return when (src) {
            is Weight.Fixed -> JsonPrimitive(src.weight)

            is Weight.Random -> JsonObject().apply {
                addProperty("min", src.range.first)
                addProperty("max", src.range.last)
            }

            is Weight.Multiplier -> JsonObject().apply {
                addProperty("multiplier", src.multiplier)
            }

            is Weight.Custom -> JsonObject().apply {
                add("map", context.serialize(src.map))
                addProperty("default", src.default)
            }

            is Weight.Expression -> JsonObject().apply {
                addProperty("expression", src.expression)
            }

            is Weight.File -> JsonObject().apply {
                addProperty("filePath", src.filePath)
            }

            is Weight.Incremental -> JsonObject().apply {
                addProperty("start", src.start)
                addProperty("increment", src.increment)
            }
        }
    }
}