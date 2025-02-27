package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class DamageAbsorptionSkill : Skill(
    SkillConfig(
        id = "damage_absorption",
        types = listOf(SkillType.DEFENSE, SkillType.RESTORATION),
        cooldown = 60,
        rarity = SkillRarity.LEGENDARY
    )
), DamageTrigger, AutoStopTrigger, UsingRenderTrigger {

    private val absorbSound = param("absorb_sound", SoundEvents.ITEM_SHIELD_BLOCK).build()
    private val breakSound = param("break_sound", SoundEvents.ITEM_SHIELD_BREAK).build()
    private val duration = paramDuration("duration", 30 * 20).build()
    private val absorbCount = param("absorb_count", 1)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .maxLevel(4)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this, NbtCompound().apply {
        putInt(NBT_REMAINING_COUNT, absorbCount.get(user))
    })

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?,
    ): Boolean {
        if (!player.isUsing() || amount <= 0) return false
        player.heal(amount)

        val data = player.getActiveData()
        val newRemaining = data.getInt(NBT_REMAINING_COUNT) - 1
        data.putInt(NBT_REMAINING_COUNT, newRemaining)

        if (newRemaining <= 0) {
            if (absorbCount.isEnhanced(player)) {
                breakSound.playSoundFromEntity(player)
            } else {
                absorbSound.playSoundFromEntity(player)
            }
            player.stopAndCooldown()
        } else {
            absorbSound.playSoundFromEntity(player)
        }

        return true
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = duration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    companion object {

        private const val NBT_REMAINING_COUNT = "RemainingCount"
    }
}