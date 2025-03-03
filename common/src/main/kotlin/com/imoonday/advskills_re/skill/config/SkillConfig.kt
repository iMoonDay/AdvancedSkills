package com.imoonday.advskills_re.skill.config

import com.google.gson.*
import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.condition.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.*
import com.mojang.logging.*
import net.minecraft.nbt.*
import net.minecraft.sound.*
import net.minecraft.text.*
import net.minecraft.util.*

const val NAME_KEY = "%s.skill.%s.name"
const val DESCRIPTION_KEY = "%s.skill.%s.description"
const val ICON_PATH = "textures/item/%s.png"

class SkillConfig(
    val id: Identifier,
    var name: Text = Text.translatable(NAME_KEY.format(id.namespace, id.path)),
    var description: Text = Text.translatable(DESCRIPTION_KEY.format(id.namespace, id.path)),
    var icon: Identifier = Identifier(id.namespace, ICON_PATH.format(id.path)),
    var types: Set<SkillType> = emptySet(),
    var cooldown: Int = 0,
    var rarity: SkillRarity = SkillRarity.UNKNOWN,
    var disabled: Boolean = false,
    var weight: Int = rarity.weight,
    var drawable: Boolean = true,
    var conditions: ConditionGroup = ConditionGroup(),
    val parameters: MutableMap<String, Parameter> = mutableMapOf(),
    val enhancements: MutableList<Enhancement> = mutableListOf(),
) {

    internal constructor(
        id: String,
        types: Collection<SkillType> = emptySet(),
        cooldown: Int = 0,
        rarity: SkillRarity = SkillRarity.UNKNOWN
    ) : this(
        id = id(id),
        types = types.toSet(),
        cooldown = cooldown * 20,
        rarity = rarity
    )

    constructor(config: SkillConfig) : this(
        id = config.id,
        name = config.name,
        description = config.description,
        icon = config.icon,
        types = config.types.toSet(),
        cooldown = config.cooldown,
        rarity = config.rarity,
        disabled = config.disabled,
        weight = config.weight,
        drawable = config.drawable,
        conditions = config.conditions.copy(),
        parameters = config.parameters.mapValues {
            Parameter.create(
                it.value.baseValue, it.value.enhancements.toList()
            )
        }.toMutableMap(),
        enhancements = config.enhancements.toMutableList()
    )

    fun withName(name: Text): SkillConfig {
        this.name = name
        return this
    }

    fun withDescription(description: Text): SkillConfig {
        this.description = description
        return this
    }

    fun withIcon(icon: Identifier): SkillConfig {
        this.icon = icon
        return this
    }

    fun withTypes(types: Collection<SkillType>): SkillConfig {
        this.types = LinkedHashSet(types)
        return this
    }

    fun addType(type: SkillType): SkillConfig {
        this.types += type
        return this
    }

    fun addTypeToTop(type: SkillType): SkillConfig {
        this.types = setOf(type) + this.types
        return this
    }

    fun addTypeToTopIfAbsent(type: SkillType): SkillConfig {
        if (type !in this.types) {
            addTypeToTop(type)
        }
        return this
    }

    fun withCooldown(cooldown: Int): SkillConfig {
        this.cooldown = cooldown
        return this
    }

    fun withRarity(rarity: SkillRarity): SkillConfig {
        this.rarity = rarity
        return this
    }

    fun withDisabled(disabled: Boolean): SkillConfig {
        this.disabled = disabled
        return this
    }

    fun withWeight(weight: Int): SkillConfig {
        this.weight = weight
        return this
    }

    fun withDrawable(drawable: Boolean): SkillConfig {
        this.drawable = drawable
        return this
    }

    fun withConditions(conditions: ConditionGroup): SkillConfig {
        this.conditions = conditions
        return this
    }

    fun withConditions(init: ConditionGroup.Builder.() -> Unit): SkillConfig {
        val conditions = ConditionGroup.Builder().apply(init).build()
        return withConditions(conditions)
    }

    fun withParameters(parameters: Map<String, Parameter>): SkillConfig {
        this.parameters.clear()
        this.parameters.putAll(parameters)
        return this
    }

    fun withEnhancements(enhancements: Collection<Enhancement>): SkillConfig {
        this.enhancements.clear()
        this.enhancements.addAll(enhancements)
        return this
    }

    fun addParameter(name: String, baseValue: Any, vararg enhancementIds: String): SkillConfig {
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
    ): SkillConfig {
        parameters[name] = Parameter.create(baseValue, listOf(enhancementId))
        return addEnhancement(enhancementId, value, operation, maxLevel, descArg, genericText)
    }

    fun addParameter(
        name: String,
        baseValue: Boolean,
        enhancementId: String,
        genericText: Boolean = false
    ): SkillConfig {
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
    ): SkillConfig {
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

    fun addEnhancement(id: String, genericText: Boolean = false): SkillConfig {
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

    fun copyFrom(other: SkillConfig) {
        if (this.id != other.id) {
            LOGGER.warn(
                "${this.id} is copying config from different id: ${other.id}, please make sure the parameters are correct"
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
        this.conditions = other.conditions.copy()
        this.parameters.clear()
        this.parameters.putAll(other.parameters.mapValues {
            Parameter.create(it.value.baseValue, it.value.enhancements.toList())
        })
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
        put("conditions", conditions.toNbt())
        put("parameters", parameters.toNbtCompound { k, v -> put(k, v.toNbt()) })
        put("enhancements", enhancements.toNbtList { it.toNbt() })
    }

    fun toJson(): String = GSON.toJson(this)

    fun toJsonWithVersion(version: Int): String = GSON.toJson(
        JsonObject().apply {
            addProperty("version", version)
            add("config", toJsonTree())
        }
    )

    fun toJsonTree(): JsonElement = GSON.toJsonTree(this)

    companion object {

        private val LOGGER = LogUtils.getLogger()

        @JvmStatic
        val UNKNOWN_ICON = id("unknown.png")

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
            .registerTypeHierarchyAdapter(ObtainingCondition::class.java, ObtainingConditionSerializer)
            .registerTypeAdapter(ConditionGroup::class.java, ConditionGroupSerializer)
            .create()

        @JvmStatic
        fun fromNbt(nbt: NbtCompound): SkillConfig? {
            val id = nbt.getString("id").toIdentifier() ?: return null
            val name = Text.Serializer.fromJson(nbt.getString("name"))
            val description = Text.Serializer.fromJson(nbt.getString("description"))
            val icon = nbt.getString("icon").toIdentifier() ?: UNKNOWN_ICON
            val types = nbt.getIntArray("types").map { SkillType.entries.getOrNull(it) }.filterNotNull().toSet()
            val cooldown = nbt.getInt("cooldown")
            val rarity = SkillRarity.fromId(nbt.getString("rarity"))
            val disabled = if (nbt.contains("invalid")) nbt.getBoolean("invalid") else nbt.getBoolean("disabled")
            val weight = nbt.getInt("weight")
            val drawable = nbt.getBoolean("drawable")
            val conditions = ConditionGroup.fromNbt(nbt.getList("conditions", NbtElement.LIST_TYPE.toInt()))
            val parameters = nbt.getCompound("parameters").toStringMap { Parameter.fromNbt(getCompound(it)) }
            val enhancements = nbt.getList("enhancements", NbtElement.COMPOUND_TYPE.toInt())
                .mapNotNull { element -> (element as? NbtCompound)?.let { Enhancement.fromNbt(it) } }.toMutableList()
            return SkillConfig(
                id = id, icon = icon, types = types, cooldown = cooldown, rarity = rarity,
                disabled = disabled, weight = weight, drawable = drawable, conditions = conditions,
                parameters = parameters, enhancements = enhancements
            ).apply {
                name?.let { this.name = it }
                description?.let { this.description = it }
            }
        }

        @JvmStatic
        fun fromJson(json: String): SkillConfig? = runCatching {
            GSON.fromJson(json, SkillConfig::class.java)
        }.getOrNull() ?: runCatching {
            GSON.fromJson(
                GSON.fromJson(json, JsonObject::class.java).get("config"), SkillConfig::class.java
            )
        }.onFailure {
            LOGGER.error("Failed to parse skill config from json: $json", it)
        }.getOrNull()

        @JvmStatic
        fun fromJsonWithVersion(json: String, version: Int): SkillConfig? {
            try {
                val obj = GSON.fromJson(json, JsonObject::class.java)

                val invalidVersion = !obj.has("version")
                    || obj.get("version").let { it !is JsonPrimitive || !it.isNumber || it.asInt != version }
                if (invalidVersion) {
                    LOGGER.warn("Serializer: Invalid version: ${obj.get("version")}, expected: $version")
                    return null
                }

                if (!obj.has("config")) {
                    LOGGER.warn("Serializer: Missing config: $json")
                    return null
                }

                return fromJson(GSON.toJson(obj.get("config")))
            } catch (e: Exception) {
                LOGGER.error("Failed to parse skill config from json: $json", e)
                return null
            }
        }
    }
}