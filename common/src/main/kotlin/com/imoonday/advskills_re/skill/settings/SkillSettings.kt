package com.imoonday.advskills_re.skill.settings

import com.google.gson.*
import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.*
import com.mojang.logging.*
import net.minecraft.nbt.*
import net.minecraft.sound.*
import net.minecraft.text.*
import net.minecraft.util.*

data class SkillSettings(
    val id: Identifier,
    var name: Text,
    var description: Text,
    var icon: Identifier = id("unknown.png"),
    var types: Set<SkillType> = emptySet(),
    var cooldown: Int = 0,
    var rarity: SkillRarity,
    var disabled: Boolean = false,
    var weight: Int = rarity.weight,
    var drawable: Boolean = true,
    val parameters: MutableMap<String, Parameter> = mutableMapOf(),
    val enhancements: MutableList<Enhancement> = mutableListOf(),
) {

    constructor(
        id: String,
        types: Collection<SkillType> = emptyList(),
        cooldown: Int = 0,
        rarity: SkillRarity
    ) : this(
        id = id(id),
        name = translateSkill(id, "name"),
        description = translateSkill(id, "description"),
        icon = itemId(id),
        types = types.toSet(),
        cooldown = cooldown * 20,
        rarity = rarity
    )

    constructor(settings: SkillSettings) : this(
        id = settings.id,
        name = settings.name,
        description = settings.description,
        icon = settings.icon,
        types = settings.types.toSet(),
        cooldown = settings.cooldown,
        rarity = settings.rarity,
        disabled = settings.disabled,
        weight = settings.weight,
        drawable = settings.drawable,
        parameters = settings.parameters.toMutableMap(),
        enhancements = settings.enhancements.toMutableList()
    )

    fun withName(name: Text): SkillSettings {
        this.name = name
        return this
    }

    fun withDescription(description: Text): SkillSettings {
        this.description = description
        return this
    }

    fun withIcon(icon: Identifier): SkillSettings {
        this.icon = icon
        return this
    }

    fun withTypes(types: Collection<SkillType>): SkillSettings {
        this.types = LinkedHashSet(types)
        return this
    }

    fun addType(type: SkillType): SkillSettings {
        this.types += type
        return this
    }

    fun addTypeToTop(type: SkillType): SkillSettings {
        this.types = setOf(type) + this.types
        return this
    }

    fun addTypeToTopIfAbsent(type: SkillType): SkillSettings {
        if (type !in this.types) {
            addTypeToTop(type)
        }
        return this
    }

    fun withCooldown(cooldown: Int): SkillSettings {
        this.cooldown = cooldown
        return this
    }

    fun withRarity(rarity: SkillRarity): SkillSettings {
        this.rarity = rarity
        return this
    }

    fun withDisabled(disabled: Boolean): SkillSettings {
        this.disabled = disabled
        return this
    }

    fun withWeight(weight: Int): SkillSettings {
        this.weight = weight
        return this
    }

    fun withDrawable(drawable: Boolean): SkillSettings {
        this.drawable = drawable
        return this
    }

    fun withParameters(parameters: Map<String, Parameter>): SkillSettings {
        this.parameters.clear()
        this.parameters.putAll(parameters)
        return this
    }

    fun withEnhancements(enhancements: Collection<Enhancement>): SkillSettings {
        this.enhancements.clear()
        this.enhancements.addAll(enhancements)
        return this
    }

    fun addParameter(name: String, baseValue: Any, vararg enhancementIds: String): SkillSettings {
        parameters[name] = Parameter.create(baseValue, enhancementIds.toList())
        return this
    }

    fun addParameter(
        name: String,
        baseValue: Number,
        enhancementId: String,
        value: Double,
        operation: EnhancementOperation,
        maxLevel: Int,
        descArg: ArgFormatter?,
        genericText: Boolean = false
    ): SkillSettings {
        parameters[name] = Parameter.create(baseValue, listOf(enhancementId))
        return addEnhancement(enhancementId, value, operation, maxLevel, descArg, genericText)
    }

    fun addParameter(
        name: String,
        baseValue: Boolean,
        enhancementId: String,
        genericText: Boolean = false
    ): SkillSettings {
        parameters[name] = Parameter.create(baseValue, listOf(enhancementId))
        return addEnhancement(enhancementId, genericText)
    }

    fun addEnhancement(
        id: String,
        value: Double,
        operation: EnhancementOperation,
        maxLevel: Int,
        descArg: ArgFormatter?,
        genericText: Boolean = false
    ): SkillSettings {
        val name = createName(genericText, id)
        val descriptionKey = createDescriptionKey(genericText, id)
        val enhancement = when (operation) {
            EnhancementOperation.ADDITION -> IncrementEnhancement(
                id = id,
                name = name,
                description = descriptionKey,
                valuePerLvl = value,
                maxLevel = maxLevel,
                weight = Weight.Incremental(maxLevel * 2, -2),
                descArg = descArg
            )

            EnhancementOperation.MULTIPLY_BASE -> MultiplyBaseEnhancement(
                id = id,
                name = name,
                description = descriptionKey,
                valuePerLvl = value,
                maxLevel = maxLevel,
                weight = Weight.Incremental(maxLevel * 2, -2),
                descArg = descArg
            )

            EnhancementOperation.MULTIPLY_TOTAL -> MultiplyTotalEnhancement(
                id = id,
                name = name,
                description = descriptionKey,
                valuePerLvl = value,
                maxLevel = maxLevel,
                weight = Weight.Incremental(maxLevel * 2, -2),
                descArg = descArg
            )

            EnhancementOperation.NONE -> return addEnhancement(id)
        }
        enhancements += enhancement
        return this
    }

    fun addEnhancement(id: String, genericText: Boolean = false): SkillSettings {
        val enhancement =
            LevelLessEnhancement(
                id = id,
                name = createName(genericText, id),
                description = createDescriptionKey(genericText, id),
                weight = Weight.Fixed(5)
            )
        enhancements += enhancement
        return this
    }

    private fun createDescriptionKey(genericText: Boolean, id: String) =
        if (genericText) translateKey("enhancement.$id.description")
        else translateSkillKey(this.id.path, "$id.description")

    private fun createName(genericText: Boolean, id: String) =
        if (genericText) translate("enhancement.$id.name")
        else translateSkill(this.id.path, "$id.name")

    fun copyFrom(other: SkillSettings) {
        if (this.id != other.id) {
            LOGGER.warn(
                "${this.id} is copying settings from different id: ${other.id}, please make sure the parameters are correct"
            )
        }
        this.name = other.name
        this.description = other.description
        this.icon = other.icon
        this.types = other.types.toSet()
        this.cooldown = other.cooldown
        this.rarity = other.rarity
        this.disabled = other.disabled
        this.weight = other.weight
        this.drawable = other.drawable
        this.parameters.clear()
        this.parameters.putAll(other.parameters)
        this.enhancements.clear()
        this.enhancements.addAll(other.enhancements)
    }

    fun toNbt(): NbtCompound = NbtCompound().apply {
        putString("id", id.toString())
        putString("name", Text.Serializer.toJson(name))
        putString("description", Text.Serializer.toJson(description))
        putString("icon", icon.toString())
        putIntArray("types", types.map { it.ordinal })
        putInt("cooldown", cooldown)
        putString("rarity", rarity.id)
        putBoolean("disabled", disabled)
        putInt("weight", weight)
        putBoolean("drawable", drawable)
        put("parameters", parameters.toNbtCompound { k, v -> put(k, v.toNbt()) })
        put("enhancements", enhancements.toNbtList { it.toNbt() })
    }

    fun toJson(): String = GSON.toJson(this)

    fun toJsonWithVersion(version: Int): String = GSON.toJson(
        JsonObject().apply {
            addProperty("version", version)
            add("settings", toJsonTree())
        }
    )

    fun toJsonTree(): JsonElement = GSON.toJsonTree(this)

    companion object {

        private val LOGGER = LogUtils.getLogger()

        @JvmStatic
        val GSON: Gson = GsonBuilder().setPrettyPrinting().setLenient()
            .registerTypeAdapter(Identifier::class.java, Identifier.Serializer())
            .registerTypeAdapter(SoundEvent::class.java, Serializers.SOUND_EVENT)
            .registerTypeHierarchyAdapter(Text::class.java, Serializers.TextSerializer)
            .registerTypeHierarchyAdapter(Enhancement::class.java, EnhancementSerializer)
            .registerTypeHierarchyAdapter(Parameter::class.java, ParameterSerializer)
            .registerTypeAdapter(SkillRarity::class.java, SkillRarity.SerializerById)
            .registerTypeHierarchyAdapter(Weight::class.java, WeightSerializer)
            .registerTypeAdapter(
                SoundEventParameter.soundType,
                Serializers.OptionalSerializer(SoundEvent::class.java)
            )
            .registerTypeHierarchyAdapter(
                ListParameter.PrimitiveType::class.java,
                ListParameter.PrimitiveType.Serializer
            )
            .create()

        @JvmStatic
        fun fromNbt(nbt: NbtCompound): SkillSettings? {
            val id = nbt.getString("id").toIdentifier() ?: return null
            val name = Text.Serializer.fromJson(nbt.getString("name")) ?: translate("enhancement.$id.name")
            val description =
                Text.Serializer.fromJson(nbt.getString("description")) ?: translate("enhancement.$id.description")
            val icon = nbt.getString("icon").toIdentifier() ?: id("unknown.png")
            val types = nbt.getIntArray("types").map { SkillType.entries.getOrNull(it) }.filterNotNull().toSet()
            val cooldown = nbt.getInt("cooldown")
            val rarity = SkillRarity.fromId(nbt.getString("rarity"))
            val disabled = if (nbt.contains("invalid")) nbt.getBoolean("invalid") else nbt.getBoolean("disabled")
            val weight = nbt.getInt("weight")
            val drawable = nbt.getBoolean("drawable")
            val parameters = nbt.getCompound("parameters").toStringMap { Parameter.fromNbt(getCompound(it)) }
            val enhancements = nbt.getList("enhancements", NbtElement.COMPOUND_TYPE.toInt())
                .mapNotNull { element -> (element as? NbtCompound)?.let { Enhancement.fromNbt(it) } }
            return SkillSettings(
                id, name, description, icon, types, cooldown, rarity,
                disabled, weight, drawable,
                parameters, enhancements.toMutableList()
            )
        }

        @JvmStatic
        fun fromJson(json: String): SkillSettings? = runCatching {
            GSON.fromJson(json, SkillSettings::class.java)
        }.getOrNull() ?: runCatching {
            GSON.fromJson(
                GSON.fromJson(json, JsonObject::class.java).get("settings"), SkillSettings::class.java
            )
        }.onFailure {
            LOGGER.error("Failed to parse skill settings from json: $json", it)
        }.getOrNull()

        @JvmStatic
        fun fromJsonWithVersion(json: String, version: Int): SkillSettings? {
            try {
                val obj = GSON.fromJson(json, JsonObject::class.java)
                if (!obj.has("settings")) {
                    LOGGER.warn("Serializer: Missing settings: $json")
                    return null
                }

                val invalidVersion = !obj.has("version")
                    || obj.get("version").let { it !is JsonPrimitive || !it.isNumber || it.asInt != version }
                if (invalidVersion) {
                    LOGGER.warn("Serializer: Invalid version: ${obj.get("version")}, expected: $version")
                    return null
                }

                return fromJson(GSON.toJson(obj.get("settings")))
            } catch (e: Exception) {
                LOGGER.error("Failed to parse skill settings from json: $json", e)
                return null
            }
        }
    }
}