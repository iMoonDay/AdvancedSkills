package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.server.network.*

class RapidBounceSkill : BounceSkill(
    SkillConfig(
        id = "rapid_bounce",
        cooldown = 4,
        rarity = SkillRarity.RARE
    ),
    duration = 10,
    baseChance = 0.5f
) {

    override val alias: String = "rapid_reflection"
    private val damageReduction = param("damage_reduction", 0.5f)
        .max(1.0f)
        .enhance("reduction")
        .value(0.05)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun onDamaged(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: LivingEntity?,
    ): Float {
        if (!player.isUsing()) return amount
        player.stopUsing()
        player.modifyCooldown { it / 2 }
        player.bounce(attacker, amount)

        val reduction = damageReduction.get(player)
        return amount * (1f - reduction)
    }
}