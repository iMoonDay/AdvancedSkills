package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*

class PrimaryHealingSkill : HealingSkill(
    SkillSettings(
        id = "primary_healing",
        types = listOf(SkillType.RESTORATION),
        cooldown = 15,
        rarity = SkillRarity.RARE
    ).withDisabled(true), 4.0f
)