package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class ExtremeEvasionSkill : Skill(
    SkillConfig(
        id = "extreme_evasion",
        types = listOf(SkillType.MOVEMENT),
        cooldown = 10,
        rarity = SkillRarity.EPIC
    )
), AutoStopTrigger, DamageTrigger, SendPlayerVelocityTrigger {

    private val evasionSound = param("evasion_sound", ModSounds.DASH).build()
    private val evasionDuration = paramDuration("evasion_duration", 10, "duration").build()
    private val evasionForce = param("evasion_force", 2.0)
        .enhance("force")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult =
        UseResult.startUsing(user, this,
            sound = { if (it) evasionSound.getOrNull() else null }
        ) {
            user.run {
                stopFallFlying()
                val multiplier = evasionForce.get(user)
                velocity = (if (velocity.x == 0.0 && velocity.z == 0.0) rotationVector else velocity)
                    .normalize()
                    .multiply(multiplier, 0.0, multiplier)
                updateVelocity()

                serverWorld.spawnParticles(
                    ParticleTypes.CLOUD,
                    x, y, z, 10,
                    -velocity.x, 0.0, -velocity.z, 0.0
                )
            }
        }

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?,
    ): Boolean = player.isUsing()

    override fun getMaxUseTime(player: PlayerEntity): Int = evasionDuration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }
}