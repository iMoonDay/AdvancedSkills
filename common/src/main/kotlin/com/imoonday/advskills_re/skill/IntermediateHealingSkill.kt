package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*

class IntermediateHealingSkill : HealingSkill(
    SkillConfig(
        id = "intermediate_healing",
        types = listOf(SkillType.RESTORATION),
        cooldown = 30,
        rarity = SkillRarity.SUPERB
    ).withDisabled(true), 8.0f
)