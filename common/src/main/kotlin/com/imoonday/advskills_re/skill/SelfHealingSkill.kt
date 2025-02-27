package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class SelfHealingSkill : Skill(
    SkillConfig(
        id = "self_healing",
        types = listOf(SkillType.PASSIVE, SkillType.RESTORATION),
        rarity = SkillRarity.RARE
    )
), AutoTrigger, AutoStopTrigger, PostDamagedTrigger {

    private val chargeTime = paramChargeTime("charge_time", 10 * 20, "time")
        .genericText(false)
        .build()
    private val healAmount = param("heal_amount", 2.0f)
        .enhance("heal_amount")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .genericText()
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.passive(name)

    override fun shouldStart(player: ServerPlayerEntity): Boolean = !player.isDead && player.health < player.maxHealth

    override fun getMaxUseTime(player: PlayerEntity): Int = chargeTime.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        if (!player.hasEquipped()) return

        val amount = healAmount.get(player)
        player.heal(amount)
        player.spawnParticles(
            ParticleTypes.HEART, false, player.centerPos, amount.toInt(), 0.5, 0.5, 0.5, 0.1
        )
    }

    override fun postDamaged(amount: Float, source: DamageSource, player: ServerPlayerEntity, attacker: LivingEntity?) {
        super.postDamaged(amount, source, player, attacker)
        if (!player.isUsing()) return
        player.stopUsing()
        if (shouldStart(player)) {
            player.startUsing()
        }
    }

    override fun shouldFlashIcon(player: PlayerEntity): Boolean = false

    override fun getProgress(player: PlayerEntity): Double = 1.0 - super.getProgress(player)
}