package com.imoonday.advskills_re.component.param

import net.minecraft.nbt.*
import java.lang.reflect.*

data class IntParameter(
    override val baseValue: Int,
    override val enhancements: List<String>
) : Parameter() {

    override fun asInt(): IntParameter = this
    override fun asFloat(): FloatParameter = FloatParameter(baseValue.toFloat(), enhancements)
    override fun asDouble(): DoubleParameter = DoubleParameter(baseValue.toDouble(), enhancements)
    override fun asBoolean(): BooleanParameter = BooleanParameter(baseValue > 0, enhancements)
    override fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("type", 0)
        putInt("baseValue", baseValue)
        writeEnhancements(this)
    }

    override fun getType(): Type = Int::class.java
}