package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.block.*
import com.imoonday.advskills_re.block.entity.*
import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.UseResult
import net.minecraft.fluid.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class InvisibleTrapSkill : Skill(
    SkillConfig(
        id = "invisible_trap",
        types = listOf(SkillType.ATTACK),
        cooldown = 8,
        rarity = SkillRarity.UNCOMMON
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
    private val trapDamage = param("trap_damage", 2.0f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val world = user.world
        val pos = user.blockPos
        val range = trapRange.get(user)
        val times = trapCount.get(user)
        val trapBlock = ModBlocks.INVISIBLE_TRAP.get()
        val defaultState = trapBlock.defaultState
        val damage = trapDamage.get(user)
        val uuid = user.uuid

        var success = false
        BlockPos.iterateOutwards(pos, range, 0, range).forEach {
            val wasTrap = world.getBlockEntity(it) is InvisibleTrapBlockEntity
            for (i in 0 until times) {
                val state = world.getBlockState(it)
                val canPlace = (state.isAir || state.isOf(trapBlock)) && trapBlock.canPlaceAt(state, world, it)
                if (!canPlace) return@forEach

                val hasFluid = world.getFluidState(it).fluid == Fluids.WATER
                val newState = defaultState.with(InvisibleTrapBlock.WATERLOGGED, hasFluid)

                world.setBlockState(it, newState)
            }

            val blockEntity = world.getBlockEntity(it)
            if (blockEntity is InvisibleTrapBlockEntity) {
                blockEntity.placer = uuid
                if (!wasTrap) {
                    blockEntity.damage = damage
                }
                blockEntity.markDirty()
                success = true
            }
        }

        return UseResult.of(success, failMessage = failedMessage)
    }
}