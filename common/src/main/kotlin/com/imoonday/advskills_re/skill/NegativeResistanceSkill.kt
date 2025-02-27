package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class NegativeResistanceSkill : Skill(
    SkillConfig(
        id = "negative_resistance",
        types = listOf(SkillType.ENHANCEMENT),
        cooldown = 30,
        rarity = SkillRarity.SUPERB
    )
), AutoStopTrigger, StatusEffectTrigger, UsingRenderTrigger {

    private val resistanceDuration = paramDuration("resistance_duration", 5 * 20, "duration")
        .genericText()
        .build()
    private val resistanceCount = param("resistance_count", 1)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this, NbtCompound().apply {
        putInt(NBT_REMAINING_EFFECTS, resistanceCount.get(user))
    })

    override fun cannotHaveStatusEffect(player: PlayerEntity, effect: StatusEffectInstance): Boolean =
        if (player.isUsing() && !effect.effectType.isBeneficial) {
            (player as? ServerPlayerEntity)?.let {
                it.playSound(ModSounds.PURIFY.get())
                it.spawnParticles(
                    ParticleTypes.GLOW_SQUID_INK,
                    false, it.centerPos, 10,
                    0.5, 0.5, 0.5, 0.1
                )

                val data = it.getActiveData()
                val remaining = data.getInt(NBT_REMAINING_EFFECTS)
                if (remaining <= 0) {
                    it.stopAndCooldown()
                } else {
                    data.putInt(NBT_REMAINING_EFFECTS, remaining - 1)
                }
            }
            true
        } else false

    override fun getMaxUseTime(player: PlayerEntity): Int = resistanceDuration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    companion object {

        private const val NBT_REMAINING_EFFECTS = "RemainingEffects"
    }
}