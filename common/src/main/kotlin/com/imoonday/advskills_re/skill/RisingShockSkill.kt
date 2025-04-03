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
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*
import kotlin.math.*

class RisingShockSkill : Skill(
    SkillConfig(
        id = "rising_shock",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 10,
        rarity = SkillRarity.RARE
    )
), AutoStopTrigger, GravityTrigger {

    private val riseSound = param("rise_sound", ModSounds.DASH).build()
    private val riseDuration = paramDuration("rise_duration", 8, "duration").build()
    private val range = param("affect_range", 1.0)
        .min(0.0)
        .enhance("range")
        .value(0.8)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val riseSpeed = param("rise_speed", 1.0)
        .enhance("speed")
        .value(0.01)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult =
        UseResult.startUsing(user, this,
            sound = { if (it) riseSound.getOrNull() else null }
        ) {
            user.stopFallFlying()
            user.velocity = Vec3d(0.0, user.getRiseSpeed(), 0.0)
            user.updateVelocity()
        }

    override fun getMaxUseTime(player: PlayerEntity): Int = riseDuration.get(player)

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        if (!player.isUsing()) return
        val riseSpeed = player.getRiseSpeed()
        player.velocity = Vec3d(0.0, riseSpeed, 0.0)
        player.updateVelocity()
        player.spawnParticles(
            ParticleTypes.CLOUD, false, Vec3d(player.x, player.boundingBox.minY, player.z), 10, 0.5, 0.5, 0.5, 0.1
        )
        val range = range.get(player)
        player.world.getOtherEntities(player, player.boundingBox.expand(range)) { it is LivingEntity }.forEach {
            it.velocity = it.velocity.withAxis(Direction.Axis.Y, max(it.velocity.y, riseSpeed))
            it.velocityDirty = true
            (it as? ServerPlayerEntity)?.updateVelocity()
        }
        super.serverTick(player, usedTime)
    }

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    private fun PlayerEntity.getRiseSpeed(): Double {
        val multiplier = riseSpeed.get(this)
        return max(velocity.y, 0.5) * multiplier
    }
}