package com.imoonday.advskills_re.component.condition

import com.google.gson.*
import com.mojang.logging.*
import java.lang.reflect.*

object ObtainingConditionSerializer : JsonDeserializer<ObtainingCondition>, JsonSerializer<ObtainingCondition> {

    private val LOGGER = LogUtils.getLogger()

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): ObtainingCondition? {
        try {
            return ObtainingCondition.fromJson(json.asJsonObject)
        } catch (e: Exception) {
            LOGGER.error("Error deserializing obtaining condition", e)
            return null
        }
    }

    override fun serialize(
        src: ObtainingCondition,
        typeOfSrc: Type,
        context: JsonSerializationContext
    ): JsonElement = src.toJson()
}