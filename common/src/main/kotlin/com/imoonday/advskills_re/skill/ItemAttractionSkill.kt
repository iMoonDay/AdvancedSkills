package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.client.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.player.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class ItemAttractionSkill : LongPressSkill(
    SkillConfig(
        id = "item_attraction",
        types = listOf(SkillType.UTILITY),
        cooldown = 15,
        rarity = SkillRarity.SUPERB
    )
), UsingRenderTrigger, GlowingTrigger {

    private val attractExp = param("attract_exp", false)
        .enhance("exp")
        .build()
    private val attractDuration =
        paramDuration("attract_duration", 10 * 20, "duration").build()
    private val attractRange = param("attract_range", 15.0)
        .enhance("range")
        .value(3.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val attractForce = param("attract_force", 0.25)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        player.stopUsing()
        return UseResult.success()
    }

    override fun tick(player: PlayerEntity, usedTime: Int) {
        super.tick(player, usedTime)
        if (!player.isUsing()) return

        val range = getRange(player)
        val force = attractForce.get(player)
        val world = player.world
        world.getOtherEntities(
            player,
            player.boundingBox.expand(range)
        ) { checkAttractiveEntity(player, it) }.forEach {
            if (world.isClient) {
                it.world.addParticle(
                    ParticleTypes.ENCHANT,
                    it.x,
                    it.boundingBox.maxY,
                    it.z,
                    0.0,
                    0.25,
                    0.0
                )
            } else {
                it.velocity = player.eyePos.subtract(it.pos).normalize().multiply(force)
                it.velocityDirty = true
                if (it.horizontalCollision) it.addVelocity(0.0, 0.25, 0.0)
            }
        }
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = attractDuration.get(player)

    private fun checkAttractiveEntity(player: PlayerEntity, entity: Entity) =
        entity is ItemEntity && !entity.cannotPickup() || attractExp.get(player) && entity is ExperienceOrbEntity

    private fun getRange(player: PlayerEntity) = attractRange.get(player)

    override fun isGlowing(entity: Entity, clientPlayer: PlayerEntity): Boolean =
        (clientPlayer.isUsing() && checkAttractiveEntity(clientPlayer, entity)
            && clientPlayer.boundingBox.expand(getRange(clientPlayer)).contains(entity.pos))
}