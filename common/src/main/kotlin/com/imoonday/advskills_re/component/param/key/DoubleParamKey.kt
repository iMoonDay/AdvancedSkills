package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import net.minecraft.entity.player.*

class DoubleParamKey(
    skill: Skill,
    name: String,
    defaultValue: Double,
    min: Double? = null,
    max: Double? = null
) : NumericParamKey<Double>(skill, name, defaultValue, min ?: Double.MIN_VALUE, max ?: Double.MAX_VALUE) {

    override fun get(player: PlayerEntity?, min: Double?, max: Double?): Double =
        skill.getDoubleParam(name, player, defaultValue, min ?: this.min, max ?: this.max)

    fun get(player: PlayerEntity?, range: ClosedFloatingPointRange<Double>) =
        get(player, range.start, range.endInclusive)
}