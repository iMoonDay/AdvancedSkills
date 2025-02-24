package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*
import com.imoonday.advskills_re.util.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class DoubleJumpSkill : Skill(
    SkillSettings(
        id = "double_jump",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 3,
        rarity = SkillRarity.UNCOMMON
    ).withDisabled(true)
) {

    override fun initSettings(settings: SkillSettings) {
        super.initSettings(settings)
        settings.addParameter(
            name = PARAM_JUMP_FORCE,
            baseValue = DEFAULT_JUMP_FORCE,
            enhancementId = ENHANCEMENT_FORCE,
            value = 0.1,
            operation = EnhancementOperation.MULTIPLY_TOTAL,
            maxLevel = 5,
            descArg = ArgFormatter.INT_PERCENT
        )
    }

    override fun use(user: ServerPlayerEntity): UseResult {
        user.run {
            stopFallFlying()
            fallDistance = 0.0f
            jump()
            val power = getDoubleParam(PARAM_JUMP_FORCE, user, DEFAULT_JUMP_FORCE)
            velocity = velocity.multiply(1.0, power, 1.0)
            updateVelocity()
            user.spawnParticles(ParticleTypes.CLOUD, false, pos, 10, 0.5, 0.0, 0.5, 0.1)
        }
        return UseResult.success()
    }

    companion object {

        // Default Values
        private const val DEFAULT_JUMP_FORCE = 1.35

        // Parameter Names
        private const val PARAM_JUMP_FORCE = "jump_force"  // 跳跃力度

        // Enhancement IDs
        private const val ENHANCEMENT_FORCE = "force"  // 对应跳跃力度
    }
}