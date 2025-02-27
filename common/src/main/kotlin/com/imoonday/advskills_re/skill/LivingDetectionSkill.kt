package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*

class LivingDetectionSkill : Skill(
    SkillConfig(
        id = "living_detection",
        types = listOf(SkillType.UTILITY),
        cooldown = 20,
        rarity = SkillRarity.SUPERB
    )
), AutoStopTrigger, GlowingTrigger {

    private val detectionDuration = paramDuration("detection_duration", 5 * 20, "duration").build()
    private val detectionRange = param("detection_range", 50.0)
        .min(0.0)
        .enhance("range")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this)

    override fun isGlowing(entity: Entity, clientPlayer: PlayerEntity): Boolean {
        val range = detectionRange.get(clientPlayer)
        return clientPlayer.isUsing()
            && entity != clientPlayer
            && entity.isLiving
            && entity.isAlive
            && clientPlayer.distanceTo(entity) <= range
            && (entity.x != entity.prevX
            || entity.y != entity.prevY
            || entity.z != entity.prevZ)
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = detectionDuration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }
}