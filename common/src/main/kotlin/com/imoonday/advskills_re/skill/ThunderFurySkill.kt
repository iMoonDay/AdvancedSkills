package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.api.*
import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.server.network.*
import net.minecraft.util.hit.*
import net.minecraft.util.math.*

class ThunderFurySkill : Skill(
    SkillConfig(
        id = "thunder_fury",
        types = listOf(SkillType.ATTACK),
        cooldown = 15,
        rarity = SkillRarity.EPIC
    )
) {

    private val lightningImmune = param("lightning_immune", false)
        .enhance()
        .build()
    private val maxDistance = param("max_distance", 512.0).build()
    private val lightningCount = param("lightning_count", 1)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        val maxDistance = maxDistance.get(user)
        val result = user.raycastBlock(maxDistance)
        if (result.type != HitResult.Type.BLOCK) return UseResult.fail(failedMessage)

        val lightningCount = lightningCount.get(user)
        val immuneToLightning = lightningImmune.get(user)
        user.executeAndAddTask(5, lightningCount) { summonLightning(user, result.pos, immuneToLightning) }

        return UseResult.success()
    }

    private fun summonLightning(user: ServerPlayerEntity, pos: Vec3d, immuneToLightning: Boolean) =
        EntityType.LIGHTNING_BOLT.create(user.world)?.let {
            (it as DamageFilter).setNoDamagePredicate { it is ItemEntity || immuneToLightning && it == user }
            user.world.spawnEntity(it.apply {
                refreshPositionAfterTeleport(pos)
            })
        } ?: false
}