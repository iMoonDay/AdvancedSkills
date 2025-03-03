package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.condition.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import com.imoonday.advskills_re.util.UseResult.Companion.consume
import com.imoonday.advskills_re.util.UseResult.Companion.fail
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.util.math.*

class DeathArchiveSkill : Skill(
    SkillConfig(
        id = "death_archive",
        types = listOf(SkillType.DEFENSE, SkillType.RESTORATION),
        cooldown = 300,
        rarity = SkillRarity.UNIQUE
    ).withConditions { and(ObtainingCondition.SkillCycle(RangedInt(1))) }
), UsingProgressTrigger, DeathTrigger, DamageTrigger, TickTrigger, UnequipTrigger, UsingRenderTrigger {

    private val teleportSound = param("teleport_sound", SoundEvents.ENTITY_ENDERMAN_TELEPORT).build()
    private val invulnerableDuration = paramDuration("invulnerable_duration", 5 * 20, "duration").build()

    override fun use(user: ServerPlayerEntity): UseResult {
        if (user.isUsing() && user.isInInvulnerableState()) {
            return fail(failedMessage)
        }
        val active = user.toggleUsing(this, NbtCompound().apply { NbtUtils.writeEntityGlobalPosToTag(user, this) })
        return consume(translateActive(this, active))
    }

    override fun allowDeath(player: ServerPlayerEntity, source: DamageSource, amount: Float): Boolean =
        if (player.isUsing()) {
            if (!player.isInInvulnerableState()) {
                player.health = player.maxHealth
                player.fallDistance = 0f
                player.clearStatusEffects()
                player.isOnFire = false
                player.fireTicks = 0
                player.world.sendEntityStatus(player, EntityStatuses.USE_TOTEM_OF_UNDYING)
                NbtUtils.readGlobalPosFromTag(player.getActiveData()).ifPresent { globalPos ->
                    player.server.getWorld(globalPos.dimension)?.let { world ->
                        val pos = Vec3d.ofBottomCenter(globalPos.pos)
                        teleportSound.playSoundToClient(player)
                        teleportSound.playSoundAt(world, player.blockPos, player)
                        player.teleport(world, pos.x, pos.y, pos.z, emptySet(), player.yaw, player.pitch)
                        while (!world.isSpaceEmpty(player) && player.y < world.topY) {
                            player.teleport(player.x, player.y + 1.0, player.z)
                        }
                        teleportSound.playSoundAt(world, player.blockPos, player)
                    }
                }
                player.getActiveData().putBoolean(NBT_INVULNERABLE_STATE, true)
                player.resetUsedTime(this)
            }
            false
        } else {
            true
        }

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        super.serverTick(player, usedTime)
        val maxTime = getMaxInvulnerableTime(player)
        if (player.isUsing() && player.isInInvulnerableState() && usedTime >= maxTime) {
            player.stopAndCooldown()
        }
    }

    private fun getMaxInvulnerableTime(player: PlayerEntity) = invulnerableDuration.get(player)

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?
    ): Boolean = player.isUsing() && player.isInInvulnerableState()

    private fun PlayerEntity.isInInvulnerableState(): Boolean =
        getActiveData().getBoolean(NBT_INVULNERABLE_STATE)

    override fun getProgress(player: PlayerEntity): Double =
        if (player.isUsing()) {
            if (player.isInInvulnerableState()) {
                1.0 - player.getUsedTime() / getMaxInvulnerableTime(player).toDouble()
            } else {
                player.health.toDouble() / player.maxHealth
            }
        } else {
            0.0
        }

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) {
        super.postUnequipped(player, slot)
        if (player.isUsing() && player.isInInvulnerableState()) {
            player.startCooling()
        }
    }

    override fun shouldRenderFeature(target: PlayerEntity, clientPlayer: PlayerEntity): Boolean =
        super.shouldRenderFeature(target, clientPlayer) && target.isInInvulnerableState()

    companion object {

        private const val NBT_INVULNERABLE_STATE = "Invulnerable"
    }
}