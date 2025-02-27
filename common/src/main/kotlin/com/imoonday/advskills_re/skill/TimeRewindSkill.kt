package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.registry.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class TimeRewindSkill : LongPressSkill(
    SkillConfig(
        id = "time_rewind",
        types = listOf(SkillType.RESTORATION, SkillType.MOVEMENT),
        cooldown = 60,
        rarity = SkillRarity.MYTHIC
    )
), UsingRenderTrigger, DeathTrigger {

    private val rewindSound = param("rewind_sound", SoundEvents.ENTITY_FOX_TELEPORT).build()
    private val healSound = param("heal_sound", ModSounds.HEAL.get()).build()
    private val rewindDuration = paramDuration("rewind_duration", 5 * 20, "duration").build()

    override fun onPress(player: ServerPlayerEntity): UseResult {
        player.startUsing {
            NbtUtils.writeEntityPositionToTag(player.pos, it)
            it.putString(NBT_DIMENSION, player.world.registryKey.value.toString())
            it.putFloat(NBT_HEALTH_RATIO, player.health / player.maxHealth)
        }
        return getChargingResult()
    }

    override fun onRelease(player: ServerPlayerEntity, pressedTime: Int): UseResult {
        val data = player.getActiveData()
        NbtUtils.readEntityPositionFromTag(data)?.let {
            data.getString(NBT_DIMENSION).toIdentifier()?.let { id ->
                player.server.getWorld(RegistryKey.of(RegistryKeys.WORLD, id))?.let { world ->
                    rewindSound.playSoundAt(world, player.blockPos, player)
                    rewindSound.playSoundToClient(player)
                    player.teleport(world, it.x, it.y, it.z, emptySet(), player.yaw, player.pitch)
                    rewindSound.playSoundAt(world, player.blockPos, player)
                }
            }
        }
        if (data.contains(NBT_HEALTH_RATIO)) {
            player.health = data.getFloat(NBT_HEALTH_RATIO) * player.maxHealth
            healSound.playSoundFromEntity(player)
        }
        player.fallDistance = 0f
        player.stopUsing()
        return UseResult.success()
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = rewindDuration.get(player)

    override fun allowDeath(player: ServerPlayerEntity, source: DamageSource, amount: Float): Boolean =
        if (player.isUsing()) {
            onRelease(player, player.getUsedTime())
            false
        } else true

    companion object {

        private const val NBT_DIMENSION = "Dimension"
        private const val NBT_HEALTH_RATIO = "HealthRatio"
    }
}