package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.attribute.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import kotlin.math.*

class DopingSkill : Skill(
    SkillConfig(
        id = "doping",
        types = listOf(SkillType.ENHANCEMENT),
        cooldown = 3,
        rarity = SkillRarity.MYTHIC
    )
), AttributeTrigger, AutoStopTrigger, UsingRenderTrigger {

    private val dopingDuration = paramDuration("doping_duration", 10 * 20, "duration").build()
    private val speedBoost = param("speed_boost", 0.5)
        .enhance("speed")
        .value(0.05)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val healthCost = param("health_cost", 5f)
        .enhance("cost")
        .value(-0.16)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun getAttributes(player: PlayerEntity): Map<EntityAttribute, EntityAttributeModifier> = mapOf(
        EntityAttributes.GENERIC_MOVEMENT_SPEED to EntityAttributeModifier(
            createUuid("Doping"),
            "Doping",
            speedBoost.get(player),
            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        )
    )

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this) {
        user.addAttributes()
        val cost = healthCost.get(user)
        user.health = max(user.health - cost, 1f)
        user.playSound(ModSounds.DASH.get())
    }

    override fun tick(player: PlayerEntity, usedTime: Int) {
        super.tick(player, usedTime)
        if (player.isUsing() && !player.isSprinting) {
            player.isSprinting = true
        }
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = dopingDuration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        player.removeAttributes()
        player.startCooling()
        super.onStop(player)
    }

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) {
        super<AttributeTrigger>.postUnequipped(player, slot)
        super<AutoStopTrigger>.postUnequipped(player, slot)
    }
}