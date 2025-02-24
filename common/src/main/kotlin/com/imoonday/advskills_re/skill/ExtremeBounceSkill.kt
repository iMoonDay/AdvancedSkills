package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.settings.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.server.network.*

class ExtremeBounceSkill : BounceSkill(
    SkillSettings(
        id = "extreme_bounce",
        cooldown = 3,
        rarity = SkillRarity.RARE
    ),
    duration = 5,
    baseChance = 0.75f
) {

    override val alias: String = "extreme_reflection"

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?,
    ): Boolean {
        if (!player.isUsing()) return false
        player.stopUsing()
        player.stopCooling()
        return player.bounce(attacker as? LivingEntity, amount)
    }
}