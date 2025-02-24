package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*

class BooleanListParamKey(
    skill: Skill,
    name: String,
    defaultValue: List<Boolean>
) : ListParamKey<Boolean>(skill, name, defaultValue) {

    override fun get(): List<Boolean> = getParam().getBooleanList()
}