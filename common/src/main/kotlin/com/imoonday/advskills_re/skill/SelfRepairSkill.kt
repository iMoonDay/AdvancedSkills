package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.item.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class SelfRepairSkill : Skill(
    SkillConfig(
        id = "self_repair",
        types = listOf(SkillType.PASSIVE),
        rarity = SkillRarity.SUPERB,
        cooldown = 10
    )
), AutoTrigger, AutoStopTrigger {

    private val chargeTime = paramChargeTime("charge_time", 10 * 20, "time")
        .genericText(false)
        .build()
    private val repairThreshold = param("repair_threshold", 0.5f)
        .max(1.0f)
        .enhance("threshold")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.passive(name)

    override fun shouldStart(player: ServerPlayerEntity): Boolean =
        player.armorItems.filter { it.isDamaged }.any { it.damage > getMaxRepairLimit(player, it) }

    override fun getMaxUseTime(player: PlayerEntity): Int = chargeTime.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        if (!player.hasEquipped()) return

        val repaired = player.armorItems
            .filter { it.isDamaged && it.damage > getMaxRepairLimit(player, it) }
            .count {
                it.damage -= 1
                true
            }
        if (repaired > 0) {
            player.spawnParticles(
                ParticleTypes.COMPOSTER, false, player.centerPos, repaired, 0.5, 0.5, 0.5, 0.1
            )
        }
    }

    fun getMaxRepairLimit(player: PlayerEntity, stack: ItemStack): Int {
        val threshold = 1.0f - repairThreshold.get(player)
        return (stack.maxDamage * threshold).toInt().coerceAtLeast(0)
    }

    override fun shouldFlashIcon(player: PlayerEntity): Boolean = false

    override fun getProgress(player: PlayerEntity): Double = 1.0 - super.getProgress(player)
}