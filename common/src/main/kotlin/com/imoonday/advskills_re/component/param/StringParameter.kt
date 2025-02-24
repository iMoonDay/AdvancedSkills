package com.imoonday.advskills_re.component.param

import com.imoonday.advskills_re.util.*
import net.minecraft.nbt.*
import net.minecraft.registry.*
import java.lang.reflect.*

data class StringParameter(
    override val baseValue: String,
    override val enhancements: List<String>
) : Parameter() {

    override fun asInt(): IntParameter? = baseValue.toIntOrNull()?.let { IntParameter(it, enhancements) }
    override fun asFloat(): FloatParameter? = baseValue.toFloatOrNull()?.let { FloatParameter(it, enhancements) }
    override fun asDouble(): DoubleParameter? =
        baseValue.toDoubleOrNull()?.let { DoubleParameter(it, enhancements) }

    override fun asBoolean(): BooleanParameter = BooleanParameter(baseValue.toBoolean(), enhancements)

    override fun asString(): StringParameter = this
    override fun asSoundEvent(): SoundEventParameter =
        SoundEventParameter(Registries.SOUND_EVENT.getOrEmpty(baseValue.toIdentifier()), enhancements)

    override fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("type", 4)
        putString("baseValue", baseValue)
        writeEnhancements(this)
    }

    override fun getType(): Type = String::class.java
}