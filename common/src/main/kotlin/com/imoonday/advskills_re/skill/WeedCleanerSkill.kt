package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.*
import net.minecraft.block.Blocks.*
import net.minecraft.entity.*
import net.minecraft.registry.*
import net.minecraft.server.network.*
import net.minecraft.util.math.*

class WeedCleanerSkill : Skill(
    SkillConfig(
        id = "weed_cleaner",
        types = listOf(SkillType.UTILITY),
        cooldown = 10,
        rarity = SkillRarity.COMMON
    )
) {

    private val weedBlocks = param("weed_blocks", WEED_BLOCKS).build()
    private val cleanRange = param("clean_range", 25.0)
        .min(0.0)
        .enhance("range")
        .value(5.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val world = user.world
        val userPos = user.pos
        val cleanRange = cleanRange.get(user)
        val weedBlocks = weedBlocks.get()
        user.boundingBox.expand(cleanRange).blockPosSequence.forEach { pos ->
            val state = world.getBlockState(pos)
            val id = Registries.BLOCK.getId(state.block).toString()
            if (weedBlocks.contains(id)) {
                if (world.breakBlock(pos, true, user)) {
                    world.getEntitiesByClass(ItemEntity::class.java, Box(pos).expand(1.0)) { it.age == 0 }
                        .forEach {
                            it.resetPickupDelay()
                            it.setPosition(userPos)
                        }
                }
            }
        }
        return UseResult.success()
    }

    companion object {

        @JvmStatic
        val WEED_BLOCKS = listOf(
            GRASS,
            TALL_GRASS,
            FERN,
            LARGE_FERN,
            SEAGRASS,
            TALL_SEAGRASS,
            DEAD_BUSH,
            VINE,
            CRIMSON_ROOTS,
            WARPED_ROOTS,
            NETHER_SPROUTS,
            WEEPING_VINES,
            TWISTING_VINES
        ).map { Registries.BLOCK.getId(it).toString() }
    }
}