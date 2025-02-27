package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.mixin.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.network.packet.s2c.play.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class WallJumpSkill : PassiveSkill(
    SkillConfig(
        id = "wall_jump",
        types = listOf(SkillType.MOVEMENT),
        rarity = SkillRarity.SUPERB
    )
), AutoTrigger, SendPlayerDataTrigger, UsingProgressTrigger, FallTrigger, StopTrigger {

    private val jumpSound = param("jump_sound", ModSounds.DASH.get()).build()
    private val jumpForce = param("jump_force", 1.0)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun shouldStart(player: ServerPlayerEntity): Boolean =
        player.getPersistentData().getBoolean(NBT_JUMP_TRIGGERED)

    override fun shouldStop(player: ServerPlayerEntity): Boolean {
        if (player.abilities.flying) {
            player.getPersistentData().remove(NBT_WALL_JUMPED)
            return true
        }
        return player.isOnGround
    }

    override fun postStop(player: PlayerEntity) {
        super.postStop(player)
        player.getPersistentData().remove(NBT_JUMP_TRIGGERED)
    }

    override fun tick(player: ServerPlayerEntity) {
        super.tick(player)
        if (!player.isUsing()) return

        if (shouldStart(player)) {
            val pos = player.eyePos.offset(player.horizontalFacing, player.width / 2.0 + 0.1).toBlockPos()
            val world = player.world
            val colliding = (!world.getBlockState(pos).isAir || !world.getBlockState(pos.down()).isAir)
            if (colliding) {
                jumpSound.playSoundAt(world, player.blockPos)
                jump(player)
                val data = player.getPersistentData()
                data.remove(NBT_JUMP_TRIGGERED)
                data.putBoolean(NBT_WALL_JUMPED, true)
            } else {
                player.sendPacket(EntityPositionS2CPacket(player))
                player.updateVelocity()
            }
        }
    }

    private fun jump(player: PlayerEntity) {
        player.isSprinting = false
        player.jump()
        val jumpForce = jumpForce.get(player)
        player.velocity -= Vec3d.of(player.horizontalFacing.vector) * 0.25 * jumpForce
        player.abilities.flying = false
    }

    override fun onFall(amount: Int, player: ServerPlayerEntity, fallDistance: Float, damageMultiplier: Float): Int {
        val data = player.getPersistentData()
        return if (data.getBoolean(NBT_WALL_JUMPED)) {
            data.remove(NBT_WALL_JUMPED)
            amount / 2
        } else {
            amount
        }
    }

    override fun write(player: PlayerEntity, data: NbtCompound): NbtCompound {
        val jumped = hasJumped(player)
        data.putBoolean(NBT_JUMP_TRIGGERED, jumped)
        if (jumped) {
            jump(player)
        }
        return data
    }

    override fun getSendTime(): SendTime = SendTime.PREDICATE

    override fun shouldSendData(player: PlayerEntity): Boolean = player is ServerPlayerEntity || hasJumped(player)

    private fun hasJumped(player: PlayerEntity): Boolean {
        val pos = player.eyePos.offset(player.horizontalFacing, player.width / 2.0 + 0.1).toBlockPos()
        val jumping = (player as LivingEntityAccessor).isJumping && !player.isOnGround && !player.abilities.flying
        val colliding = player.horizontalCollision && jumping &&
            (!player.world.getBlockState(pos).isAir || !player.world.getBlockState(pos.down()).isAir)
        return jumping && colliding
    }

    override fun getProgress(player: PlayerEntity): Double = if (player.isUsing()) 1.0 else 0.0

    companion object {

        private const val NBT_JUMP_TRIGGERED = "JumpTriggered"
        private const val NBT_WALL_JUMPED = "WallJumped"
    }
}