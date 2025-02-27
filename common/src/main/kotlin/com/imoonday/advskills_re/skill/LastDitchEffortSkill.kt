package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.attribute.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*

class LastDitchEffortSkill : Skill(
    SkillConfig(
        id = "last_ditch_effort",
        types = listOf(SkillType.PASSIVE),
        cooldown = 180,
        rarity = SkillRarity.SUPERB
    )
), DamageTrigger, AutoStopTrigger, AttackTrigger,
    AttributeTrigger, AutoTrigger, DeathTrigger {

    private val healSound = param("heal_sound", ModSounds.HEAL.get()).build()
    private val healthThreshold = param("health_threshold", 0.3f)
        .min(0.0f)
        .build()
    private val effectDuration =
        paramDuration("effect_duration", 15 * 20, "duration").build()
    private val speedBoost = param("speed_boost", 0.4)
        .min(0.0)
        .enhance("speed")
        .value(0.06)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val damageBoost = param("damage_boost", 1.0f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .genericText()
        .build()
    private val damageReduction = param("damage_reduction", 1.0f)
        .enhance("reduction")
        .value(-0.2)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val healBoost = param("heal_boost", 0.2f)
        .min(0.0f)
        .enhance("heal_boost")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun getAttributes(player: PlayerEntity): Map<EntityAttribute, EntityAttributeModifier> = mapOf(
        EntityAttributes.GENERIC_MOVEMENT_SPEED to EntityAttributeModifier(
            createUuid("Last Ditch Effort"),
            "Last Ditch Effort",
            speedBoost.get(player),
            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        )
    )

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) {
        super<AutoStopTrigger>.postUnequipped(player, slot)
        super<AttributeTrigger>.postUnequipped(player, slot)
    }

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.passive(name)

    override fun onAttack(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        target: LivingEntity,
    ): Float = if (!player.isUsing()) amount
    else (amount + 1) * damageBoost.get(player)

    override fun shouldStart(player: ServerPlayerEntity): Boolean =
        if (player.isReady() && !player.isDead) {
            val threshold = healthThreshold.get(player)
            if ((player.health / player.maxHealth) < threshold) {
                val healBoost = healBoost.get(player)
                player.health = player.maxHealth * (threshold + healBoost)
                healSound.playSoundFromEntity(player)
                player.addAttributes()
                true
            } else false
        } else false

    override fun onDamaged(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: LivingEntity?,
    ): Float = if (!player.isUsing()) amount
    else amount + damageReduction.get(player)

    override fun getMaxUseTime(player: PlayerEntity): Int = effectDuration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        player.startCooling()
        player.removeAttributes()
        super.onStop(player)
    }

    override fun onDeath(player: ServerPlayerEntity, source: DamageSource) {
        super.onDeath(player, source)
        if (player.isUsing()) {
            player.startCooling()
        }
    }
}