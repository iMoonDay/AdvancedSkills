package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*

sealed class ParamKey<T : Any>(
    val skill: Skill,
    val name: String,
    val defaultValue: T
) {

    abstract fun get(): T
}