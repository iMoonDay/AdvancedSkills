package com.imoonday.advskills_re.component.param

import net.minecraft.nbt.*
import java.lang.reflect.*

data class BooleanParameter(
    override val baseValue: Boolean,
    override val enhancements: List<String>
) : Parameter() {

    override fun asInt(): IntParameter? = null
    override fun asFloat(): FloatParameter? = null
    override fun asDouble(): DoubleParameter? = null
    override fun asBoolean(): BooleanParameter = this
    override fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("type", 3)
        putBoolean("baseValue", baseValue)
        writeEnhancements(this)
    }

    override fun getType(): Type = Boolean::class.java
}