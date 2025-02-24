package com.imoonday.advskills_re.component.param.builder

import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.EmptySkill.registerInitializers
import com.imoonday.advskills_re.skill.settings.*

@Suppress("UNCHECKED_CAST")
abstract class ParamBuilder<T : Any, K : ParamKey<T>, Self : ParamBuilder<T, K, Self>>(
    val skill: Skill,
    val name: String,
    val defaultValue: T,
    val createKeyFn: Self.() -> K,
) : SettingsInitializer {

    fun enhance(
        id: String,
        operation: EnhancementOperation = EnhancementOperation.NONE
    ): EnhancedParamBuilder<T, K, Self> =
        EnhancedParamBuilder(this as Self, EnhancementBuilder(skill, id, operation))

    fun enhance(config: EnhancementConfig): EnhancedParamBuilder<T, K, Self> =
        enhance(config.id, config.operation).config(config)

    fun build(): K {
        registerInitializers(this)
        return createKeyFn(getSelf())
    }

    protected abstract fun getSelf(): Self

    override fun initSettings(settings: SkillSettings) {
        settings.parameters[name] = param()
    }

    protected open fun param() = Parameter.create(defaultValue, emptyList())
}