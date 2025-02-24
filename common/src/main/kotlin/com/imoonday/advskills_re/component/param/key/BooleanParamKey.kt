package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import net.minecraft.entity.player.*

class BooleanParamKey(
    skill: Skill,
    name: String,
    defaultValue: Boolean
) : ParamKey<Boolean>(skill, name, defaultValue), Enhanceable<Boolean> {

    override fun get(): Boolean = get(null)

    override fun get(player: PlayerEntity?): Boolean = skill.getBooleanParam(name, player, defaultValue)
}