package com.imoonday.advskills_re.component.param

import net.minecraft.nbt.*
import java.lang.reflect.*

data class DoubleParameter(
    override val baseValue: Double,
    override val enhancements: List<String>
) : Parameter() {

    override fun asInt(): IntParameter = IntParameter(baseValue.toInt(), enhancements)
    override fun asFloat(): FloatParameter = FloatParameter(baseValue.toFloat(), enhancements)
    override fun asDouble(): DoubleParameter = this
    override fun asBoolean(): BooleanParameter = BooleanParameter(baseValue > 0.0, enhancements)
    override fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("type", 2)
        putDouble("baseValue", baseValue)
        writeEnhancements(this)
    }

    override fun getType(): Type = Double::class.java
}