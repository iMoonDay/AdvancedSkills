package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import net.minecraft.entity.player.*

class IntParamKey(
    skill: Skill,
    name: String,
    defaultValue: Int,
    min: Int? = null,
    max: Int? = null
) : NumericParamKey<Int>(skill, name, defaultValue, min ?: Int.MIN_VALUE, max ?: Int.MAX_VALUE) {

    override fun get(player: PlayerEntity?, min: Int?, max: Int?): Int =
        skill.getIntParam(name, player, defaultValue, min ?: this.min, max ?: this.max)

    fun get(player: PlayerEntity?, range: IntRange) = get(player, range.first, range.last)
}