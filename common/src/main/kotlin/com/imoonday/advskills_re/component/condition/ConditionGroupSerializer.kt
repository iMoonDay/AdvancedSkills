package com.imoonday.advskills_re.component.condition

import com.google.gson.*
import com.google.gson.reflect.*
import java.lang.reflect.*

object ConditionGroupSerializer : JsonSerializer<ConditionGroup>, JsonDeserializer<ConditionGroup> {

    override fun serialize(src: ConditionGroup, typeOfSrc: Type, context: JsonSerializationContext): JsonElement =
        context.serialize(src.conditions)

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): ConditionGroup {
        val list = try {
            context.deserialize<List<List<ObtainingCondition>>>(
                json, object : TypeToken<List<List<ObtainingCondition>>>() {}.type
            )
        } catch (e: Exception) {
            emptyList()
        }
        return ConditionGroup(list)
    }
}