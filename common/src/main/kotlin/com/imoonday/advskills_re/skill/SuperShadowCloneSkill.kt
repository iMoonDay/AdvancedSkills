package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.effect.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class SuperShadowCloneSkill : Skill(
    SkillConfig(
        id = "super_shadow_clone",
        types = listOf(SkillType.SUMMON),
        cooldown = 90,
        rarity = SkillRarity.LEGENDARY
    )
), SendPlayerVelocityTrigger {

    private val moveTime = param("clone_move_time", 5 * 20).build()
    private val cloneCount = param("clone_count", 8)
        .min(0)
        .enhance("count")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val invisibilityDuration = paramDuration("invisibility_duration", 5 * 20, "duration").build()
    private val attackHostiles = param("attack_hostiles", false)
        .enhance("attack")
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val cloneCount = cloneCount.get(user)
        val moveTime = moveTime.get(user)
        val attackHostiles = attackHostiles.get(user)
        spawnClones(user, cloneCount, moveTime, attackHostiles)
        val duration = invisibilityDuration.get(user)
        user.addStatusEffect(StatusEffectInstance(StatusEffects.INVISIBILITY, duration, 0, true, false, true))
        return UseResult.success()
    }

    private fun spawnClones(player: ServerPlayerEntity, amount: Int, moveTime: Int, attackHostiles: Boolean) {
        val fullCircle = 360f
        val angleStep = fullCircle / amount
        val yaw = player.yaw
        for (i in 0 until amount) {
            val angle = i * angleStep + yaw
            val adjustedAngle = when {
                angle >= 180 -> angle - fullCircle
                angle <= -180 -> angle + fullCircle
                else -> angle
            }
            player.world.spawnEntity(
                createCloneEntity(
                    player,
                    player.getRotationVector(0f, adjustedAngle),
                    moveTime,
                    attackHostiles
                ).apply {
                    this.yaw = adjustedAngle
                    headYaw = adjustedAngle
                })
        }
    }

    private fun createCloneEntity(
        player: ServerPlayerEntity,
        horizontalRotation: Vec3d,
        moveTime: Int,
        attackHostiles: Boolean
    ): ClonePlayerEntity = ClonePlayerEntity(player.world, player, attackHostiles).apply {
        moveVelocity = horizontalRotation * (player.velocity.length() * 2.0).coerceAtMost(1.0)
        this.moveTime = moveTime
        if (player.velocity.y > 0) {
            jumpControl.setActive()
            setJumping(true)
        }
    }
}