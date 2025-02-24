package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*

class FloatListParamKey(
    skill: Skill,
    name: String,
    defaultValue: List<Float>
) : ListParamKey<Float>(skill, name, defaultValue) {

    override fun get(): List<Float> = getParam().getFloatList()
}