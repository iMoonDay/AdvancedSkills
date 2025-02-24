package com.imoonday.advskills_re.component.param

import net.minecraft.nbt.*
import java.lang.reflect.*

data class FloatParameter(
    override val baseValue: Float,
    override val enhancements: List<String>
) : Parameter() {

    override fun asInt(): IntParameter = IntParameter(baseValue.toInt(), enhancements)
    override fun asFloat(): FloatParameter = this
    override fun asDouble(): DoubleParameter = DoubleParameter(baseValue.toDouble(), enhancements)
    override fun asBoolean(): BooleanParameter = BooleanParameter(baseValue > 0f, enhancements)
    override fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("type", 1)
        putFloat("baseValue", baseValue)
        writeEnhancements(this)
    }

    override fun getType(): Type = Float::class.java
}