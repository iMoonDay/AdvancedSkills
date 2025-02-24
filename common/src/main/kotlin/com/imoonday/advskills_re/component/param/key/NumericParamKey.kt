package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import net.minecraft.entity.player.*

abstract class NumericParamKey<T : Number>(
    skill: Skill,
    name: String,
    defaultValue: T,
    val min: T,
    val max: T
) : ParamKey<T>(skill, name, defaultValue), Enhanceable<T> {

    override fun get(): T = get(null)

    override fun get(player: PlayerEntity?): T = get(player, min, max)

    abstract fun get(player: PlayerEntity? = null, min: T? = null, max: T? = null): T
}