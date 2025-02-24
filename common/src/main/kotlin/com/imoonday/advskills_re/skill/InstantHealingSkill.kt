package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*

class InstantHealingSkill : HealingSkill(
    SkillSettings(
        id = "instant_healing",
        types = listOf(SkillType.RESTORATION),
        cooldown = 25,
        rarity = SkillRarity.EPIC
    ),
    healingAmount = 6.0f,
    {
        value(2.0)
        maxLevel(7)
        descArg(ArgFormatter.INT)
        operation(EnhancementOperation.ADDITION)
    }
) {

    override fun cooldownWithOthers(skill: Skill): Boolean = false
}