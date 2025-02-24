package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.settings.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.server.network.*

class RapidBounceSkill : BounceSkill(
    SkillSettings(
        id = "rapid_bounce",
        cooldown = 4,
        rarity = SkillRarity.RARE
    ),
    duration = 10,
    baseChance = 0.5f
) {

    override val alias: String = "rapid_reflection"

    override fun initSettings(settings: SkillSettings) {
        super.initSettings(settings)
        settings.addParameter(
            name = PARAM_DAMAGE_REDUCTION,
            baseValue = DEFAULT_DAMAGE_REDUCTION,
            enhancementId = ENHANCEMENT_REDUCTION,
            value = 0.05,
            operation = EnhancementOperation.ADDITION,
            maxLevel = 5,
            descArg = ArgFormatter.INT_PERCENT
        )
    }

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

        val reduction = getFloatParam(PARAM_DAMAGE_REDUCTION, player, DEFAULT_DAMAGE_REDUCTION, max = 1f)
        return amount * (1f - reduction)
    }

    companion object {

        // Default Values
        private const val DEFAULT_DAMAGE_REDUCTION = 0.5f

        // Parameter Names
        private const val PARAM_DAMAGE_REDUCTION = "damage_reduction"  // 伤害减免

        // Enhancement IDs
        private const val ENHANCEMENT_REDUCTION = "reduction"  // 对应减免
    }
}