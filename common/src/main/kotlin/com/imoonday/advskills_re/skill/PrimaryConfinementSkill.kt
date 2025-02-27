package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.util.*
import net.minecraft.util.hit.*

class PrimaryConfinementSkill : LongPressSkill(
    SkillConfig(
        id = "primary_confinement",
        types = listOf(SkillType.CONTROL),
        cooldown = 12,
        rarity = SkillRarity.SUPERB
    )
), UsingRenderTrigger, CrosshairTrigger, TargetRenderTrigger {

    private val confinementSound = param("confinement_sound", SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE).build()
    private val chargeTime = paramChargeTime("charge_time", 5 * 20).build()
    private val confinementRange = param("confinement_range", 5.0)
        .min(0.0)
        .enhance("range")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val successChance = param("success_chance", 0.8f)
        .range(0.0f, 1.0f)
        .enhance("chance")
        .value(0.04)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val confinementDuration = paramDuration("confinement_duration", 3 * 20, "duration").build()

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        player.stopAndCooldown()
        player.swingHand(Hand.MAIN_HAND, true)
        player.raycastLivingEntity(getRange(player))?.takeIf { it.type == HitResult.Type.ENTITY }?.let {
            val chance = successChance.get(player)
            if (player.random.nextFloat() < chance * pressedTime / getMaxUseTime(player)) {
                val duration = confinementDuration.get(player)
                (it.entity as LivingEntity).addStatusEffect(
                    StatusEffectInstance(ModEffects.CONFINEMENT.get(), duration, 0, false, false, true)
                )
                return UseResult.success(
                    message("success"),
                    confinementSound.getOrNull()
                )
            }
            return UseResult.pass(failedMessage)
        }
        return UseResult.pass(message("empty"))
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = chargeTime.get(player)

    override fun getCrosshair(player: PlayerEntity): Crosshair {
        player.run {
            if (!isUsing()) return Crosshairs.NONE
            if (raycastLivingEntity(getRange(player))?.type == HitResult.Type.ENTITY) return Crosshairs.CROSS
        }
        return Crosshairs.NONE
    }

    override fun isTarget(clientPlayer: PlayerEntity, entity: LivingEntity): Boolean {
        if (!clientPlayer.isUsing()) return false
        return clientPlayer.raycastLivingEntity(getRange(clientPlayer))?.entity == entity
    }

    override fun shouldRenderPostLiving(living: LivingEntity, player: PlayerEntity): Boolean =
        super<TargetRenderTrigger>.shouldRenderPostLiving(living, player)

    private fun getRange(player: PlayerEntity): Double = confinementRange.get(player)
}