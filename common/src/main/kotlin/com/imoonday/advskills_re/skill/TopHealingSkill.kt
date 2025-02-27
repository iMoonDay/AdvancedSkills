package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*

class TopHealingSkill : HealingSkill(
    SkillConfig(
        id = "top_healing",
        types = listOf(SkillType.RESTORATION),
        cooldown = 60,
        rarity = SkillRarity.LEGENDARY
    ).withDisabled(true), 16.0f
)
