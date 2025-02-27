package com.imoonday.advskills_re.component.enhancement

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.condition.*
import com.imoonday.advskills_re.util.*
import net.minecraft.nbt.*
import net.minecraft.text.*

sealed class Enhancement {

    abstract val id: String
    abstract val name: Text
    abstract val description: String
    abstract val descArg: ArgFormatter?
    abstract val maxLevel: Int
    abstract val operation: EnhancementOperation
    abstract val weight: Weight
    abstract val conditions: ConditionGroup

    open fun getValue(level: Int): Double = 0.0

    open fun getEnhancedValue(level: Int, baseValue: Double): Double = baseValue

    fun getEnhancedValue(level: Int, baseValue: Float): Float =
        getEnhancedValue(level, baseValue.toDouble()).toFloat()

    fun getEnhancedValue(level: Int, baseValue: Int): Int =
        getEnhancedValue(level, baseValue.toDouble()).toInt()

    open fun toNbt(): NbtCompound = NbtCompound().apply {
        putString("id", id)
        putString("name", Text.Serializer.toJson(name))
        putString("description", description)
        descArg?.let { putInt("descArg", it.ordinal) }
        putInt("maxLevel", maxLevel)
        putInt("operation", operation.ordinal)
        put("weight", weight.toNbt())
        put("conditions", conditions.toNbt())
    }

    companion object {

        @JvmStatic
        fun fromNbt(nbt: NbtCompound): Enhancement? {
            val id = nbt.getString("id")
            val name = Text.Serializer.fromJson(nbt.getString("name")) ?: Text.literal("???")
            val description = nbt.getString("description")
            val descArg = if (nbt.contains("descArg")) ArgFormatter.entries.getOrNull(nbt.getInt("descArg")) else null
            val maxLevel = nbt.getInt("maxLevel")
            val operation = EnhancementOperation.entries.getOrElse(nbt.getInt("operation")) { return null }
            val weight = Weight.fromNbt(nbt.getCompound("weight")) ?: Weight.Fixed(0)
            val conditions = ConditionGroup.fromNbt(nbt.getList("conditions", NbtElement.LIST_TYPE.toInt()))

            return when (operation) {
                EnhancementOperation.NONE -> LevelLessEnhancement(id, name, description, weight, conditions)
                EnhancementOperation.ADDITION -> {
                    val valuePerLvl = nbt.getDouble("valuePerLvl")
                    IncrementEnhancement(id, name, description, valuePerLvl, maxLevel, weight, descArg, conditions)
                }

                EnhancementOperation.MULTIPLY_BASE -> {
                    val valuePerLvl = nbt.getDouble("valuePerLvl")
                    MultiplyBaseEnhancement(id, name, description, valuePerLvl, maxLevel, weight, descArg, conditions)
                }

                EnhancementOperation.MULTIPLY_TOTAL -> {
                    val valuePerLvl = nbt.getDouble("valuePerLvl")
                    MultiplyTotalEnhancement(id, name, description, valuePerLvl, maxLevel, weight, descArg, conditions)
                }
            }
        }

        @JvmStatic
        inline fun <reified T : Number> calculateValue(
            enhancements: Map<Enhancement, EnhancementData>,
            baseValue: T
        ): T {
            val addition =
                enhancements.filter { it.key.operation == EnhancementOperation.ADDITION && it.value.activated }
                    .map { it.key.getValue(it.value.currentLevel) }
            val multiplyBase =
                enhancements.filter { it.key.operation == EnhancementOperation.MULTIPLY_BASE && it.value.activated }
                    .map { it.key.getValue(it.value.currentLevel) }
            val multiplyTotal =
                enhancements.filter { it.key.operation == EnhancementOperation.MULTIPLY_TOTAL && it.value.activated }
                    .map { it.key.getValue(it.value.currentLevel) }

            var value = baseValue.toDouble()
            value += addition.sum()
            var result = value
            multiplyBase.forEach { result += value * it }
            multiplyTotal.forEach { result *= 1.0 + it }
            return result.toNumber()
        }
    }
}

