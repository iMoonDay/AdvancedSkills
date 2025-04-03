package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class PiercingSkill : Skill(
    SkillConfig(
        id = "piercing",
        types = listOf(SkillType.MOVEMENT, SkillType.ATTACK),
        cooldown = 15,
        rarity = SkillRarity.SUPERB
    )
), AutoStopTrigger, DangerTrigger, GravityTrigger {

    private val pierceSound = param("pierce_sound", ModSounds.PIERCING).build()
    private val pierceDuration = paramDuration("pierce_duration", 8, "duration").build()
    private val pierceDamage = param("pierce_damage", 6.0f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val pierceSpeed = param("pierce_speed", 1.5)
        .enhance("speed")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val pierceForce = param("pierce_force", 0.25)
        .enhance("force")
        .value(0.15)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val speed = pierceSpeed.get(user)
        return UseResult.startUsing(user, this, NbtCompound().apply {
            val velocity = user.horizontalRotationVector.normalize().multiply(speed, 0.0, speed)
            putDouble(NBT_VELOCITY_X, velocity.x)
            putDouble(NBT_VELOCITY_Z, velocity.z)
        }, sound = { if (it) pierceSound.getOrNull() else null }) {
            user.stopFallFlying()
            user.velocity = user.horizontalRotationVector.normalize().multiply(speed, 0.0, speed)
            user.updateVelocity()
        }
    }

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.velocity = Vec3d.ZERO
        player.updateVelocity()
        player.startCooling()
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = pierceDuration.get(player)

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        if (!player.isUsing()) return
        if (player.horizontalCollision) {
            onStop(player)
            player.stopUsing()
            return
        }

        val data = player.getActiveData()
        if (data.contains(NBT_VELOCITY_X) && data.contains(NBT_VELOCITY_Z)) {
            player.velocity = Vec3d(
                data.getDouble(NBT_VELOCITY_X),
                0.0,
                data.getDouble(NBT_VELOCITY_Z)
            )
            player.updateVelocity()
        }

        val damage = pierceDamage.get(player)
        val speed = pierceSpeed.get(player)
        val force = pierceForce.get(player)
        player.world.getOtherEntities(
            player, player.boundingBox
        ) { it is LivingEntity }.forEach {
            it.damage(player.damageSources.playerAttack(player), damage)
            it.addVelocity(
                player.velocity
                    .normalize()
                    .multiply(speed)
                    .withAxis(Direction.Axis.Y, force)
            )
            it.velocityDirty = true
            (it as? ServerPlayerEntity)?.updateVelocity()
        }
        super.serverTick(player, usedTime)
    }

    override fun clientTick(player: PlayerEntity, usedTime: Int) {
        super.clientTick(player, usedTime)
        if (!player.isUsing()) return
        val pos = player.pos
        val halfHeight = player.height / 2.0
        val random = player.random
        for (i in 0 until 20) {
            player.world.addParticle(
                DustParticleEffect.DEFAULT,
                pos.x + random.nextDouble() - 0.5, pos.y + halfHeight, pos.z + random.nextDouble() - 0.5,
                0.0, 0.0, 0.0
            )
        }
    }

    companion object {

        private const val NBT_VELOCITY_X = "x"
        private const val NBT_VELOCITY_Z = "z"
    }
}