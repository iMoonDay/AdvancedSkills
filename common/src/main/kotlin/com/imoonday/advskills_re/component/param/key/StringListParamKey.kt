package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*

class StringListParamKey(
    skill: Skill,
    name: String,
    defaultValue: List<String>
) : ListParamKey<String>(skill, name, defaultValue) {

    override fun get(): List<String> = getParam().getStringList()
}