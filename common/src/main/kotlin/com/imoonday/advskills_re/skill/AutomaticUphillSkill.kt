package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import net.minecraft.entity.player.*

class AutomaticUphillSkill : PassiveSkill(
    SkillConfig(
        id = "automatic_uphill",
        types = listOf(SkillType.MOVEMENT),
        rarity = SkillRarity.RARE
    ), toggleable = true
), StepHeightTrigger, PersistentTrigger {

    private val stepHeight = param("step_height", 1.0f)
        .enhance("height")
        .value(0.5)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()

    override fun getStepHeight(player: PlayerEntity): Float? {
        if (!isAvailable(player)) return null
        return stepHeight.get(player)
    }
}