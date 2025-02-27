package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.projectile.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

//TODO 不要对使用者有碰撞
class FireballSkill : Skill(
    SkillConfig(
        id = "fireball",
        types = listOf(SkillType.DESTRUCTION),
        cooldown = 8,
        rarity = SkillRarity.RARE
    )
) {

    private val shootSound = param("shoot_sound", SoundEvents.ENTITY_ENDER_DRAGON_SHOOT).build()
    private val fireballPower = param("fireball_power", 1)
        .enhance("power")
        .value(1.0)
        .maxLevel(2)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val fireballCount = param("fireball_count", 1)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val launchForce = param("launch_force", 1.5)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        user.run {
            val power = fireballPower.get(this)
            val launchCount = fireballCount.get(this)
            val velocityMultiplier = launchForce.get(this)
            val shootSound = shootSound.getOrNull()
            executeAndAddTask(5, launchCount) { spawnFireball(power, velocityMultiplier, shootSound) }
        }
        return UseResult.success()
    }

    private fun ServerPlayerEntity.spawnFireball(
        power: Int,
        velocityMultiplier: Double,
        shootSound: SoundEvent?
    ): Boolean {
        val rotation = rotationVector.normalize().multiply(velocityMultiplier)
        return world.spawnEntity(
            FireballEntity(world, this, rotation.x, rotation.y, rotation.z, power).apply {
                setPosition(x + rotation.x, eyeY, z + rotation.z)
            }.also {
                shootSound?.let(::playSound)
            }
        )
    }
}