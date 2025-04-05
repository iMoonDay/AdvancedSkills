package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class SwordSoulGuardingSkill : Skill(
    SkillConfig(
        id = "sword_soul_guarding",
        types = listOf(SkillType.SUMMON, SkillType.ATTACK),
        cooldown = 30,
        rarity = SkillRarity.LEGENDARY
    )
), PostAttackTrigger, PostAttackedTrigger, AutoStopTrigger, UsingRenderTrigger, DangerTrigger {

    private val swordSound = param("sword_sound", SoundEvents.ENTITY_ARROW_SHOOT).build()
    private val guardDuration = paramDuration("guard_duration", 20 * 20, "duration")
        .genericText()
        .build()
    private val triggerChance = param("trigger_chance", 0.3f)
        .range(0.0f, 1.0f)
        .enhance("chance")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val swordCount = param("sword_count", 1)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()
    private val spawnInterval = param("spawn_interval", 25)
        .min(1)
        .enhance("interval")
        .value(-2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this)

    override fun postAttack(source: DamageSource, player: ServerPlayerEntity, target: LivingEntity) {
        super.postAttack(source, player, target)
        if (player.isUsing() && source.source !is EnchantedSwordEntity) {
            val chance = triggerChance.get(player)
            if (player.random.nextFloat() < chance) {
                spawnSword(player, target)
            }
        }
    }

    override fun postAttacked(source: DamageSource, player: ServerPlayerEntity, attacker: LivingEntity?) {
        super.postAttacked(source, player, attacker)
        if (player.isUsing() && attacker != null) {
            spawnSword(player, attacker)
        }
    }

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    private fun spawnSword(player: ServerPlayerEntity, target: LivingEntity) {
        if (target.isRemoved || target.isDead || target === player) return
        val swordCount = swordCount.get(player)
        player.executeAndAddTask(5, swordCount) {
            player.world.spawnEntity(EnchantedSwordEntity(player.world, player, target).apply {
                setPosition(player.eyePos - player.rotationVector)
            })
            swordSound.playSoundAt(player.world, player.blockPos)
            true
        }
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = guardDuration.get(player)

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        super.serverTick(player, usedTime)
        if (!player.isUsing()) return
        val interval = spawnInterval.get(player)
        if (usedTime % interval == 0) {
            player.attacking?.let { spawnSword(player, it) } ?: player.attacker?.let { spawnSword(player, it) }
        }
    }
}