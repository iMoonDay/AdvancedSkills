package com.imoonday.advskills_re.component.param

import com.imoonday.advskills_re.util.*
import net.minecraft.nbt.*
import net.minecraft.sound.*
import net.minecraft.util.*
import java.lang.reflect.*
import java.util.*
import java.util.function.*

sealed class Parameter {

    abstract val baseValue: Any
    abstract val enhancements: List<String>

    abstract fun asInt(): IntParameter?
    abstract fun asFloat(): FloatParameter?
    abstract fun asDouble(): DoubleParameter?
    open fun asString(): StringParameter = StringParameter(baseValue.toString(), enhancements)
    abstract fun asBoolean(): BooleanParameter
    open fun asSoundEvent(): SoundEventParameter = SoundEventParameter(null, enhancements)
    open fun asList(): ListParameter = ListParameter(listOf(baseValue), enhancements)

    abstract fun toNbt(): NbtCompound
    open fun writeEnhancements(nbt: NbtCompound) {
        if (enhancements.isNotEmpty()) {
            nbt.put("enhancements", enhancements.toNbtStringList())
        }
    }

    abstract fun getType(): Type

    companion object {

        @JvmStatic
        fun create(baseValue: Any, enhancements: List<String> = emptyList()): Parameter = when (baseValue) {
            is Supplier<*> -> create(baseValue.get(), enhancements)
            is Optional<*> -> {
                val value = baseValue.orElse(null)
                if (value is SoundEvent) {
                    SoundEventParameter(value, enhancements)
                } else if (value != null) {
                    create(value, enhancements)
                } else {
                    create("", enhancements)
                }
            }

            is Number -> when (baseValue) {
                is Int, is Long, is Short, is Byte -> IntParameter(baseValue.toInt(), enhancements)
                is Float -> FloatParameter(baseValue, enhancements)
                else -> DoubleParameter(baseValue.toDouble(), enhancements)
            }

            is Boolean -> BooleanParameter(baseValue, enhancements)
            is SoundEvent -> SoundEventParameter(baseValue, enhancements)
            is StringIdentifiable -> StringParameter(baseValue.asString(), enhancements)
            is Collection<*> -> ListParameter(baseValue.map(ListParameter.PrimitiveType.Companion::parse), enhancements)
            else -> StringParameter(baseValue.toString(), enhancements)
        }

        @JvmStatic
        fun fromNbt(nbt: NbtCompound): Parameter? {
            val type = nbt.getInt("type")
            val enhancements = nbt.getList("enhancements", NbtElement.STRING_TYPE.toInt()).map { it.asString() }
            return when (type) {
                0 -> IntParameter(nbt.getInt("baseValue"), enhancements)
                1 -> FloatParameter(nbt.getFloat("baseValue"), enhancements)
                2 -> DoubleParameter(nbt.getDouble("baseValue"), enhancements)
                3 -> BooleanParameter(nbt.getBoolean("baseValue"), enhancements)
                4 -> StringParameter(nbt.getString("baseValue"), enhancements)
                5 -> SoundEventParameter(
                    SoundEvent.CODEC.parse(NbtOps.INSTANCE, nbt.get("baseValue")).result(),
                    enhancements
                )

                6 -> ListParameter(
                    nbt.getList("baseValue", NbtElement.COMPOUND_TYPE.toInt())
                        .castToList<NbtCompound, ListParameter.PrimitiveType>(
                            ListParameter.PrimitiveType.Companion::fromNbt
                        ),
                    enhancements
                )

                else -> null
            }
        }
    }
}