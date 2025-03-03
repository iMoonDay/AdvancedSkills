package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class WitheringTouchSkill : Skill(
    SkillConfig(
        id = "withering_touch",
        types = listOf(SkillType.ENHANCEMENT),
        cooldown = 20,
        rarity = SkillRarity.EPIC
    )
), UsingProgressTrigger, PostAttackTrigger, DangerTrigger, UnequipTrigger {

    private val maxWitherDuration = param("max_wither_duration", 20 * 9)
        .min(0)
        .build()
    private val touchSound = param("touch_sound", SoundEvents.ENTITY_WITHER_SKELETON_HURT).build()
    private val maxTouchCount = param("max_touch_count", 3)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val witherDuration = param("wither_duration", 3 * 20)
        .min(0)
        .enhance("duration")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val witherLevel = param("wither_level", 0)
        .min(0)
        .enhance("level")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this)

    override fun postAttack(source: DamageSource, player: ServerPlayerEntity, target: LivingEntity) {
        super.postAttack(source, player, target)
        if (!player.isUsing() || source.isIndirect) return

        val baseDuration = witherDuration.get(player)
        val maxDuration = maxWitherDuration.get(player)
        val baseLevel = witherLevel.get(player)
        val (duration, level) = target.getStatusEffect(StatusEffects.WITHER)
            ?.let { (it.duration + baseDuration).coerceAtMost(maxDuration) to it.amplifier + baseLevel }
            ?: (baseDuration to baseLevel)
        target.addStatusEffect(StatusEffectInstance(StatusEffects.WITHER, duration, level))
        touchSound.playSoundFromEntity(target)

        val data = player.getActiveData()
        data.putInt(NBT_TOUCH_COUNT, data.getInt(NBT_TOUCH_COUNT) + 1)
        if (data.getInt(NBT_TOUCH_COUNT) >= maxTouchCount.get(player)) {
            player.stopAndCooldown()
        } else {
            player.syncData()
        }
    }

    override fun getProgress(player: PlayerEntity): Double =
        1 - player.getActiveData().getInt(NBT_TOUCH_COUNT) / maxTouchCount.get(player).toDouble()

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) {
        super.postUnequipped(player, slot)
        if (player.isUsing()) {
            player.startCooling()
        }
    }

    companion object {

        private const val NBT_TOUCH_COUNT = "TouchCount"
    }
}