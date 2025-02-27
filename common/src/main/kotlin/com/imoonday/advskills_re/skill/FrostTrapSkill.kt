package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.block.entity.*
import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.block.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class FrostTrapSkill : Skill(
    SkillConfig(
        id = "frost_trap",
        types = listOf(SkillType.CONTROL),
        cooldown = 8,
        rarity = SkillRarity.EPIC
    )
) {

    private val trapRange = param("trap_range", 0)
        .min(0)
        .enhance("range")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .maxLevel(3)
        .descArg(ArgFormatter.INT)
        .build()
    private val trapCount = param("trap_count", 1)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val freezeDuration = paramDuration("freeze_duration", 10, "duration").build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val world = user.world
        val pos = user.blockPos
        val range = trapRange.get(user)
        val times = trapCount.get(user)
        var success = false
        val trapBlock = ModBlocks.FROST_TRAP.get()
        val defaultState = trapBlock.defaultState
        val duration = freezeDuration.get(user)
        val uuid = user.uuid

        BlockPos.iterateOutwards(pos, range, 0, range).forEach {
            val wasTrap = world.getBlockEntity(it) is FrostTrapBlockEntity
            for (i in 0 until times) {
                val state = world.getBlockState(it)
                val canPlace = (state.isAir || state.isOf(trapBlock)) && trapBlock.canPlaceAt(state, world, it)
                if (!canPlace) return@forEach

                val layers =
                    if (state.contains(SnowBlock.LAYERS)) (state.get(SnowBlock.LAYERS) + 1).coerceAtMost(8) else 1
                val newState = defaultState.with(SnowBlock.LAYERS, layers)

                world.setBlockState(it, newState)
            }

            val blockEntity = world.getBlockEntity(it)
            if (blockEntity is FrostTrapBlockEntity) {
                blockEntity.placer = uuid
                if (!wasTrap) {
                    blockEntity.duration = duration
                }
                blockEntity.markDirty()
                success = true
            }
        }
        return if (success) UseResult.success() else UseResult.fail(failedMessage)
    }
}