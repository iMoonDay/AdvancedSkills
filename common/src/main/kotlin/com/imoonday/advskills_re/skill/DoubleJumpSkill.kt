package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class DoubleJumpSkill : Skill(
    SkillConfig(
        id = "double_jump",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 3,
        rarity = SkillRarity.UNCOMMON
    ).withDisabled(true)
) {

    private val jumpForce = param("jump_force", 1.35)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        user.run {
            stopFallFlying()
            fallDistance = 0.0f
            jump()
            val power = jumpForce.get(this)
            velocity = velocity.multiply(1.0, power, 1.0)
            updateVelocity()
            spawnParticles(ParticleTypes.CLOUD, false, pos, 10, 0.5, 0.0, 0.5, 0.1)
        }
        return UseResult.success()
    }
}