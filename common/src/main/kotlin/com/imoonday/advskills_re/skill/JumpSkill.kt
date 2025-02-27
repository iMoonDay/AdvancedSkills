package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class JumpSkill : PassiveSkill(
    SkillConfig(
        id = "jump",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 2,
        rarity = SkillRarity.COMMON
    ),
    toggleable = true
), TickTrigger, UsingProgressTrigger, JumpStateTrigger, StopTrigger, FallFlyingTrigger {

    private val jumpForce = param("jump_force", 1.0)
        .enhance("force")
        .value(0.35)
        .operation(EnhancementOperation.ADDITION)
        .maxLevel(3)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val jumpCount = param("jump_count", 1)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .maxLevel(4)
        .descArg(ArgFormatter.INT)
        .build()

    override fun writeStartUsingData(user: ServerPlayerEntity): NbtCompound? {
        val jumpCount = jumpCount.get(user)
        if (jumpCount > 0) {
            return NbtCompound().apply { putInt(NBT_REMAINING_COUNT, jumpCount) }
        }
        return null
    }

    override fun onDeactivated(user: ServerPlayerEntity) {
        super.onDeactivated(user)
        user.startCooling()
    }

    override fun onJumped(player: PlayerEntity, onGround: Boolean) {
        super.onJumped(player, onGround)
        val remainingCount = player.getRemainingCount()
        if (remainingCount <= 0 || !canJump(player, onGround)) {
            return
        }

        player.run {
            setRemainingCount(remainingCount - 1)
            stopFallFlying()
            fallDistance = 0.0f
            jump()
            val force = jumpForce.get(this)
            velocity = velocity.multiply(1.0, force, 1.0)
            for (i in 0 until 10) {
                world.addParticle(
                    ParticleTypes.CLOUD,
                    x + random.nextGaussian() * 0.5,
                    y,
                    z + random.nextGaussian() * 0.5,
                    random.nextGaussian() * 0.1,
                    random.nextGaussian() * 0.1,
                    random.nextGaussian() * 0.1
                )
            }
        }
    }

    private fun canJump(player: PlayerEntity, onGround: Boolean): Boolean =
        !(player.isCooling() || onGround || player.abilities.flying || player.isFallFlying || !isAvailable(player))

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        super.serverTick(player, usedTime)

        val available = isAvailable(player)
        if (player.isOnGround || !available) {
            val jumpCount = jumpCount.get(player)
            if (jumpCount > 0) {
                val remainingCount = player.getRemainingCount()
                if (available && remainingCount != jumpCount) {
                    player.setRemainingCount(jumpCount)
                    if (remainingCount < jumpCount) {
                        player.startCooling()
                    } else {
                        player.syncData()
                    }
                }
            }
        }
    }

    override fun canStartFallFlying(player: PlayerEntity): Boolean {
        val remainingCount = player.getRemainingCount()
        return remainingCount <= 0 || !canJump(player, player.isOnGround)
    }

    override fun shouldDisplay(player: PlayerEntity): Boolean =
        isAvailable(player) && !player.isCooling()

    override fun isInUsingState(player: PlayerEntity): Boolean =
        shouldDisplay(player) && player.getRemainingCount() < jumpCount.get(player)

    override fun getProgress(player: PlayerEntity): Double {
        val remainingCount = player.getRemainingCount()
        return (remainingCount.toDouble() / jumpCount.get(player).toDouble()).coerceIn(0.0, 1.0)
    }

    override fun canBeEmpty(player: PlayerEntity): Boolean = true

    private fun PlayerEntity.getRemainingCount(): Int = getActiveData().getInt(NBT_REMAINING_COUNT)

    private fun PlayerEntity.setRemainingCount(count: Int) = getActiveData().putInt(NBT_REMAINING_COUNT, count)

    companion object {

        private const val NBT_REMAINING_COUNT = "RemainingCount"
    }
}