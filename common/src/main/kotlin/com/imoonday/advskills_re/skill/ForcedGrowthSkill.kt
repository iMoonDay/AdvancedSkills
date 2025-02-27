package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.block.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.server.world.*
import net.minecraft.util.math.*
import net.minecraft.util.math.random.*

class ForcedGrowthSkill : Skill(
    SkillConfig(
        id = "forced_growth",
        types = listOf(SkillType.UTILITY),
        cooldown = 30,
        rarity = SkillRarity.RARE
    )
) {

    private val growthRange = param("growth_range", 5.0)
        .min(0.0)
        .enhance("range")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val growthTimes = param("growth_times", 1)
        .min(0)
        .enhance("times")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val growthChance = param("growth_chance", 0.5f)
        .range(0.0f, 1.0f)
        .enhance("chance")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val world = user.serverWorld
        val range = growthRange.get(user)
        val times = growthTimes.get(user)
        val chance = growthChance.get(user)
        val random = user.random
        val result = user.boundingBox.expand(range)
            .blockPosSet
            .asSequence()
            .mapNotNull {
                val state = world.getBlockState(it)
                if (state.block is CropBlock) it to state else null
            }.count {
                tryGrow(world, it.first, it.second, times, chance, random).also { result ->
                    if (result) {
                        user.spawnParticles(
                            ParticleTypes.COMPOSTER, false, it.first.toCenterPos(),
                            5, 0.0, 0.5, 0.0, 0.1
                        )
                    }
                }
            }
        return UseResult.success(if (result > 0) message("success", result) else failedMessage)
    }

    private fun tryGrow(
        world: ServerWorld,
        pos: BlockPos,
        state: BlockState,
        times: Int,
        chance: Float,
        random: Random
    ): Boolean {
        val block = state.block
        if (block !is CropBlock || !block.isFertilizable(world, pos, state, world.isClient)) return false
        if (!block.canGrow(world, world.random, pos, state)) return false

        var grow = false
        for (i in 0 until times) {
            if (random.nextFloat() > chance) continue

            block.grow(world, world.random, pos, state)
            grow = true
        }

        return grow
    }
}