package com.imoonday.advskills_re.component.enhancement

import com.google.gson.*
import com.imoonday.advskills_re.component.condition.*
import com.mojang.logging.*
import net.minecraft.text.*
import java.lang.reflect.*

object EnhancementSerializer : JsonDeserializer<Enhancement>, JsonSerializer<Enhancement> {

    private val LOGGER = LogUtils.getLogger()

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): Enhancement {
        val obj = json.asJsonObject
        val id = obj.get("id").asString
        val name = context.deserialize<Text>(obj.get("name"), Text::class.java)
        val description = obj.get("description").asString
        val descArg: ArgFormatter? = if (obj.has("descArg")) {
            try {
                context.deserialize(obj.get("descArg"), ArgFormatter::class.java)
            } catch (e: Exception) {
                LOGGER.error("Failed to deserialize descArg: $json", e)
                null
            }
        } else {
            null
        }
        val weight = context.deserialize<Weight>(obj.get("weight"), Weight::class.java)
        val operation = try {
            context.deserialize(obj.get("operation"), EnhancementOperation::class.java)
        } catch (e: Exception) {
            LOGGER.error("Failed to deserialize operation: $json", e)
            EnhancementOperation.NONE
        }
        val conditions = if (obj.has("conditions")) {
            context.deserialize(obj.get("conditions"), ConditionGroup::class.java)
        } else {
            ConditionGroup()
        }
        return when (operation) {
            EnhancementOperation.NONE -> LevelLessEnhancement(id, name, description, weight, conditions)
            EnhancementOperation.ADDITION -> {
                val value = obj.get("valuePerLvl").asDouble
                val maxLevel = obj.get("maxLevel").asInt
                IncrementEnhancement(id, name, description, value, maxLevel, weight, descArg, conditions)
            }

            EnhancementOperation.MULTIPLY_BASE -> {
                val value = obj.get("valuePerLvl").asDouble
                val maxLevel = obj.get("maxLevel").asInt
                MultiplyBaseEnhancement(id, name, description, value, maxLevel, weight, descArg, conditions)
            }

            EnhancementOperation.MULTIPLY_TOTAL -> {
                val value = obj.get("valuePerLvl").asDouble
                val maxLevel = obj.get("maxLevel").asInt
                MultiplyTotalEnhancement(id, name, description, value, maxLevel, weight, descArg, conditions)
            }
        }
    }

    override fun serialize(src: Enhancement, typeOfSrc: Type, context: JsonSerializationContext): JsonElement =
        JsonObject().apply {
            addProperty("id", src.id)
            add("name", context.serialize(src.name))
            addProperty("description", src.description)
            src.descArg?.let { add("descArg", context.serialize(it)) }
            if (src is LeveledEnhancement) {
                addProperty("valuePerLvl", src.valuePerLvl)
            }
            if (src !is LevelLessEnhancement) {
                addProperty("maxLevel", src.maxLevel)
            }
            add("operation", context.serialize(src.operation))
            add("weight", context.serialize(src.weight))
            add("conditions", context.serialize(src.conditions))
        }
}