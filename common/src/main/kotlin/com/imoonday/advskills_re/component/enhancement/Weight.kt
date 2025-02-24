package com.imoonday.advskills_re.component.enhancement

import com.imoonday.advskills_re.util.*
import com.mojang.logging.*
import net.minecraft.nbt.*
import net.objecthunter.exp4j.*
import kotlin.math.*

sealed class Weight {
    data class Fixed(val weight: Int) : Weight() {

        override fun getWeight(level: Int): Int = weight
        override fun toNbt(): NbtCompound = NbtCompound().apply {
            putInt("type", 0)
            putInt("weight", weight)
        }
    }

    data class Random(val range: IntRange) : Weight() {

        override fun getWeight(level: Int): Int = range.random()
        override fun toNbt(): NbtCompound = NbtCompound().apply {
            putInt("type", 1)
            putInt("min", range.first)
            putInt("max", range.last)
        }
    }

    data class Multiplier(val multiplier: Double) : Weight() {

        override fun getWeight(level: Int): Int = (multiplier * level).roundToInt()
        override fun toNbt(): NbtCompound = NbtCompound().apply {
            putInt("type", 2)
            putDouble("multiplier", multiplier)
        }
    }

    data class Custom(val map: Map<Int, Int>, val default: Int) : Weight() {

        override fun getWeight(level: Int): Int = map.getOrDefault(level, default)
        override fun toNbt(): NbtCompound = NbtCompound().apply {
            putInt("type", 3)
            put("map", map.toNbtCompound { k, v -> putInt(k.toString(), v) })
            putInt("default", default)
        }
    }

    data class Expression(val expression: String) : Weight() {

        override fun getWeight(level: Int): Int = eval(expression.replace("{level}", level.toString()))

        private fun eval(expression: String): Int = try {
            ExpressionBuilder(expression).build().evaluate().roundToInt()
        } catch (e: Exception) {
            LOGGER.warn("Failed to evaluate expression: $expression", e)
            0
        }

        override fun toNbt(): NbtCompound = NbtCompound().apply {
            putInt("type", 4)
            putString("expression", expression)
        }
    }

    data class File(val filePath: String) : Weight() {

        override fun getWeight(level: Int): Int = try {
            java.io.File(filePath.replace("{level}", level.toString())).readText().trim().toInt()
        } catch (e: Exception) {
            LOGGER.warn("Failed to read weight file: $filePath", e)
            0
        }

        override fun toNbt(): NbtCompound = NbtCompound().apply {
            putInt("type", 5)
            putString("filePath", filePath)
        }
    }

    data class Incremental(val start: Int, val increment: Int) : Weight() {

        override fun getWeight(level: Int): Int = start + (level - 1) * increment
        override fun toNbt(): NbtCompound = NbtCompound().apply {
            putInt("type", 6)
            putInt("start", start)
            putInt("increment", increment)
        }
    }

    abstract fun getWeight(level: Int): Int
    abstract fun toNbt(): NbtCompound

    companion object {

        private val LOGGER = LogUtils.getLogger()

        @JvmStatic
        fun fromNbt(nbt: NbtCompound): Weight? = when (nbt.getInt("type")) {
            0 -> Fixed(nbt.getInt("weight"))
            1 -> Random(IntRange(nbt.getInt("min"), nbt.getInt("max")))
            2 -> Multiplier(nbt.getDouble("multiplier"))
            3 -> Custom(
                nbt.getCompound("map").toStringMap { getInt(it) }
                    .mapNotNull { (it.key.toIntOrNull() ?: return@mapNotNull null) to it.value }
                    .toMap(),
                nbt.getInt("default")
            )

            4 -> Expression(nbt.getString("expression"))
            5 -> File(nbt.getString("filePath"))
            6 -> Incremental(nbt.getInt("start"), nbt.getInt("increment"))
            else -> null
        }
    }
}