package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import net.minecraft.entity.player.*
import net.minecraft.item.*
import net.minecraft.util.*

class FasterEatingSkill : PassiveSkill(
    SkillConfig(
        id = "faster_eating",
        rarity = SkillRarity.SUPERB
    ), customToggles = true
), ItemMaxUseTimeTrigger {

    private val speedBoost = param("consume_speed_boost", 0.5f)
        .range(0.0f, 1.0f)
        .enhance("speed")
        .value(0.05)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun getItemMaxUseTimeMultiplier(player: PlayerEntity, stack: ItemStack): Float {
        if (!isAvailable(player)) return 0f

        val useAction = stack.item.getUseAction(stack)
        if (!(stack.isFood
                || stack.item is PotionItem
                || useAction == UseAction.EAT
                || useAction == UseAction.DRINK)
        ) return 0f

        return -speedBoost.get(player)
    }
}
