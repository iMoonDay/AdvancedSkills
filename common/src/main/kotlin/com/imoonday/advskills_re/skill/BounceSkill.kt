package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

abstract class BounceSkill(
    settings: SkillSettings,
    duration: Int,
    damageBoost: Float = 1.0f,
    baseChance: Float? = null
) : Skill(settings), DamageTrigger, BounceTrigger, UsingRenderTrigger {

    private val bounceSound = param("bounce_sound", SoundEvents.ITEM_SHIELD_BLOCK).build()
    private val bounceDuration = paramDuration("bounce_duration", duration, "bounce_duration")
        .genericText()
        .build()
    private val bounceBoost = param("bounce_boost", damageBoost)
        .min(0.0f)
        .enhance("bounce_boost", EnhancementOperation.MULTIPLY_TOTAL)
        .value(0.1)
        .descArg(ArgFormatter.INT_PERCENT)
        .genericText()
        .build()
    private val bounceChance = baseChance?.let {
        param("bounce_chance", it)
            .range(0.0f, 1.0f)
            .enhance("bounce_chance", EnhancementOperation.ADDITION)
            .value(0.05)
            .descArg(ArgFormatter.INT_PERCENT)
            .genericText()
            .build()
    }

    override fun initSettings(settings: SkillSettings) {
        super.initSettings(settings)
        settings.addTypeToTopIfAbsent(SkillType.DEFENSE)
    }

    override fun use(user: ServerPlayerEntity): UseResult = startBouncing(user)

    override fun getMaxUseTime(player: PlayerEntity): Int = bounceDuration.get(player)

    protected fun bounceFailed(player: ServerPlayerEntity) =
        player.sendMessage(translate("bounce.failed"), true)

    protected fun bounce(
        player: ServerPlayerEntity,
        attacker: LivingEntity?,
        amount: Float,
    ) {
        bounceSound.playSoundFromEntity(null, player)
        val damage = amount * bounceBoost.get(player)
        attacker?.damage(player.damageSources.thorns(player), damage)?.let {
            player.sendMessage(
                translate("bounce.${if (it) "success" else "failed"}"),
                true
            )
        }
    }

    protected fun ServerPlayerEntity.bounce(
        attacker: LivingEntity?,
        amount: Float,
    ): Boolean {
        val chance = bounceChance?.get(this) ?: return false
        return if (random.nextFloat() < chance) {
            bounce(this, attacker, amount)
            true
        } else {
            bounceFailed(this)
            false
        }
    }
}