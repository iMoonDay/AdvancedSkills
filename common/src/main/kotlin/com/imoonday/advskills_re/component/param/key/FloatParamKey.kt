package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import net.minecraft.entity.player.*

class FloatParamKey(
    skill: Skill,
    name: String,
    defaultValue: Float,
    min: Float? = null,
    max: Float? = null
) : NumericParamKey<Float>(skill, name, defaultValue, min ?: Float.MIN_VALUE, max ?: Float.MAX_VALUE) {

    override fun get(player: PlayerEntity?, min: Float?, max: Float?): Float =
        skill.getFloatParam(name, player, defaultValue, min ?: this.min, max ?: this.max)

    fun get(player: PlayerEntity?, range: ClosedFloatingPointRange<Float>) =
        get(player, range.start, range.endInclusive)
}