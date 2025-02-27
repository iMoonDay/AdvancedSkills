package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.server.network.*

class PerfectBounceSkill : BounceSkill(
    SkillConfig(
        id = "perfect_bounce",
        cooldown = 5,
        rarity = SkillRarity.EPIC
    ),
    duration = 2,
    damageBoost = 1.5f
) {

    override val alias: String = "perfect_reflection"
    private val healRatio = param("heal_ratio", 0.1f)
        .min(0.0f)
        .enhance("heal_ratio")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val knockbackForce = param("knockback_force", 1.5)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?,
    ): Boolean {
        if (!player.isUsing()) return false
        val time = getStartTime(player)?.let {
            System.currentTimeMillis() - it
        }
        player.stopUsing()
        player.stopCooling()
        bounceSound.playSoundAt(player.world, player.blockPos)

        val healAmount = amount * healRatio.get(player)
        player.heal(healAmount)

        player.sendMessage(message("success", time?.let { " ${it / 1000.0}s" } ?: ""), true)
        attacker?.run {
            val damage = amount * bounceBoost.get(player)
            damage(player.damageSources.thorns(player), damage)

            val force = knockbackForce.get(player)
            velocity = pos.subtract(player.pos).normalize().multiply(force, 0.0, force).add(0.0, 0.5, 0.0)
            velocityDirty = true
            (this as? ServerPlayerEntity)?.updateVelocity()
        }
        return true
    }
}