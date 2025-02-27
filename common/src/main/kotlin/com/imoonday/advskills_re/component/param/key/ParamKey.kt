package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*

sealed class ParamKey<T : Any>(
    val skill: Skill,
    val name: String,
    val defaultValue: T
) {

    abstract fun get(): T

    fun isEnhanced(player: PlayerEntity): Boolean =
        player.getEnhancements(skill).filterValues { it.activated }.isNotEmpty()
}