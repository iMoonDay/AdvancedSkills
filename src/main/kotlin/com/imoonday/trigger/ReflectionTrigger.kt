package com.imoonday.trigger

import com.imoonday.util.*
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.util.Util

interface ReflectionTrigger : AutoStopTrigger {

    fun startReflecting(user: PlayerEntity) = UseResult.of(
        user.startUsing { it.putLong("startTime", Util.getMeasuringTimeMs()) },
        null,
        TranslationUtils.translateSkill("extreme_reflection", "active", arrayOf<Any>())
    )

    override fun onStop(player: ServerPlayerEntity) {
        player.lastReflectedTime = Util.getMeasuringTimeMs()
        getStartTime(player)?.let {
            val time = player.lastDamagedTime
            val l = it - time
            if (l < 1000) {
                player.sendMessage(
                    TranslationUtils.translateSkill(
                        "extreme_reflection",
                        "late",
                        arrayOf<Any>((l / 1000.0).toString())
                    ),
                    true
                )
                player.lastDamagedTime = 0
                player.lastReflectedTime = 0
            }
        }
        super.onStop(player)
    }

    fun getStartTime(player: ServerPlayerEntity) = player.getUsingData()?.getLong("startTime")
}