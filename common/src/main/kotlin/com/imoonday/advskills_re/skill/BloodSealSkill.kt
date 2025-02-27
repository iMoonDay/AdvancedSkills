package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.attribute.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.util.*
import net.minecraft.util.hit.*

class BloodSealSkill : LongPressSkill(
    SkillConfig(
        id = "blood_seal",
        types = listOf(SkillType.ENHANCEMENT),
        cooldown = 45,
        rarity = SkillRarity.EPIC
    )
), AttributeTrigger, UsingRenderTrigger, CrosshairTrigger, TargetRenderTrigger, DangerTrigger {

    private val chargeTime = paramChargeTime("charge_time", 5 * 20).build()
    private val movementPenalty = paramMovementPenalty("movement_penalty", 0.25).build()
    private val damage = param("damage", 3f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .genericText()
        .build()
    private val attackDistance = param("attack_range", 5.0)
        .min(0.0)
        .enhance("distance")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val effectDuration = paramDuration("effect_duration", 7 * 20, "duration").build()

    override fun getMaxUseTime(player: PlayerEntity): Int = chargeTime.get(player)

    override fun getAttributes(player: PlayerEntity): Map<EntityAttribute, EntityAttributeModifier> = mapOf(
        EntityAttributes.GENERIC_MOVEMENT_SPEED to EntityAttributeModifier(
            createUuid("Blood Seal Charging"),
            "Blood Seal Charging",
            -movementPenalty.get(player),
            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        )
    )

    override fun onPress(player: ServerPlayerEntity): UseResult {
        player.addAttributes()
        return super.onPress(player)
    }

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        player.removeAttributes()
        player.stopUsing()
        if (pressedTime < getMaxUseTime(player)) {
            player.startCooling(10)
            return UseResult.fail(message("interrupt"))
        }
        player.swingHand(Hand.MAIN_HAND, true)
        player.raycastLivingEntity(player.getRaycastDistance())
            ?.takeIf { it.type == HitResult.Type.ENTITY }
            ?.let {
                it.entity.damage(
                    player.damageSources.playerAttack(player),
                    damage.get(player)
                )
                (it.entity as? LivingEntity)?.addStatusEffect(
                    StatusEffectInstance(
                        ModEffects.SERIOUS_INJURY.get(),
                        effectDuration.get(player)
                    )
                )
                return UseResult.success()
            }
        return UseResult.fail(failedMessage)
    }

    private fun PlayerEntity.getRaycastDistance() = attackDistance.get(this)

    override fun onUnequipped(player: ServerPlayerEntity, slot: SkillSlot): Boolean {
        if (player.isUsing()) player.startCooling(10)
        return true
    }

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) =
        super<AttributeTrigger>.postUnequipped(player, slot)

    override fun getCrosshair(player: PlayerEntity): Crosshair {
        player.run {
            if (!isUsing()) return Crosshairs.NONE
            if (raycastLivingEntity(player.getRaycastDistance())?.type == HitResult.Type.ENTITY) return Crosshairs.CROSS
        }
        return Crosshairs.NONE
    }

    override fun isTarget(clientPlayer: PlayerEntity, entity: LivingEntity): Boolean {
        if (!clientPlayer.isUsing()) return false
        return clientPlayer.raycastLivingEntity(clientPlayer.getRaycastDistance())?.entity == entity
    }

    override fun shouldRenderPostLiving(living: LivingEntity, player: PlayerEntity): Boolean =
        super<TargetRenderTrigger>.shouldRenderPostLiving(living, player)
}