package com.imoonday.advskills_re.component.param.key

import net.minecraft.entity.player.*

interface Enhanceable<T : Any> {

    fun get(player: PlayerEntity? = null): T
}