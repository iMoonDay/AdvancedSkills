package com.imoonday.advskills_re.component.param

import com.google.gson.*
import com.mojang.logging.*
import net.minecraft.sound.*
import java.lang.reflect.*
import java.util.*

object ParameterSerializer : JsonDeserializer<Parameter>, JsonSerializer<Parameter> {

    private val LOGGER = LogUtils.getLogger()

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): Parameter {
        val jsonObj = json.asJsonObject
        val enhancements =
            if (jsonObj.has("enhancements")) jsonObj.get(
                "enhancements"
            ).asJsonArray.map { it.asString } else emptyList()
        val baseValue = jsonObj.get("baseValue")
        try {
            return if (baseValue.isJsonPrimitive) {
                val primitive = baseValue.asJsonPrimitive
                when {
                    primitive.isNumber -> {
                        primitive.asString.let {
                            Parameter.create(
                                it.toIntOrNull()
                                    ?: it.toFloatOrNull()
                                    ?: it.toDoubleOrNull()
                                    ?: primitive.asNumber,
                                enhancements
                            )
                        }
                    }

                    primitive.isBoolean -> Parameter.create(primitive.asBoolean, enhancements)
                    else -> {
                        LOGGER.warn(
                            "Invalid primitive ${primitive.asString} with type: ${primitive.javaClass.name}"
                        )
                        Parameter.create(primitive.asString, enhancements)
                    }
                }
            } else if (baseValue.isJsonArray) {
                ListParameter(
                    baseValue.asJsonArray.map { context.deserialize(it, ListParameter.PrimitiveType::class.java) },
                    enhancements
                )
            } else if (baseValue.isJsonObject) {
                try {
                    SoundEventParameter(
                        context.deserialize<Optional<SoundEvent>>(
                            baseValue,
                            SoundEventParameter.soundType
                        ), enhancements
                    )
                } catch (e: Exception) {
                    LOGGER.warn("Invalid object ${baseValue.asJsonObject} with type: ${baseValue.javaClass.name}")
                    Parameter.create(baseValue.toString(), enhancements)
                }
            } else {
                LOGGER.warn("Unknown value $baseValue with type: ${baseValue.javaClass.name}")
                Parameter.create(baseValue.toString(), enhancements)
            }
        } catch (e: Exception) {
            LOGGER.warn("Invalid parameter: $jsonObj", e)
            return Parameter.create(jsonObj.toString(), enhancements)
        }
    }

    override fun serialize(
        src: Parameter,
        typeOfSrc: Type,
        context: JsonSerializationContext
    ): JsonElement {
        val json = JsonObject()
        val baseValue = src.baseValue
        val type = src.getType()
        json.add("baseValue", context.serialize(baseValue, type))
        if (src.enhancements.isNotEmpty()) {
            json.add("enhancements", JsonArray().apply {
                src.enhancements.forEach { add(it) }
            })
        }
        return json
    }
}