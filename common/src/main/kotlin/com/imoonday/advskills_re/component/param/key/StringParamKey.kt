package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.util.*
import net.minecraft.util.*

class StringParamKey(
    skill: Skill,
    name: String,
    defaultValue: String
) : ParamKey<String>(skill, name, defaultValue) {

    override fun get(): String =
        skill.getStringParam(name, defaultValue)

    fun getAsIdentifier(): Identifier? = skill.getIdentifierParam(name, defaultValue.toIdentifier())
}