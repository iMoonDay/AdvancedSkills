package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.attribute.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class MeteorShowerSkill : LongPressSkill(
    SkillConfig(
        id = "meteor_shower",
        types = listOf(SkillType.ATTACK, SkillType.DESTRUCTION),
        cooldown = 120,
        rarity = SkillRarity.MYTHIC
    )
), AttributeTrigger, UsingRenderTrigger, DangerTrigger {

    private val minMeteorCount = param("min_meteor_count", 5).build()
    private val maxMeteorCount = param("max_meteor_count", 10).build()
    private val bonusMeteorCount = param("bonus_meteor_count", 0)
        .enhance("count")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val chargeTime = paramChargeTime("charge_time", 10 * 20).build()
    private val movementPenalty = paramMovementPenalty("movement_penalty", 0.5).build()
    private val impactRange = param("impact_range", 10.0)
        .enhance("range")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val meteorSize = param("meteor_size", 1.0f)
        .enhance("size")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val fallSpeed = param("fall_speed", 1.0)
        .enhance("speed")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun getAttributes(player: PlayerEntity): Map<EntityAttribute, EntityAttributeModifier> = mapOf(
        EntityAttributes.GENERIC_MOVEMENT_SPEED to EntityAttributeModifier(
            createUuid("Meteor Shower Charging"),
            "Meteor Shower Charging",
            -movementPenalty.get(player),
            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        )
    )

    override fun onPress(player: ServerPlayerEntity): UseResult {
        player.addAttributes()
        return super.onPress(player)
    }

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        player.removeAttributes()
        player.stopUsing()
        if (pressedTime < getMaxUseTime(player)) {
            player.startCooling(10)
            return UseResult.fail(failedMessage)
        }
        val targetPos = player.raycast(512.0, 0f, false).pos
        val random = player.random
        val minCount = minMeteorCount.get(player)
        val maxCount = maxMeteorCount.get(player, minCount)
        val bonusCount = bonusMeteorCount.get(player)
        val count = (minCount..maxCount).random() + bonusCount
        val range = impactRange.get(player)
        val size = meteorSize.get(player)
        val speed = fallSpeed.get(player)

        for (i in 0 until count) {
            val x = targetPos.x + random.nextDouble() * range * 2 - range
            val z = targetPos.z + random.nextDouble() * range * 2 - range
            val r = (random.nextFloat() + 0.5f) * size
            player.world.spawnEntity(
                MeteoriteEntity(player.world, Vec3d(x, player.world.topY + r * 2.0, z), r, player).apply {
                    velocity = Vec3d(
                        random.nextDouble() * 0.2 - 0.1,
                        -2.0 * speed,
                        random.nextDouble() * 0.2 - 0.1
                    )
                }
            )
        }
        return UseResult.success()
    }

    override fun getMaxUseTime(player: PlayerEntity): Int =
        chargeTime.get(player)

    override fun onUnequipped(player: ServerPlayerEntity, slot: SkillSlot): Boolean {
        if (player.isUsing()) player.startCooling(10)
        return true
    }

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) =
        super<AttributeTrigger>.postUnequipped(player, slot)
}