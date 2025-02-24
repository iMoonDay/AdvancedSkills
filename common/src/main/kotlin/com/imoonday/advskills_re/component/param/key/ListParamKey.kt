package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.skill.*

abstract class ListParamKey<T>(
    skill: Skill,
    name: String,
    defaultValue: List<T>
) : ParamKey<List<T>>(skill, name, defaultValue) {

    fun getParam(): ListParameter = skill.getListParam(name)
}