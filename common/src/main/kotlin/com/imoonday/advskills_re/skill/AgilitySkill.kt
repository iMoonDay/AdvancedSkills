package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import net.minecraft.entity.attribute.*
import net.minecraft.entity.player.*

class AgilitySkill : PassiveSkill(
    SkillConfig(
        id = "agility",
        rarity = SkillRarity.RARE
    ), customToggles = true
) {

    private val speedBoost = param("movement_speed_boost", 0.2)
        .min(0.0)
        .enhance("speed")
        .value(0.04)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun getAttributes(player: PlayerEntity): Map<EntityAttribute, EntityAttributeModifier> = mapOf(
        EntityAttributes.GENERIC_MOVEMENT_SPEED to EntityAttributeModifier(
            createUuid("Agility"),
            "Agility",
            speedBoost.get(player),
            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        )
    )
}