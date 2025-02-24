package com.imoonday.advskills_re.component.param.builder

import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.skill.*

class NumericParamBuilder<T : Number, K : NumericParamKey<T>>(
    skill: Skill,
    name: String,
    defaultValue: T,
    createKeyFn: NumericParamBuilder<T, K>.() -> K
) : ParamBuilder<T, K, NumericParamBuilder<T, K>>(skill, name, defaultValue, createKeyFn) {

    var min: T? = null
    var max: T? = null

    infix fun min(min: T) = apply { this.min = min }

    infix fun max(max: T) = apply { this.max = max }

    fun range(min: T, max: T) = apply { this.min = min; this.max = max }

    override fun getSelf(): NumericParamBuilder<T, K> = this
}