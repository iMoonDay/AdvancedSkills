package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class CatapultGlidingSkill : LongPressSkill(
    SkillConfig(
        id = "catapult_gliding",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 30,
        rarity = SkillRarity.RARE
    )
), FallFlyingTrigger {

    private val launchSound = param("launch_sound", ModSounds.DASH.get()).build()
    private val chargeTime = paramChargeTime("charge_time", 3 * 20).build()
    private val catapultForce = param("catapult_force", 1.0)
        .min(0.0)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult =
        if (user.isFallFlying) fallFlyingResult() else super.use(user)

    override fun getMaxUseTime(player: PlayerEntity): Int = chargeTime.get(player)

    override fun onPress(player: ServerPlayerEntity): UseResult =
        if (player.isFallFlying) fallFlyingResult() else super.onPress(player)

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        if (player.isFallFlying) return fallFlyingResult()
        player.stopAndCooldown()
        launchSound.playSoundFromEntity(player)
        player.setOnGround(false)
        player.getPersistentData().putBoolean(NBT_FALL_FLYING, true)
        player.syncData()
        player.startFallFlying()
        val multiplier = catapultForce.get(player)
        val progress = pressedTime.toDouble() / getMaxUseTime(player) * multiplier
        player.velocity =
            player.rotationVector.normalize().multiply(1.5, 0.0, 1.5)
                .withAxis(Direction.Axis.Y, 3.0) * progress
        player.updateVelocity()
        return UseResult.success()
    }

    override fun tick(player: PlayerEntity, usedTime: Int) {
        super.tick(player, usedTime)
        if (shouldStopFallFlying(player)) {
            val data = player.getPersistentData()
            if (data.getBoolean(NBT_FALL_FLYING)) {
                data.remove(NBT_FALL_FLYING)
                player.syncData()
            }
        }
    }

    private fun shouldStopFallFlying(player: PlayerEntity) =
        player.isOnGround || player.abilities.flying || player.hasVehicle()
            || player.hasStatusEffect(StatusEffects.LEVITATION)

    override fun canFallFly(player: PlayerEntity): Boolean = player.getPersistentData().getBoolean(NBT_FALL_FLYING)

    private fun fallFlyingResult() = UseResult.fail(message("fallFlying"))

    companion object {

        private const val NBT_FALL_FLYING = "FallFlying"
    }
}