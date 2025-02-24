package com.imoonday.advskills_re.component.param.builder

import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.skill.*

class GenericParamBuilder<T : Any, K : ParamKey<T>>(
    skill: Skill,
    name: String,
    defaultValue: T,
    createKeyFn: GenericParamBuilder<T, K>.() -> K
) : ParamBuilder<T, K, GenericParamBuilder<T, K>>(skill, name, defaultValue, createKeyFn) {

    override fun getSelf(): GenericParamBuilder<T, K> = this
}