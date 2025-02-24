package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class ArmorShattererSkill : Skill(
    SkillSettings(
        id = "armor_shatterer",
        types = listOf(SkillType.ATTACK),
        cooldown = 15,
        rarity = SkillRarity.EPIC
    )
), SpecialStateRenderTrigger {

    private val selfImmune = enhancement("immune_effect").build()
    private val launchSound = param("launch_sound", ModSounds.FIRE.get()).build()
    private val projectileCount = param("projectile_count", 1)
        .enhance("count", EnhancementOperation.ADDITION)
        .value(1.0)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        user.run {
            val count = projectileCount.get(this)
            val ignoreSelf = hasEnhancement(selfImmune)
            val sound = launchSound.getOrNull()
            user.executeAndAddTask(5, count) { spawnEnergyBall(ignoreSelf, sound) }
        }
        return UseResult.success()
    }

    private fun ServerPlayerEntity.spawnEnergyBall(ignoreSelf: Boolean, sound: SoundEvent?): Boolean {
        val rotation = rotationVector.normalize().multiply(1.5)
        return world.spawnEntity(
            VulnerableEnergyBallEntity(
                this,
                rotationVector.x,
                rotationVector.y,
                rotationVector.z,
                world
            ).apply {
                setPosition(x + rotation.x, eyeY, z + rotation.z)
                if (ignoreSelf) {
                    ignoreOwner = true
                }
            }
        ).also {
            if (it && sound != null) {
                playSound(sound)
            }
        }
    }

    override fun isInSpecialState(player: PlayerEntity): Boolean = player.isVulnerable
}