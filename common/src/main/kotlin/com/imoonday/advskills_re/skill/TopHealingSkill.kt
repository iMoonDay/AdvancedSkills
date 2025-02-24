package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*

class TopHealingSkill : HealingSkill(
    SkillSettings(
        id = "top_healing",
        types = listOf(SkillType.RESTORATION),
        cooldown = 60,
        rarity = SkillRarity.LEGENDARY
    ).withDisabled(true), 16.0f
)
