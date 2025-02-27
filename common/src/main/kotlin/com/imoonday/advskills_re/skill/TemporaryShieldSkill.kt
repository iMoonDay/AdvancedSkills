package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import kotlin.math.*

class TemporaryShieldSkill : Skill(
    SkillConfig(
        id = "temporary_shield",
        types = listOf(SkillType.DEFENSE),
        cooldown = 30,
        rarity = SkillRarity.LEGENDARY
    )
), AutoStopTrigger {

    private val shieldDuration = paramDuration("shield_duration", 10 * 20, "duration").build()
    private val chargeInterval = param("charge_interval", 20)
        .min(1)
        .enhance("interval")
        .value(-2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val maxAbsorption = param("max_absorption", 10.0f)
        .enhance("absorption")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this).withCooling(true)

    override fun getMaxUseTime(player: PlayerEntity): Int = shieldDuration.get(player)

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        super.serverTick(player, usedTime)
        if (!player.isUsing()) return
        val interval = chargeInterval.get(player)
        val maxAbsorption = maxAbsorption.get(player)
        if (maxAbsorption > 0.0f && usedTime % min(interval, (getMaxUseTime(player) / maxAbsorption).toInt()) == 0) {
            player.absorptionAmount = (player.absorptionAmount + 1).coerceAtMost(maxAbsorption)
        }
    }
}