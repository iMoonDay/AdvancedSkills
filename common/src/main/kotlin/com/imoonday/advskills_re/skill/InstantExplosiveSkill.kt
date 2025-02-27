package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class InstantExplosiveSkill : Skill(
    SkillConfig(
        id = "instant_explosive",
        types = listOf(SkillType.DESTRUCTION),
        cooldown = 20,
        rarity = SkillRarity.EPIC
    )
), SendPlayerVelocityTrigger {

    private val launchSound = param("launch_sound", ModSounds.FIRE.get()).build()
    private val tntCount = param("tnt_count", 1)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        user.run {
            val launchCount = tntCount.get(this)
            val sound = launchSound.getOrNull()
            executeAndAddTask(5, launchCount) { spawnTnt(sound) }
        }
        return UseResult.success()
    }

    private fun ServerPlayerEntity.spawnTnt(sound: SoundEvent?): Boolean {
        val rotation = velocity.add(rotationVector.normalize().multiply(1.5))
        return world.spawnEntity(UnstableTntEntity(world, x + rotation.x, eyeY, z + rotation.z, this, rotation)).also {
            if (it && sound != null) {
                playSound(sound)
            }
        }
    }
}