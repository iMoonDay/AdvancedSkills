package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.server.network.*

class MicroBounceSkill : BounceSkill(
    SkillConfig(
        id = "micro_bounce",
        cooldown = 6,
        rarity = SkillRarity.RARE
    ),
    duration = 20,
    baseChance = 0.25f
) {

    override val alias: String = "micro_reflection"
    private val damageReduction = param("damage_reduction", 0.25f)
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
        player.bounce(attacker, amount / 2)
        return amount * (1f - damageReduction.get(player))
    }
}