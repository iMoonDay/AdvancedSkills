package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class DashSkill : Skill(
    SkillConfig(
        id = "dash",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 2,
        rarity = SkillRarity.UNCOMMON
    )
) {

    private val dashSound = param("dash_sound", ModSounds.DASH.get()).build()
    private val dashForce = param("dash_force", 1.5)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = user.run {
        stopFallFlying()
        val multiplier = dashForce.get(user)
        velocity = rotationVector.normalize().multiply(multiplier)
        updateVelocity()
        spawnParticles(
            ParticleTypes.CLOUD, false, pos, 10,
            0.5, 0.0, 0.5, 0.1
        )
        UseResult.success(sound = dashSound.getOrNull())
    }
}