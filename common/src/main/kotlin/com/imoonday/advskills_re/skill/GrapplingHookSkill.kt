package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.util.hit.*
import kotlin.math.*

class GrapplingHookSkill : LongPressSkill(
    SkillConfig(
        id = "grappling_hook",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 15,
        rarity = SkillRarity.EPIC
    )
), UsingRenderTrigger, WorldRendererTrigger, CrosshairTrigger, SaveMovingTrigger {

    private val hookDuration = paramDuration("hook_duration", 3 * 20, "duration")
        .genericText()
        .build()
    private val hookRange = param("hook_range", 30.0)
        .min(0.0)
        .enhance("range")
        .value(4.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val grabAnything = param("grab_anything", false)
        .enhance()
        .build()

    override fun onPress(player: ServerPlayerEntity): UseResult {
        val grabAnything = grabAnything.get(player)
        val raycast = if (grabAnything) player.raycastLivingEntity(getMaxDistance(player))
            ?: player.raycastBlock(getMaxDistance(player)) else player.raycastBlock(getMaxDistance(player))
        return if (grabAnything || raycast.type != HitResult.Type.MISS) {
            UseResult.startUsing(player, this, NbtUtils.writeVec3dToTag(raycast.pos))
        } else {
            UseResult.fail(failedMessage)
        }
    }

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        player.stopAndCooldown()
        return UseResult.success()
    }

    override fun tick(player: PlayerEntity, usedTime: Int) {
        if (player.isUsing()) {
            player.fallDistance = 0f
            player.stopFallFlying()
            getGrabbedPos(player)?.run {
                val pos = player.pos
                val distance = distanceTo(pos)
                if (player.blockPos.down() == toBlockPos()
                    || player.calculateAngle(this) > PI / 4.5
                ) {
                    player.stopAndCooldown()
                    return@run
                }
                val rotation = player.rotationVector
                val newVelocity = add(
                    rotation.x,
                    player.height.toDouble() / 2.0 + rotation.y,
                    rotation.z
                ).subtract(pos).normalize()
                    .multiply((distance / getMaxDistance(player)) + 1)
                player.addVelocity((newVelocity - player.velocity).multiply(0.5))
                player.velocityDirty = true
            }
        }
        super.tick(player, usedTime)
    }

    fun getGrabbedPos(player: PlayerEntity) = NbtUtils.readVec3d(player.getActiveData())

    override fun getMaxUseTime(player: PlayerEntity): Int = hookDuration.get(player)

    override fun getCrosshair(player: PlayerEntity): Crosshair =
        if (player.isReady()
            && (grabAnything.get(player)
                || player.raycastBlock(getMaxDistance(player)).type != HitResult.Type.MISS)
        ) Crosshairs.RING
        else Crosshairs.NONE

    private fun getMaxDistance(player: PlayerEntity) = hookRange.get(player)
}