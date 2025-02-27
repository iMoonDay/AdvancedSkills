package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.server.network.*

class PainFeedbackSkill : PassiveSkill(
    SkillConfig(
        id = "pain_feedback",
        cooldown = 5,
        rarity = SkillRarity.SUPERB
    ), customToggles = true
), PostDamagedTrigger {

    private val feedbackRatio = param("feedback_ratio", 0.5f)
        .enhance("ratio")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun postDamaged(amount: Float, source: DamageSource, player: ServerPlayerEntity, attacker: LivingEntity?) {
        super.postDamaged(amount, source, player, attacker)
        if (!isAvailable(player)) return

        if (attacker == null || player.isCooling()) return
        if (amount > 0f) {
            val ratio = feedbackRatio.get(player)
            val damage = amount * ratio
            attacker.damage(player.damageSources.thorns(player), damage)
            player.startCooling()
        }
    }
}