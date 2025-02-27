package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.effect.*
import net.minecraft.server.network.*

class DuplicationSkill : Skill(
    SkillConfig(
        id = "duplication",
        types = listOf(SkillType.SUMMON),
        cooldown = 30,
        rarity = SkillRarity.SUPERB
    )
), SendPlayerVelocityTrigger {

    private val cloneInterval = param("clone_interval", 10)
        .min(0)
        .build()
    private val cloneMoveTime = param("clone_move_time", 3 * 20).build()
    private val invisibleDuration = paramDuration("invisible_duration", 3 * 20, "duration").build()
    private val cloneCount = param("clone_count", 1)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val attackHostiles = param("attack_hostiles", false)
        .enhance("attack")
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val interval = cloneInterval.get(user)
        val amount = cloneCount.get(user)
        val time = cloneMoveTime.get(user)
        val attackHostiles = attackHostiles.get(user)
        user.executeAndAddTask(interval, amount) { summonClones(user, time, attackHostiles) }
        val duration = invisibleDuration.get(user)
        user.addStatusEffect(StatusEffectInstance(StatusEffects.INVISIBILITY, duration, 0, true, false, true))
        return UseResult.success()
    }

    private fun summonClones(user: ServerPlayerEntity, moveTime: Int, attackHostiles: Boolean): Boolean =
        user.world.spawnEntity(ClonePlayerEntity(user.world, user, attackHostiles).apply {
            moveVelocity = user.horizontalRotationVector * (user.velocity.length() * 2.0).coerceAtMost(1.0)
            this.moveTime = moveTime
            if (user.velocity.y > 0) {
                jumpControl.setActive()
                setJumping(true)
            }
        })
}