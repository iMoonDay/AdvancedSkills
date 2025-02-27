package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*

class PrimaryFreezeSkill : Skill(
    SkillConfig(
        id = "primary_freeze",
        types = listOf(SkillType.CONTROL),
        cooldown = 8,
        rarity = SkillRarity.SUPERB
    )
), SpecialStateRenderTrigger {

    private val freezeSound = param("freeze_sound", ModSounds.FIRE.get()).build()
    private val freezeRange = param("freeze_range", 0)
        .min(0)
        .enhance("range")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val count = param("launch_count", 1)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val selfImmune = param("self_immune", false)
        .enhance()
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val range = freezeRange.get(user)
        val count = count.get(user)
        val immune = selfImmune.get(user)
        user.executeAndAddTask(5, count) { user.spawnEnergyBall(range, immune) }
        return UseResult.success()
    }

    private fun ServerPlayerEntity.spawnEnergyBall(extraRange: Int, ignoreSelf: Boolean): Boolean {
        val rotation = rotationVector.normalize().multiply(1.5)
        return world.spawnEntity(
            FreezeEnergyBallEntity(
                this,
                rotationVector.x,
                rotationVector.y,
                rotationVector.z,
                world
            ).apply {
                setPosition(x + rotation.x, eyeY, z + rotation.z)
                range += extraRange
                if (ignoreSelf) {
                    ignoreOwner = true
                }
            }
        ).also {
            if (it) {
                freezeSound.playSoundAt(world, blockPos)
            }
        }
    }

    override fun isInSpecialState(player: PlayerEntity): Boolean = player.isForceFrozen
}