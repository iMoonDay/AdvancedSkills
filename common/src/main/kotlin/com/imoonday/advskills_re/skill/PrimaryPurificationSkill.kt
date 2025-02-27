package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.effect.*
import net.minecraft.network.packet.s2c.play.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.text.*
import kotlin.math.*

class PrimaryPurificationSkill : Skill(
    SkillConfig(
        id = "primary_purification",
        types = listOf(SkillType.RESTORATION),
        cooldown = 30,
        rarity = SkillRarity.SUPERB
    )
) {

    private val purifySound = param("purify_sound", ModSounds.PURIFY.get()).build()
    private val purifyDuration = paramDuration("purify_duration", 15 * 20, "duration").build()

    override fun use(user: ServerPlayerEntity): UseResult = user.statusEffects
        .filter { it.effectType.category == StatusEffectCategory.HARMFUL }
        .randomOrNull()
        ?.let { effect ->
            val originalDuration = effect.duration
            val maxDuration = purifyDuration.get(user).toDouble()
            effect.setDuration(effect.mapDuration { (it - min(it * 0.2, maxDuration)).toInt() })
            user.sendPacket(EntityStatusEffectS2CPacket(user.id, effect))

            val reducedSeconds = (originalDuration - effect.duration) / 20.0
            user.spawnParticles(
                ParticleTypes.GLOW,
                false, user.centerPos, (reducedSeconds.toInt() * 10).coerceAtLeast(1),
                0.5, 0.5, 0.5, 0.1
            )
            return UseResult.success(
                message(
                    "success",
                    Text.translatable(effect.translationKey),
                    reducedSeconds
                ),
                purifySound.getOrNull()
            )
        } ?: UseResult.fail(failedMessage)
}