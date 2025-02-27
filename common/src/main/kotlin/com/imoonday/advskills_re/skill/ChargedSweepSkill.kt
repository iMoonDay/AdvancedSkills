package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.enchantment.*
import net.minecraft.entity.*
import net.minecraft.entity.attribute.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.util.*
import kotlin.math.*

class ChargedSweepSkill : LongPressSkill(
    SkillConfig(
        id = "charged_sweep",
        types = listOf(SkillType.ATTACK),
        cooldown = 9,
        rarity = SkillRarity.RARE
    )
), AttributeTrigger, UsingRenderTrigger, DangerTrigger {

    private val sweepSound = param("sweep_sound", SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP).build()
    private val damageItem = param("damage_item", true)
        .enhance("no_item_damage")
        .build()
    private val chargeTime = paramChargeTime("charge_time", 3 * 20).build()
    private val movementPenalty = paramMovementPenalty("movement_penalty", 0.8).build()
    private val sweepRange = param("sweep_range", 5.0)
        .enhance("range")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val damageBoost = param("damage_boost", 1.0f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .genericText()
        .build()

    override fun getMaxUseTime(player: PlayerEntity): Int = chargeTime.get(player)

    override fun getAttributes(player: PlayerEntity): Map<EntityAttribute, EntityAttributeModifier> = mapOf(
        EntityAttributes.GENERIC_MOVEMENT_SPEED to EntityAttributeModifier(
            createUuid("Charged Sweep Charging"),
            "Charged Sweep Charging",
            -movementPenalty.get(player),
            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        )
    )

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) =
        super<AttributeTrigger>.postUnequipped(player, slot)

    override fun onPress(player: ServerPlayerEntity): UseResult {
        player.addAttributes()
        return super.onPress(player)
    }

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        player.removeAttributes()
        player.stopUsing()
        val range = sweepRange.get(player)
        val baseDamage = player.attributes.getValue(EntityAttributes.GENERIC_ATTACK_DAMAGE).toFloat()
        val multiplier = pressedTime.toFloat() / getMaxUseTime(player) * 2f * damageBoost.get(player)
        val stack = player.mainHandStack
        player.world.getOtherEntities(player, player.boundingBox.expand(range)) {
            it is LivingEntity &&
                (it.boundingBox.maxY >= player.boundingBox.minY
                    && it.boundingBox.maxY <= player.boundingBox.maxY
                    || it.boundingBox.minY <= player.boundingBox.maxY
                    && it.boundingBox.minY >= player.boundingBox.minY)
                && player.calculateAngle(it) <= PI / 3
        }.filterIsInstance<LivingEntity>().forEach {
            val amount = (baseDamage + EnchantmentHelper.getAttackDamage(stack, it.group)) * multiplier
            it.damage(player.damageSources.playerAttack(player), amount)
        }
        player.swingHand(Hand.MAIN_HAND, true)
        player.spawnSweepAttackParticles()
        sweepSound.playSoundFromEntity(player)
        player.startCooling(pressedTime * 3)
        if (damageItem.get(player)) {
            stack.damage(1, player) { it.sendEquipmentBreakStatus(EquipmentSlot.MAINHAND) }
        }
        return UseResult.consume()
    }

    private fun PlayerEntity.calculateAngle(entity: LivingEntity): Double {
        val vectorX = entity.x - x
        val vectorZ = entity.z - z
        val magnitude = sqrt(vectorX.pow(2) + vectorZ.pow(2))
        val vector = rotationVector.normalize()
        val product = vectorX * vector.x + vectorZ * vector.z
        return acos(product / magnitude)
    }
}