package com.imoonday.advskills_re.component.enhancement

import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.util.*

class EnhancementBuilder(
    private val skill: Skill,
    id: String,
    operation: EnhancementOperation
) : Skill.Initializer {

    private var config: EnhancementConfig = EnhancementConfig(id, operation)
    val id: String = config.id

    private val name
        get() = if (config.genericText) translate("enhancement.$id.name")
        else translateSkill(skill.id.path, "$id.name")

    private val descriptionKey
        get() = if (config.genericText) translateKey("enhancement.$id.description")
        else translateSkillKey(skill.id.path, "$id.description")

    infix fun operation(operation: EnhancementOperation) = apply { config = config.copy(operation = operation) }

    infix fun value(value: Double) = apply { config = config.copy(valuePerLevel = value) }

    infix fun maxLevel(level: Int) = apply { config = config.copy(maxLevel = level) }

    infix fun descArg(arg: ArgFormatter?) = apply { config = config.copy(descArg = arg) }

    fun genericText() = genericText(true)

    fun genericText(value: Boolean) = apply { config = config.copy(genericText = value) }

    fun build(): EnhancementConfig {
        skill.registerInitializers(this)
        return config
    }

    override fun init(settings: Skill.Settings) {
        settings.enhancements.add(create())
    }

    fun create(): Enhancement {
        val name = name
        val description = descriptionKey
        return when (config.operation) {
            EnhancementOperation.ADDITION -> IncrementEnhancement(
                id = config.id,
                name = name,
                description = description,
                valuePerLvl = config.valuePerLevel,
                maxLevel = config.maxLevel,
                weight = Weight.Incremental(config.maxLevel * 2, -2),
                descArg = config.descArg
            )

            EnhancementOperation.MULTIPLY_BASE -> MultiplyBaseEnhancement(
                id = config.id,
                name = name,
                description = description,
                valuePerLvl = config.valuePerLevel,
                maxLevel = config.maxLevel,
                weight = Weight.Incremental(config.maxLevel * 2, -2),
                descArg = config.descArg
            )

            EnhancementOperation.MULTIPLY_TOTAL -> MultiplyTotalEnhancement(
                id = config.id,
                name = name,
                description = description,
                valuePerLvl = config.valuePerLevel,
                maxLevel = config.maxLevel,
                weight = Weight.Incremental(config.maxLevel * 2, -2),
                descArg = config.descArg
            )

            EnhancementOperation.NONE -> LevelLessEnhancement(
                id = config.id,
                name = name,
                description = description,
                weight = Weight.Fixed(5)
            )
        }
    }
}