package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.builder.*
import com.imoonday.advskills_re.component.param.key.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

abstract class HealingSkill(
    config: SkillConfig,
    healingAmount: Float,
    amountBuilderModifier: EnhancedParamBuilder<Float, FloatParamKey, NumericParamBuilder<Float, FloatParamKey>>.() -> Unit = {},
) : Skill(config), SynchronousCoolingTrigger {

    private val healSound = param("heal_sound", ModSounds.HEAL.get()).build()
    private val healAmount = param("heal_amount", healingAmount)
        .min(0f)
        .enhance("heal_amount")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .maxLevel(5)
        .descArg(ArgFormatter.INT_PERCENT)
        .genericText()
        .apply(amountBuilderModifier)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val healingAmount = getHealingAmount(user)
        user.heal(healingAmount)
        user.spawnParticles(
            ParticleTypes.HEART,
            false, user.centerPos, healingAmount.toInt(),
            0.5, 0.5, 0.5, 0.1
        )
        return UseResult.success(sound = healSound.getOrNull())
    }

    fun getHealingAmount(player: ServerPlayerEntity): Float = healAmount.get(player)

    override fun getOtherSkills(player: PlayerEntity): Set<Skill> =
        player.learnedSkills.filter {
            it is HealingSkill
                && it != this
                && it.cooldownWithOthers(this)
                && cooldownWithOthers(it)
        }.toSet()

    open fun cooldownWithOthers(skill: Skill): Boolean = true
}