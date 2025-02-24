package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*

class DoubleListParamKey(
    skill: Skill,
    name: String,
    defaultValue: List<Double>
) : ListParamKey<Double>(skill, name, defaultValue) {

    override fun get(): List<Double> = getParam().getDoubleList()
}