package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class CounterblastSkill : PassiveSkill(
    SkillConfig(
        id = "counterblast",
        rarity = SkillRarity.SUPERB
    ), customToggles = true
), PostAttackedTrigger, ProgressTrigger, StopTrigger {

    private val baseTriggerChance = param("base_trigger_chance", 0.2f).build()
    private val extraTriggerChance = param("extra_trigger_chance", 0.2f)
        .enhance("chance")
        .value(0.04)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val blastSound = param("blast_sound", SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP).build()
    private val blastRange = param("blast_range", 5.0)
        .enhance("range")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val repelForce = param("repel_force", 1.0)
        .enhance("force")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()

    override fun postAttacked(source: DamageSource, player: ServerPlayerEntity, attacker: LivingEntity?) {
        super.postAttacked(source, player, attacker)
        if (!isAvailable(player)) return

        if (attacker != null) {
            val data = player.getPersistentData()
            data.putInt(NBT_DAMAGED_TIMES, data.getInt(NBT_DAMAGED_TIMES).coerceAtLeast(0) + 1)
            val times = data.getInt(NBT_DAMAGED_TIMES)
            val probability = getProbability(player, times)
            if (times > 0 && player.random.nextFloat() < probability) {
                data.remove(NBT_DAMAGED_TIMES)
                val range = blastRange.get(player)
                val power = repelForce.get(player)
                player.world.getOtherEntities(
                    player,
                    player.boundingBox.expand(range)
                ) { it is LivingEntity }.forEach {
                    it.addVelocity(it.pos.subtract(player.pos).normalize().multiply(2.0 * power))
                    it.velocityDirty = true
                    (it as? ServerPlayerEntity)?.updateVelocity()
                }
                blastSound.playSoundFromEntity(player)
                player.spawnParticles(
                    ParticleTypes.CLOUD,
                    false, player.pos, 250,
                    5.0, 1.0, 5.0, 0.1
                )
            }
        }
    }

    override fun postStop(player: PlayerEntity) {
        super.postStop(player)
        player.getPersistentData().remove(NBT_DAMAGED_TIMES)
    }

    private fun getProbability(player: PlayerEntity, times: Int) =
        (baseTriggerChance.get(player) * times + extraTriggerChance.get(player)).coerceIn(0f, 1f)

    override fun shouldDisplay(player: PlayerEntity): Boolean = player.getPersistentData().contains(NBT_DAMAGED_TIMES)

    override fun getProgress(player: PlayerEntity): Double =
        getProbability(player, player.getPersistentData().getInt(NBT_DAMAGED_TIMES)).toDouble()

    companion object {

        private const val NBT_DAMAGED_TIMES = "DamagedTimes"
    }
}