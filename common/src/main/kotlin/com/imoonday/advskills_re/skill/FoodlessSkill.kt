package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*

class FoodlessSkill : PassiveSkill(
    SkillConfig(
        id = "foodless",
        types = listOf(SkillType.PASSIVE, SkillType.UTILITY),
        rarity = SkillRarity.RARE
    ), customToggles = true
), HungerTrigger {

    private val minHunger = param("min_hunger", 2)
        .min(0)
        .enhance("min_hunger")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun onFoodLevelChange(player: PlayerEntity, level: Int): Int {
        if (!isAvailable(player)) return level

        val minHunger = minHunger.get(player)
        return level.coerceAtLeast(minHunger)
    }

    override fun onActivated(user: ServerPlayerEntity) {
        super.onActivated(user)
        val minHunger = minHunger.get(user)
        val hungerManager = user.hungerManager
        if (hungerManager.foodLevel < minHunger) {
            hungerManager.foodLevel = minHunger
        }
    }
}