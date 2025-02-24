package com.imoonday.advskills_re.component.enhancement

import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.settings.*
import net.minecraft.text.*

private const val NAME_KEY = "%s.skill.%s.%s.name"
private const val GENERIC_NAME_KEY = "%s.enhancement.%s.name"
private const val DESC_KEY = "%s.skill.%s.%s.description"
private const val GENERIC_DESC_KEY = "%s.enhancement.%s.description"

class EnhancementBuilder(
    private val skill: Skill,
    id: String,
    operation: EnhancementOperation
) : SettingsInitializer {

    private var config: EnhancementConfig = EnhancementConfig(id, operation)
    val id: String = config.id

    private val name: Text
        get() {
            val skillId = skill.id
            return Text.translatable(
                if (config.genericText) GENERIC_NAME_KEY.format(skillId.namespace, id)
                else NAME_KEY.format(skillId.namespace, skillId.path, id)
            )
        }

    private val descriptionKey: String
        get() {
            val skillId = skill.id
            return if (config.genericText) GENERIC_DESC_KEY.format(skillId.namespace, id)
            else DESC_KEY.format(skillId.namespace, skillId.path, id)
        }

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

    override fun initSettings(settings: SkillSettings) {
        settings.enhancements.add(create())
    }

    fun create(): Enhancement {
        return when (config.operation) {
            EnhancementOperation.ADDITION -> IncrementEnhancement(
                id = config.id,
                name = name,
                description = descriptionKey,
                valuePerLvl = config.valuePerLevel,
                maxLevel = config.maxLevel,
                weight = Weight.Incremental(config.maxLevel * 2, -2),
                descArg = config.descArg
            )

            EnhancementOperation.MULTIPLY_BASE -> MultiplyBaseEnhancement(
                id = config.id,
                name = name,
                description = descriptionKey,
                valuePerLvl = config.valuePerLevel,
                maxLevel = config.maxLevel,
                weight = Weight.Incremental(config.maxLevel * 2, -2),
                descArg = config.descArg
            )

            EnhancementOperation.MULTIPLY_TOTAL -> MultiplyTotalEnhancement(
                id = config.id,
                name = name,
                description = descriptionKey,
                valuePerLvl = config.valuePerLevel,
                maxLevel = config.maxLevel,
                weight = Weight.Incremental(config.maxLevel * 2, -2),
                descArg = config.descArg
            )

            EnhancementOperation.NONE -> LevelLessEnhancement(
                id = config.id,
                name = name,
                description = descriptionKey,
                weight = Weight.Fixed(5)
            )
        }
    }
}