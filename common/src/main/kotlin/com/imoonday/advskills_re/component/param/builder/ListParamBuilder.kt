package com.imoonday.advskills_re.component.param.builder

import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.skill.*

class ListParamBuilder<T : List<*>, K : ParamKey<T>>(
    skill: Skill,
    name: String,
    defaultValue: T,
    createKeyFn: ListParamBuilder<T, K>.() -> K
) : ParamBuilder<T, K, ListParamBuilder<T, K>>(skill, name, defaultValue, createKeyFn) {

    override fun getSelf(): ListParamBuilder<T, K> = this
}