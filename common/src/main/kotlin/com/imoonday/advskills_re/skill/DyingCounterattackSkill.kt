package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.UseResult
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class DyingCounterattackSkill : Skill(
    SkillConfig(
        id = "dying_counterattack",
        types = listOf(SkillType.PASSIVE),
        cooldown = 180,
        rarity = SkillRarity.EPIC
    )
), DeathTrigger, PersistentTrigger, AttackTrigger, TickTrigger, UnequipTrigger, StatusEffectTrigger {

    private val reviveSound = param("revive_sound", SoundEvents.ITEM_TOTEM_USE).build()
    private val healRatio = param("heal_ratio", 0.1f)
        .min(0.0f)
        .enhance("heal")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .maxLevel(4)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val damagePenalty = param("damage_penalty", 1.0f)
        .min(0.0f)
        .enhance("penalty")
        .value(-0.1)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val witherInterval = param("wither_interval", 20)
        .min(1)
        .enhance("interval")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.passive(name)

    override fun allowDeath(player: ServerPlayerEntity, source: DamageSource, amount: Float): Boolean {
        if (player.isUsing() || player.isCooling()) return true
        player.health = player.maxHealth
        player.startUsing()
        reviveSound.playSoundFromEntity(player)
        return false
    }

    override fun onAttack(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        target: LivingEntity,
    ): Float {
        if (player.isUsing() && amount > 0) {
            val healingAmount = amount * healRatio.get(player)
            player.heal(healingAmount)
        }
        return amount
    }

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        if (!player.isUsing()) return

        val interval = witherInterval.get(player)
        if (usedTime % interval == 0) {
            val multiplier = damagePenalty.get(player)
            val amount = 2.0f * (usedTime / 200 + if (usedTime % 200 == 0) 0 else 1) * multiplier
            player.damage(player.damageSources.wither(), amount)
        }
        if (player.isDead) player.startCooling()
    }

    override fun onUnequipped(player: ServerPlayerEntity, slot: SkillSlot): Boolean =
        !player.isUsing()

    override fun shouldHaveStatusEffect(player: PlayerEntity, effect: StatusEffect): Boolean =
        player.isUsing() && effect == StatusEffects.WITHER || super.shouldHaveStatusEffect(player, effect)
}
