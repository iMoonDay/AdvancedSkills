package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*

class IntListParamKey(
    skill: Skill,
    name: String,
    defaultValue: List<Int>
) : ListParamKey<Int>(skill, name, defaultValue) {

    override fun get(): List<Int> = getParam().getIntList()
}