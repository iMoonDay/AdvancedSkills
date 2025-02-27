package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.UseResult
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import kotlin.math.*

class MasterySkill : Skill(
    SkillConfig(
        id = "mastery",
        types = listOf(SkillType.PASSIVE),
        rarity = SkillRarity.LEGENDARY
    )
), CooldownTrigger {

    private val cooldownReduction = param("cooldown_reduction", 0.2)
        .max(1.0)
        .enhance("reduction")
        .value(0.06)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.passive(name)

    override fun getCooldown(player: PlayerEntity, original: Int): Int {
        val reduction = 1.0 - cooldownReduction.get(player)
        return (original * reduction).toInt().coerceAtLeast(min(original, 20))
    }
}