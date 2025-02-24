package com.imoonday.advskills_re.component.param.builder

import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.skill.settings.*

class EnhancedParamBuilder<T : Any, K : ParamKey<T>, Self : ParamBuilder<T, K, Self>>(
    private val original: Self,
    private val builder: EnhancementBuilder
) : ParamBuilder<T, K, Self>(original.skill, original.name, original.defaultValue, original.createKeyFn) {

    fun operation(operation: EnhancementOperation) = apply { builder.operation(operation) }

    fun value(value: Double) = apply { builder.value(value) }

    fun maxLevel(level: Int) = apply { builder.maxLevel(level) }

    fun descArg(arg: ArgFormatter?) = apply { builder.descArg(arg) }

    fun genericText() = apply { builder.genericText() }

    fun genericText(value: Boolean) = apply { builder.genericText(value) }

    override fun getSelf(): Self = original

    override fun initSettings(settings: SkillSettings) {
        super.initSettings(settings)
        builder.initSettings(settings)
    }

    override fun param(): Parameter = Parameter.create(defaultValue, listOf(builder.id))

    fun config(config: EnhancementConfig): EnhancedParamBuilder<T, K, Self> = apply {
        value(config.valuePerLevel)
        maxLevel(config.maxLevel)
        descArg(config.descArg)
        genericText(config.genericText)
    }
}