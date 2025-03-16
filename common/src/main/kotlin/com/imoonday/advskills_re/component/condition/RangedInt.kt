package com.imoonday.advskills_re.component.condition

import net.minecraft.nbt.*
import java.util.function.*

data class RangedInt(val min: Int, val max: Int) : Predicate<Number> {

    val fixed: Boolean = min == max

    constructor(value: Int) : this(value, value)

    constructor() : this(Int.MIN_VALUE, Int.MAX_VALUE)

    init {
        require(min <= max) { "Invalid range: $min..$max" }
    }

    fun writeNbt(tag: NbtCompound = NbtCompound()): NbtCompound {
        tag.putInt("min", min)
        tag.putInt("max", max)
        return tag
    }

    override fun test(value: Number): Boolean {
        val longValue = value.toLong()
        return longValue >= min.toLong() && longValue <= max.toLong()
    }

    override fun toString(): String = when {
        min == max -> "$min"
        min == Int.MIN_VALUE && max == Int.MAX_VALUE -> "*"
        min == Int.MIN_VALUE -> "..$max"
        max == Int.MAX_VALUE -> "$min.."
        else -> "$min..$max"
    }

    override fun hashCode(): Int = 31 * min + max

    override fun equals(other: Any?): Boolean = other is RangedInt && other.min == min && other.max == max

    companion object {

        @JvmStatic
        fun parse(range: String): RangedInt {
            if (range == "*") {
                return RangedInt()
            } else if (range.toIntOrNull() != null) {
                return RangedInt(range.toInt())
            } else {
                val regex = Regex("^([+-]?\\d*)\\.\\.([+-]?\\d*)$")
                val match = regex.matchEntire(range)
                return if (match != null) {
                    val (min, max) = match.destructured
                    RangedInt(min.toIntOrNull() ?: Int.MIN_VALUE, max.toIntOrNull() ?: Int.MAX_VALUE)
                } else {
                    RangedInt()
                }
            }
        }

        @JvmStatic
        fun fromNbt(tag: NbtCompound): RangedInt = RangedInt(
            if (tag.contains("min")) tag.getInt("min") else Int.MIN_VALUE,
            if (tag.contains("max")) tag.getInt("max") else Int.MAX_VALUE
        )
    }
}

infix fun Number.inRange(range: RangedInt) = range.test(this)