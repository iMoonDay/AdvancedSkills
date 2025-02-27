package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class HorizontalDashSkill : Skill(
    SkillConfig(
        id = "horizontal_dash",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 1,
        rarity = SkillRarity.COMMON
    )
) {

    private val dashSound = param("dash_sound", ModSounds.DASH.get()).build()
    private val dashForce = param("dash_force", 1.5)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        user.run {
            stopFallFlying()
            val dashForce = dashForce.get(user)
            velocity = horizontalRotationVector.normalize().multiply(dashForce).withAxis(Direction.Axis.Y, velocity.y)
            updateVelocity()
            spawnParticles(ParticleTypes.CLOUD, false, pos, 10, 0.5, 0.0, 0.5, 0.1)
        }
        return UseResult.success(sound = dashSound.getOrNull())
    }
}