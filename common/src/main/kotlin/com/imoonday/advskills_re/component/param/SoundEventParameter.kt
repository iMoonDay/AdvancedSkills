package com.imoonday.advskills_re.component.param

import com.google.gson.reflect.*
import net.minecraft.nbt.*
import net.minecraft.sound.*
import java.lang.reflect.*
import java.util.*
import kotlin.jvm.optionals.*

data class SoundEventParameter(
    override val baseValue: Optional<SoundEvent>,
    override val enhancements: List<String>
) : Parameter() {

    constructor(baseValue: SoundEvent?, enhancements: List<String>) : this(
        Optional.ofNullable(baseValue),
        enhancements
    )

    override fun asInt(): IntParameter? = null
    override fun asFloat(): FloatParameter? = null
    override fun asDouble(): DoubleParameter? = null
    override fun asBoolean(): BooleanParameter = BooleanParameter(true, enhancements)
    override fun asString(): StringParameter = StringParameter(baseValue.orElse(null)?.id.toString(), enhancements)
    override fun asSoundEvent(): SoundEventParameter = this
    override fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("type", 5)
        baseValue.ifPresent {
            val tag =
                SoundEvent.CODEC.encodeStart(NbtOps.INSTANCE, it).result().getOrNull()
            if (tag != null) {
                put("baseValue", tag)
            }
        }
        writeEnhancements(this)
    }

    override fun getType(): Type = soundType

    companion object {

        @JvmStatic
        val soundType: Type = object : TypeToken<Optional<SoundEvent>>() {}.type
    }
}