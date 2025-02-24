package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class AbsoluteDefenseSkill : Skill(
    SkillSettings(
        id = "absolute_defense",
        types = listOf(SkillType.DEFENSE),
        cooldown = 30,
        rarity = SkillRarity.SUPERB
    )
), DamageTrigger, AutoStopTrigger, UsingRenderTrigger {

    private val blockSound = param("block_sound", SoundEvents.ITEM_SHIELD_BLOCK).build()
    private val breakSound = param("break_sound", SoundEvents.ITEM_SHIELD_BREAK).build()
    private val duration = paramDuration("duration", 30 * 20).build()
    private val count = enhancement("count", EnhancementOperation.ADDITION)
        .value(1.0)
        .maxLevel(4)
        .descArg(ArgFormatter.INT)
        .build()
    private val defenseCount = param("defense_count", 1)
        .enhance(count)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this, NbtCompound().apply {
        putInt(NBT_REMAINING_COUNT, defenseCount.get(user))
    })

    override fun getMaxUseTime(player: PlayerEntity): Int = duration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?,
    ): Boolean {
        if (!player.isUsing() || amount <= 0) return false

        val data = player.getActiveData()
        val newRemaining = data.getInt(NBT_REMAINING_COUNT) - 1
        data.putInt(NBT_REMAINING_COUNT, newRemaining)

        if (newRemaining <= 0) {
            if (player.hasEnhancement(count)) {
                breakSound.playSoundFromEntity(null, player)
            } else {
                blockSound.playSoundFromEntity(null, player)
            }
            player.stopAndCooldown()
        } else {
            blockSound.playSoundFromEntity(null, player)
        }

        return true
    }

    companion object {

        private const val NBT_REMAINING_COUNT = "RemainingCount"
    }
}