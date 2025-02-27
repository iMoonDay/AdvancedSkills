package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.effect.*
import net.minecraft.entity.player.*
import net.minecraft.item.*
import net.minecraft.server.network.*

class DisarmSkill : Skill(
    SkillConfig(
        id = "disarm",
        types = listOf(SkillType.ENHANCEMENT),
        cooldown = 15,
        rarity = SkillRarity.SUPERB
    )
), PostAttackTrigger, PersistentTrigger, DeathTrigger {

    private val disarmSound = param("disarm_sound", ModSounds.DISARM.get()).build()
    private val successChance = param("success_chance", 0.45f)
        .range(0.0f, 1.0f)
        .enhance("success_chance")
        .value(0.05)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val disarmDuration = paramDuration("disarm_duration", 5 * 20, "duration").build()
    private val dropChance = param("drop_chance", 0.01f)
        .range(0.0f, 1.0f)
        .enhance("drop_chance")
        .value(0.01)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this)

    override fun postAttack(source: DamageSource, player: ServerPlayerEntity, target: LivingEntity) {
        super.postAttack(source, player, target)
        if (!player.isUsing()) return

        val random = player.random

        val probability = successChance.get(player)
        if (random.nextFloat() < probability) {
            val duration = disarmDuration.get(player)
            target.addStatusEffect(StatusEffectInstance(ModEffects.DISARM.get(), duration))

            player.sendMessage(translate("skill.disarm.success"), true)
            disarmSound.playSoundFromEntity(target)
            (target as? PlayerEntity)?.sendMessage(translate("skill.disarm.disarmed"), true)

            val dropChance = dropChance.get(player)
            if (random.nextFloat() < dropChance) {
                if (target is ServerPlayerEntity)
                    target.dropSelectedItem(true)
                else if (target.dropStack(target.mainHandStack) != null) {
                    target.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
                } else if (target.dropStack(target.offHandStack) != null) {
                    target.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY)
                }
            }
        } else {
            player.sendMessage(translate("skill.disarm.failed"), true)
        }

        player.stopAndCooldown()
    }

    override fun onDeath(player: ServerPlayerEntity, source: DamageSource) {
        super.onDeath(player, source)
        if (player.isUsing()) {
            player.startCooling()
        }
    }
}