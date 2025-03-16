package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.block.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.particle.*
import net.minecraft.server.network.*

class AbsoluteDomainSkill : Skill(
    SkillConfig(
        id = "absolute_domain",
        types = listOf(SkillType.DESTRUCTION),
        cooldown = 15,
        rarity = SkillRarity.RARE
    )
), AutoStopTrigger {

    private val minHardness = param("minimum_hardness", 0f).build()
    private val maxHardness = param("maximum_hardness", Blocks.OBSIDIAN.hardness).build()
    private val abovePlayer = param("only_above_player", true).build()
    private val duration = paramDuration("duration", 3 * 20).build()
    private val breakRange = param("break_range", 1.0)
        .enhance("range")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .maxLevel(3)
        .descArg(ArgFormatter.FLOAT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this, NbtCompound().apply {
        putDouble(NBT_RANGE, breakRange.get(user))
        putFloat(NBT_MIN_HARDNESS, minHardness.get(user))
        putFloat(NBT_MAX_HARDNESS, maxHardness.get(user))
        putBoolean(NBT_ABOVE_PLAYER_Y, abovePlayer.get(user))
    })

    override fun getMaxUseTime(player: PlayerEntity): Int = duration.get(player)

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        super.serverTick(player, usedTime)
        if (!player.isUsing()) return

        val world = player.world
        val data = player.getActiveData()
        val range = data.getDouble(NBT_RANGE)
        val hardnessRange = data.getFloat(NBT_MIN_HARDNESS)..<data.getFloat(NBT_MAX_HARDNESS)
        val abovePlayerY = data.getBoolean(NBT_ABOVE_PLAYER_Y)

        player.boundingBox.expand(range).blockPosSequence.filter {
            val hardness = world.getBlockState(it).getHardness(world, it)
            hardness in hardnessRange && (!abovePlayerY || it.y >= player.blockY)
        }.forEach {
            val hardness = world.getBlockState(it).getHardness(world, it).toInt()
            if (world.breakBlock(it, true, player)) {
                val centerPos = it.toCenterPos()
                player.spawnParticles(ParticleTypes.SMOKE, false, centerPos, hardness, 0.5, 0.5, 0.5, 0.1)
            }
        }
    }

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    companion object {

        private const val NBT_RANGE = "Range"
        private const val NBT_MIN_HARDNESS = "MinHardness"
        private const val NBT_MAX_HARDNESS = "MaxHardness"
        private const val NBT_ABOVE_PLAYER_Y = "AbovePlayerY"
    }
}