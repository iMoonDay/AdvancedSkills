package com.imoonday.trigger

import com.imoonday.network.UseSkillC2SRequest
import com.imoonday.util.*
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.server.network.ServerPlayerEntity

interface LongPressTrigger : TickTrigger, AutoStopTrigger {

    fun getMaxPressTime(): Int
    override fun getPersistTime(): Int = getMaxPressTime()

    fun use(player: ServerPlayerEntity, keyState: UseSkillC2SRequest.KeyState): UseResult =
        if (keyState == UseSkillC2SRequest.KeyState.PRESS) onPress(player)
        else onRelease(player, player.getUsedTime())

    fun onPress(player: ServerPlayerEntity): UseResult {
        player.startUsing()
        return UseResult.fail(
            TranslationUtils.translate(
                "useSkill",
                "charging",
                arrayOf<Any>(getAsSkill().name.string)
            )
        )
    }

    fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult

    override fun onStop(player: ServerPlayerEntity) {
        val result = onRelease(player, getMaxPressTime())
        getAsSkill().handleResult(player, result)
        super.onStop(player)
    }

    override fun getProgress(player: PlayerEntity): Double = 1.0 - super.getProgress(player)
}