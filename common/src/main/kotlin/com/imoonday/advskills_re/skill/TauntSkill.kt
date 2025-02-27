package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*

class TauntSkill : Skill(
    SkillConfig(
        id = "taunt",
        types = listOf(SkillType.UTILITY, SkillType.DEFENSE),
        cooldown = 30,
        rarity = SkillRarity.UNCOMMON
    )
), DamageTrigger, AutoStopTrigger, UsingRenderTrigger, TauntTrigger {

    private val tauntDuration = paramDuration("taunt_duration", 15 * 20, "duration").build()
    private val damageReduction = param("damage_reduction", 0.25f)
        .max(1.0f)
        .enhance("reduction")
        .value(0.05)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this)

    override fun onDamaged(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: LivingEntity?,
    ): Float = if (!player.isUsing()) amount
    else amount * (1f - damageReduction.get(player))

    override fun onUnequipped(player: ServerPlayerEntity, slot: SkillSlot): Boolean = !player.isUsing()

    override fun getMaxUseTime(player: PlayerEntity): Int = tauntDuration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }
}