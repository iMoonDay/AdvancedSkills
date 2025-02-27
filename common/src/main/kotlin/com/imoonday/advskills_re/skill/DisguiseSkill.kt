package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.block.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class DisguiseSkill : Skill(
    SkillConfig(
        id = "disguise",
        types = listOf(SkillType.UTILITY),
        cooldown = 20,
        rarity = SkillRarity.EPIC
    )
), DisguiseTrigger, UseInterruptTrigger, AutoStopTrigger {

    private val disguiseDuration = paramDuration("disguise_duration", 30 * 20, "duration").build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.toggleUsing(user, this)

    override fun getMaxUseTime(player: PlayerEntity): Int = disguiseDuration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    override fun interrupt(player: PlayerEntity) {
        player.stopAndCooldown()
    }

    override fun isDisguising(player: PlayerEntity): Boolean =
        player.isUsing() && getDisguisePos(player) != null

    fun getDisguisePos(player: PlayerEntity): BlockPos? {
        var pos = player.steppingPos
        val world = player.world
        if (world.isAir(pos) || world.getBlockState(pos).block is FluidBlock) {
            pos = pos.offset(Direction.DOWN)
        }
        if (world.isAir(pos) || world.getBlockState(pos).block is FluidBlock) {
            pos = player.blockPos.down(2)
        }
        if (world.isAir(pos) || world.getBlockState(pos).block is FluidBlock) return null
        return pos
    }
}