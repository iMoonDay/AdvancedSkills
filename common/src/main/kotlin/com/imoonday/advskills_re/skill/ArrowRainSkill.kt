package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.*
import net.minecraft.network.packet.s2c.play.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.util.hit.*
import net.minecraft.util.math.*

class ArrowRainSkill : Skill(
    SkillConfig(
        id = "arrow_rain",
        types = listOf(SkillType.ATTACK, SkillType.SUMMON),
        cooldown = 15,
        rarity = SkillRarity.RARE
    )
) {

    private val burning = param("burning", false).enhance().build()
    private val maxDistance = param("maximum_distance", 256.0).build()
    private val minArrows = param("minimum_arrows", 50).build()
    private val maxArrows = param("maximum_arrows", 100).build()
    private val waveInterval = param("wave_interval", 2).build()
    private val launchSound = param("launch_sound", SoundEvents.ENTITY_ARROW_SHOOT).build()
    private val arrowDamage = param("arrow_damage", 2.0)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val waveCount = param("wave_count", 5)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val summonRange = param("summon_range", 20.0)
        .enhance("range")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val extraArrows = param("extra_arrows", 0)
        .enhance("amount")
        .value(10.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val damage = arrowDamage.get(user)
        val maxDistance = maxDistance.get(user)
        val raycast = user.raycast(maxDistance, 0f, true)
        val center = if (raycast.type == HitResult.Type.MISS) user.pos else raycast.pos
        val waveCount = waveCount.get(user)
        val range = summonRange.get(user)
        val extraArrows = extraArrows.get(user)
        val minAmount = minArrows.get(user)
        val maxAmount = maxArrows.get(user)
        val interval = waveInterval.get(user)
        val sound = launchSound.getOrNull()
        val isBurning = burning.get(user)
        user.executeAndAddTask(interval, waveCount) {
            spawnArrows(user, center, damage, range, minAmount, maxAmount, extraArrows, sound, isBurning)
        }
        return UseResult.success()
    }

    private fun spawnArrows(
        user: ServerPlayerEntity,
        center: Vec3d,
        damage: Double,
        range: Double,
        min: Int,
        max: Int,
        extraAmount: Int,
        sound: SoundEvent?,
        isBurning: Boolean
    ): Boolean {
        val random = user.random
        val amount = random.nextBetween(min, max) + extraAmount

        sound?.let { user.serverWorld.playSound(null, center.x, center.y, center.z, it, SoundCategory.VOICE, 1f, 1f) }
        var result = false
        val particles: MutableList<ParticleS2CPacket> = mutableListOf()
        repeat(amount) {
            user.world.spawnEntity(
                UngroundedArrowEntity(
                    user.world,
                    center.x + random.nextDouble() * range - range / 2,
                    center.y + 20,
                    center.z + random.nextDouble() * range - range / 2,
                    user
                ).apply {
                    pitch = -90f
                    this.damage = damage
                    if (isBurning) {
                        this.setOnFireFor(15)
                    }
                }.also {
                    particles.add(
                        ParticleS2CPacket(
                            ParticleTypes.CLOUD,
                            false,
                            it.x, it.y, it.z,
                            1f, 0f, 1f,
                            0f, 5
                        )
                    )
                }
            ).also {
                if (it && !result) result = true
            }
        }

        if (particles.isNotEmpty()) {
            user.sendPacket(BundleS2CPacket(particles))
        }
        return result
    }
}