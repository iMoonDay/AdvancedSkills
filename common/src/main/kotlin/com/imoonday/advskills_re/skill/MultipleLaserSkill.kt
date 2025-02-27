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
import net.minecraft.entity.projectile.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.text.*
import net.minecraft.util.hit.*
import org.joml.*

class MultipleLaserSkill : LongPressSkill(
    SkillConfig(
        id = "multiple_laser",
        types = listOf(SkillType.ATTACK),
        cooldown = 45,
        rarity = SkillRarity.LEGENDARY
    )
), DangerTrigger {

    private val damageInterval = param("damage_interval", 2)
        .min(1)
        .build()
    private val laserSound = param("laser_sound", ModSounds.LASER.get()).build()
    private val laserDuration = paramDuration("laser_duration", 10 * 20, "duration")
        .genericText()
        .build()
    private val laserDamage = param("laser_damage", 2.0f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val laserRange = param("laser_range", 64.0)
        .enhance("range")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        super.serverTick(player, usedTime)
        if (!player.isUsing()) return
        val cameraPos = player.getCameraPosVec(0f)
        val range = laserRange.get(player)
        val maxDistance = player.raycastVisualBlock(range).let {
            (if (it.type == HitResult.Type.MISS) range else it.pos.distanceTo(cameraPos))
        }
        if (usedTime % 4 == 0) {
            laserSound.playSoundAt(player.world, player.blockPos)
        }
        val interval = damageInterval.get(player)
        if (usedTime % interval == 0) {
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
            val damage = laserDamage.get(player)
            entities.forEach { it.damage(player.damageSources.magic(), damage) }
        }
    }

    override fun clientTick(player: PlayerEntity, usedTime: Int) {
        super.clientTick(player, usedTime)
        if (!player.isUsing()) return
        val interval = damageInterval.get(player)
        if (usedTime % interval != 0) return
        val start = player.centerPos
        val length = player.raycastVisualBlock(laserRange.get(player)).pos.distanceTo(start)
        val color = Vector3f(0f, 1f, 0f)
        var offset = 0.1
        val world = player.world
        while (offset <= length) {
            val pos = start + player.rotationVector * offset
            world.addParticle(
                DustParticleEffect(color, 1f),
                true,
                pos.x, pos.y, pos.z,
                0.0, 0.0, 0.0,
            )
            offset += 0.1
        }
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = laserDuration.get(player)

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        player.stopAndCooldown(calculateCooldown(player, pressedTime))
        return UseResult.fail(Text.empty())
    }

    private fun calculateCooldown(player: PlayerEntity, pressedTime: Int) =
        (pressedTime.toFloat() / getMaxUseTime(player) * cooldown).toInt()

    override fun onUnequipped(player: ServerPlayerEntity, slot: SkillSlot): Boolean {
        if (player.isUsing()) player.startCooling(calculateCooldown(player, player.getUsedTime()))
        return true
    }
}