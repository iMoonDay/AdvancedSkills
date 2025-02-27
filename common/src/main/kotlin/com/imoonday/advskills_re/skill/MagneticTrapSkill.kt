package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.UseResult
import net.minecraft.server.network.*

class MagneticTrapSkill : Skill(
    SkillConfig(
        id = "magnetic_trap",
        types = listOf(SkillType.SUMMON, SkillType.CONTROL),
        cooldown = 8,
        rarity = SkillRarity.SUPERB
    )
) {

    private val range = param("attraction_range_multiplier", 1.0f)
        .min(0.0f)
        .enhance("range")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val duration = param("additional_trap_duration", 0)
        .min(0)
        .enhance("duration")
        .value(20 * 60.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        user.world.spawnEntity(MagnetEntity(user.world, user.pos, user).apply {
            radius *= range.get(user)
            maxAge += duration.get(user)
        })
        return UseResult.success()
    }
}