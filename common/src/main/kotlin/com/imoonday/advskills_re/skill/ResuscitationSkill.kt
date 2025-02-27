package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*

class ResuscitationSkill : Skill(
    SkillConfig(
        id = "resuscitation",
        types = listOf(SkillType.PASSIVE, SkillType.DEFENSE),
        cooldown = 300,
        rarity = SkillRarity.LEGENDARY
    )
), DeathTrigger, AutoStopTrigger, DamageTrigger {

    private val reviveHealth = param("revive_health", 1.0f)
        .min(0.0f)
        .build()
    private val immuneDuration = paramDuration("immune_duration", 2 * 20, "immune").build()
    private val regenDuration = paramDuration("regen_duration", 30 * 20, "regen").build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.passive(name)

    override fun allowDeath(player: ServerPlayerEntity, source: DamageSource, amount: Float): Boolean {
        if (player.isCooling()) return true
        player.health = reviveHealth.get(player)
        player.startUsing()
        player.startCooling()
        player.world.sendEntityStatus(player, EntityStatuses.USE_TOTEM_OF_UNDYING)
        val duration = regenDuration.get(player)
        player.addStatusEffect(StatusEffectInstance(StatusEffects.REGENERATION, duration))
        return false
    }

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?,
    ): Boolean = player.isUsing()

    override fun getMaxUseTime(player: PlayerEntity): Int = immuneDuration.get(player)
}
