package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class LightLandingSkill : Skill(
    SkillConfig(
        id = "light_landing",
        types = listOf(SkillType.DEFENSE, SkillType.UTILITY, SkillType.ENHANCEMENT),
        cooldown = 30,
        rarity = SkillRarity.SUPERB,
    )
), FallTrigger, AutoStopTrigger {

    private val landingSound = param("landing_sound", SoundEvents.BLOCK_WOOL_FALL).build()
    private val finishSound = param("finish_sound", SoundEvents.ITEM_SHIELD_BREAK).build()
    private val duration = paramDuration("duration", 60 * 20).build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this)

    override fun getMaxUseTime(player: PlayerEntity): Int = duration.get(player)

    override fun onFall(amount: Int, player: ServerPlayerEntity, fallDistance: Float, damageMultiplier: Float): Int {
        if (!player.isUsing() || amount <= 0) return amount

        landingSound.playSoundAt(player.world, player.blockPos)
        player.serverWorld.spawnParticles(ParticleTypes.CLOUD, player.x, player.y, player.z, 10, 0.5, 0.0, 0.5, 0.1)
        return 0
    }

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
        finishSound.playSoundToClient(player)
    }
}