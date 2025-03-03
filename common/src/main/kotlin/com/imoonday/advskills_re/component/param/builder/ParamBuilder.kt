package com.imoonday.advskills_re.component.param.builder

import com.imoonday.advskills_re.component.condition.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.config.*

@Suppress("UNCHECKED_CAST")
abstract class ParamBuilder<T : Any, K : ParamKey<T>, Self : ParamBuilder<T, K, Self>>(
    val skill: Skill,
    val name: String,
    val defaultValue: T,
    val createKeyFn: Self.() -> K,
) : ConfigInitializer {

    fun enhance(id: String = name): EnhancedParamBuilder<T, K, Self> =
        EnhancedParamBuilder(this as Self, EnhancementBuilder(skill, id))

    infix fun enhance(config: EnhancementConfig): EnhancedParamBuilder<T, K, Self> =
        enhance(config.id).config(config)

    fun build(): K {
        skill.registerInitializers(this)
        return createKeyFn(getSelf())
    }

    protected abstract fun getSelf(): Self

    override fun initConfig(config: SkillConfig) {
        config.parameters[name] = param()
    }

    protected open fun param() = Parameter.create(defaultValue, emptyList())
}