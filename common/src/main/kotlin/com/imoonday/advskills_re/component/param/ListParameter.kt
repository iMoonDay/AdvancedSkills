package com.imoonday.advskills_re.component.param

import com.google.gson.*
import com.imoonday.advskills_re.util.*
import net.minecraft.nbt.*
import java.lang.reflect.*

data class ListParameter(
    override val baseValue: List<PrimitiveType>,
    override val enhancements: List<String>
) : Parameter() {

    constructor(baseValue: Collection<Any>, enhancements: List<String> = emptyList()) : this(
        baseValue.map(PrimitiveType.Companion::parse),
        enhancements
    )

    override fun asInt(): IntParameter = IntParameter(baseValue.size, enhancements)
    override fun asFloat(): FloatParameter = FloatParameter(baseValue.size.toFloat(), enhancements)
    override fun asDouble(): DoubleParameter = DoubleParameter(baseValue.size.toDouble(), enhancements)
    override fun asBoolean(): BooleanParameter = BooleanParameter(baseValue.isNotEmpty(), enhancements)
    override fun asString(): StringParameter =
        StringParameter(baseValue.joinToString(", ") { it.asString() }, enhancements)

    override fun asList(): ListParameter = this
    override fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("type", 6)
        put("baseValue", baseValue.toNbtList { it.toNbt() })
        writeEnhancements(this)
    }

    fun getIntList(): List<Int> = baseValue.mapNotNull { it.asInt() }
    fun getFloatList(): List<Float> = baseValue.mapNotNull { it.asFloat() }
    fun getDoubleList(): List<Double> = baseValue.mapNotNull { it.asDouble() }
    fun getBooleanList(): List<Boolean> = baseValue.mapNotNull { it.asBoolean() }
    fun getStringList(): List<String> = baseValue.map { it.asString() }

    override fun getType(): Type = List::class.java

    sealed class PrimitiveType {

        abstract fun asInt(): Int?
        abstract fun asFloat(): Float?
        abstract fun asDouble(): Double?
        abstract fun asBoolean(): Boolean?
        abstract fun asString(): String
        abstract fun toNbt(): NbtCompound

        override fun toString(): String = asString()

        data class PrimitiveInt(val value: Int) : PrimitiveType() {

            override fun asInt(): Int = value
            override fun asFloat(): Float = value.toFloat()
            override fun asDouble(): Double = value.toDouble()
            override fun asBoolean(): Boolean = value > 0
            override fun asString(): String = value.toString()
            override fun toNbt(): NbtCompound = NbtCompound().apply {
                putInt("type", 0)
                putInt("value", value)
            }
        }

        data class PrimitiveFloat(val value: Float) : PrimitiveType() {

            override fun asInt(): Int = value.toInt()
            override fun asFloat(): Float = value
            override fun asDouble(): Double = value.toDouble()
            override fun asBoolean(): Boolean = value > 0f
            override fun asString(): String = value.toString()
            override fun toNbt(): NbtCompound = NbtCompound().apply {
                putInt("type", 1)
                putFloat("value", value)
            }
        }

        data class PrimitiveDouble(val value: Double) : PrimitiveType() {

            override fun asInt(): Int = value.toInt()
            override fun asFloat(): Float = value.toFloat()
            override fun asDouble(): Double = value
            override fun asBoolean(): Boolean = value > 0.0
            override fun asString(): String = value.toString()
            override fun toNbt(): NbtCompound = NbtCompound().apply {
                putInt("type", 2)
                putDouble("value", value)
            }
        }

        data class PrimitiveBoolean(val value: Boolean) : PrimitiveType() {

            override fun asInt(): Int = if (value) 1 else 0
            override fun asFloat(): Float = if (value) 1f else 0f
            override fun asDouble(): Double = if (value) 1.0 else 0.0
            override fun asBoolean(): Boolean = value
            override fun asString(): String = value.toString()
            override fun toNbt(): NbtCompound = NbtCompound().apply {
                putInt("type", 3)
                putBoolean("value", value)
            }
        }

        data class PrimitiveString(val value: String) : PrimitiveType() {

            override fun asInt(): Int? = value.toIntOrNull()
            override fun asFloat(): Float? = value.toFloatOrNull()
            override fun asDouble(): Double? = value.toDoubleOrNull()
            override fun asBoolean(): Boolean? = value.toBooleanStrictOrNull()
            override fun asString(): String = value
            override fun toNbt(): NbtCompound = NbtCompound().apply {
                putInt("type", 4)
                putString("value", value)
            }
        }

        object Serializer : JsonDeserializer<PrimitiveType>, JsonSerializer<PrimitiveType> {

            override fun deserialize(
                json: JsonElement,
                typeOfT: Type,
                context: JsonDeserializationContext
            ): PrimitiveType {
                val jsonPrimitive = json.asJsonPrimitive
                return when {
                    jsonPrimitive.isNumber -> when (jsonPrimitive.asNumber) {
                        is Int, is Long, is Short, is Byte -> PrimitiveInt(jsonPrimitive.asInt)
                        is Float -> PrimitiveFloat(jsonPrimitive.asFloat)
                        else -> PrimitiveDouble(jsonPrimitive.asDouble)
                    }

                    jsonPrimitive.isBoolean -> PrimitiveBoolean(jsonPrimitive.asBoolean)
                    else -> PrimitiveString(jsonPrimitive.asString)
                }
            }

            override fun serialize(
                src: PrimitiveType,
                typeOfSrc: Type,
                context: JsonSerializationContext
            ): JsonElement = when (src) {
                is PrimitiveInt -> JsonPrimitive(src.value)
                is PrimitiveFloat -> JsonPrimitive(src.value)
                is PrimitiveDouble -> JsonPrimitive(src.value)
                is PrimitiveBoolean -> JsonPrimitive(src.value)
                is PrimitiveString -> JsonPrimitive(src.value)
            }
        }

        companion object {

            @JvmStatic
            fun fromNbt(nbt: NbtCompound): PrimitiveType? =
                if (nbt.contains("type")) {
                    when (nbt.getInt("type")) {
                        0 -> PrimitiveInt(nbt.getInt("value"))
                        1 -> PrimitiveFloat(nbt.getFloat("value"))
                        2 -> PrimitiveDouble(nbt.getDouble("value"))
                        3 -> PrimitiveBoolean(nbt.getBoolean("value"))
                        4 -> PrimitiveString(nbt.getString("value"))
                        else -> fromValue(nbt)
                    }
                } else fromValue(nbt)

            @JvmStatic
            fun fromValue(nbt: NbtCompound): PrimitiveType? =
                when (nbt.get("value")) {
                    is NbtInt -> PrimitiveInt(nbt.getInt("value"))
                    is NbtFloat -> PrimitiveFloat(nbt.getFloat("value"))
                    is NbtDouble -> PrimitiveDouble(nbt.getDouble("value"))
                    is NbtByte -> PrimitiveBoolean(nbt.getBoolean("value"))
                    is NbtString -> PrimitiveString(nbt.getString("value"))
                    else -> null
                }

            @JvmStatic
            fun parse(obj: Any?): PrimitiveType =
                when (obj) {
                    is Int, is Long, is Short, is Byte -> PrimitiveInt((obj as Number).toInt())
                    is Float -> PrimitiveFloat(obj)
                    is Double -> PrimitiveDouble(obj)
                    is Boolean -> PrimitiveBoolean(obj)
                    is String -> PrimitiveString(obj)
                    is PrimitiveType -> obj
                    else -> PrimitiveString(obj.toString())
                }
        }
    }
}