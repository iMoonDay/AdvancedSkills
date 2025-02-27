package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.UseResult
import net.minecraft.server.network.*
import net.minecraft.sound.*
import kotlin.math.*

class UndeadSummoningSkill : Skill(
    SkillConfig(
        id = "undead_summoning",
        types = listOf(SkillType.SUMMON),
        cooldown = 30,
        rarity = SkillRarity.EPIC
    )
) {

    private val summonSound = param("summon_sound", SoundEvents.ENTITY_WITHER_SPAWN).build()
    private val totalCount = param("total_count", 5)
        .min(0)
        .enhance("count")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val totalCount = totalCount.get(user)
        val maxSkeletonCount = floor(totalCount / 2.0).toInt()
        val skeletonCount = (1..maxSkeletonCount).random()

        repeat(skeletonCount) {
            user.world.spawnEntity(ServantSkeletonEntity(user.world, user))
        }
        repeat(min(totalCount - skeletonCount, maxSkeletonCount)) {
            user.world.spawnEntity(ServantWitherSkeletonEntity(user.world, user))
        }

        return UseResult.success(sound = summonSound.getOrNull())
    }
}