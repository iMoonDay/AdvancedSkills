package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.projectile.*
import net.minecraft.network.packet.s2c.play.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.util.hit.*
import org.joml.*

class LaserEyeSkill : Skill(
    SkillConfig(
        id = "laser_eye",
        types = listOf(SkillType.ATTACK),
        cooldown = 15,
        rarity = SkillRarity.EPIC
    )
) {

    private val laserSound = param("laser_sound", ModSounds.LASER.get()).build()
    private val laserCount = param("laser_count", 1)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val laserRange = param("laser_range", 64.0)
        .min(0.0)
        .enhance("range")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val laserDamage = param("laser_damage", 8.0f)
        .min(0.0f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val times = laserCount.get(user)
        val range = laserRange.get(user)
        val damage = laserDamage.get(user)
        val sound = laserSound.getOrNull()

        user.executeAndAddTask(5, times) {
            execute(user, range, damage, sound)
            true
        }
        return UseResult.success()
    }

    private fun execute(player: ServerPlayerEntity, range: Double, damage: Float, sound: SoundEvent?) {
        val cameraPos = player.getCameraPosVec(0f)
        val maxDistance = player.raycastVisualBlock(range).let {
            if (it.type == HitResult.Type.MISS) range else it.pos.distanceTo(cameraPos)
        }
        val particles: MutableList<ParticleS2CPacket> = mutableListOf()
        var offset = 0.1
        while (offset <= maxDistance) {
            val pos = player.eyePos + player.rotationVector * offset
            particles += ParticleS2CPacket(
                DustParticleEffect(LASER_COLOR, 1f),
                true,
                pos.x, pos.y, pos.z,
                0f, 0f, 0f,
                0f, 1
            )
            offset += 0.1
        }
        player.serverWorld.players.forEach { it.sendPacket(BundleS2CPacket(particles)) }

        sound?.let { player.playSound(it) }

        val entities: MutableList<LivingEntity> = mutableListOf()
        while (true) {
            ProjectileUtil.raycast(
                player,
                cameraPos,
                cameraPos.add(player.rotationVector.multiply(maxDistance)),
                player.boundingBox.stretch(player.rotationVector.multiply(maxDistance)),
                { !it.isSpectator && it.isAlive && it.isLiving && it !in entities },
                maxDistance * maxDistance
            )?.takeUnless { it.type == HitResult.Type.MISS }?.let {
                entities.add(it.entity as LivingEntity)
            } ?: break
        }
        entities.forEach { it.damage(player.damageSources.magic(), damage) }
    }

    companion object {

        private val LASER_COLOR = Vector3f(237 / 255f, 47 / 255f, 50 / 255f)
    }
}