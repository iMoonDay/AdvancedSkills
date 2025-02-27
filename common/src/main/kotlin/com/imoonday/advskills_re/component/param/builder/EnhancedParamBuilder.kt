package com.imoonday.advskills_re.component.param.builder

import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.skill.config.*

class EnhancedParamBuilder<T : Any, K : ParamKey<T>, Self : ParamBuilder<T, K, Self>>(
    private val original: Self,
    private val builder: EnhancementBuilder
) : ParamBuilder<T, K, Self>(original.skill, original.name, original.defaultValue, original.createKeyFn) {

    infix fun operation(operation: EnhancementOperation) = apply { builder.operation(operation) }

    infix fun value(value: Double) = apply { builder.value(value) }

    infix fun maxLevel(level: Int) = apply { builder.maxLevel(level) }

    infix fun descArg(arg: ArgFormatter?) = apply { builder.descArg(arg) }

    fun genericText() = apply { builder.genericText() }

    infix fun genericText(value: Boolean) = apply { builder.genericText(value) }

    override fun getSelf(): Self = original

    override fun initConfig(config: SkillConfig) {
        super.initConfig(config)
        builder.initConfig(config)
    }

    override fun param(): Parameter {
        val enhancements = mutableListOf(builder.id)
        var parent: ParamBuilder<*, *, *> = original
        while (parent is EnhancedParamBuilder<*, *, *>) {
            enhancements.add(0, parent.builder.id)
            parent = parent.original
        }
        return Parameter.create(defaultValue, enhancements.toList())
    }

    infix fun config(config: EnhancementConfig): EnhancedParamBuilder<T, K, Self> = apply {
        value(config.valuePerLevel)
        operation(config.operation)
        maxLevel(config.maxLevel)
        descArg(config.descArg)
        genericText(config.genericText)
    }
}