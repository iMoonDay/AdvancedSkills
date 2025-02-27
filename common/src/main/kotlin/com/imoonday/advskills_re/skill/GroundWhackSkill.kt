package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.network.packet.s2c.play.*
import net.minecraft.particle.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.util.math.*
import kotlin.math.*

class GroundWhackSkill : Skill(
    SkillConfig(
        id = "ground_whack",
        types = listOf(SkillType.ATTACK, SkillType.MOVEMENT),
        cooldown = 8,
        rarity = SkillRarity.RARE
    )
), LandingTrigger, PersistentTrigger, FallTrigger, DangerTrigger {

    private val whackSound = param("whack_sound", SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP).build()
    private val fallSpeed = param("fall_speed", 1.0)
        .enhance("speed")
        .value(0.1)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val whackRange = param("whack_range", 1.0)
        .enhance("range")
        .value(0.1)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val whackDamage = param("whack_damage", 1.0f)
        .enhance("damage")
        .value(0.2)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val knockbackBoost = param("knockback_boost", 0.0)
        .enhance("knockback")
        .value(0.1)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val fallReduction = param("fall_reduction", 0.5)
        .enhance("reduction")
        .value(0.1)
        .operation(EnhancementOperation.MULTIPLY_TOTAL)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val immuneHeight = param("immune_height", 10.0)
        .enhance("immune_height")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()
    private val effectHeight = param("effect_height", 20.0)
        .enhance("effect_height")
        .value(2.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.FLOAT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult {
        if (user.isOnGround) return UseResult.fail(failedMessage)
        user.run {
            if (abilities.flying) abilities.flying = false
            val velocityMultiplier = fallSpeed.get(user)
            val velocityY = min(velocity.y, -1.0) * velocityMultiplier
            velocity = Vec3d(0.0, velocityY, 0.0)
            updateVelocity()
            sendPacket(PlayerAbilitiesS2CPacket(abilities))
            startUsing()
        }
        return UseResult.success()
    }

    override fun onLanding(player: ServerPlayerEntity, height: Float) {
        if (!player.isUsing()) return
        if (height > 0) {
            val maxHeight = effectHeight.get(player)
            val newHeight = min(height.toDouble(), maxHeight)
            val damageMultiplier = whackDamage.get(player)
            val damage = damageMultiplier * min(newHeight / 2, 5.0).toFloat()
            val knockbackBonus = knockbackBoost.get(player)
            val velocity = min(newHeight / 5, 2.0) + knockbackBonus
            val rangeMultiplier = whackRange.get(player)

            player.world.getOtherEntities(
                player,
                player.boundingBox.expand(newHeight * rangeMultiplier)
            ) { it.isLiving && it.isAlive && !it.isSpectator && (player.y - it.y).absoluteValue <= 1 }
                .forEach {
                    it.damage(player.damageSources.playerAttack(player), damage)
                    it.addVelocity(it.pos.subtract(player.pos).normalize().multiply(velocity))
                    (it as? ServerPlayerEntity)?.updateVelocity()
                }
            player.spawnParticles(
                ParticleTypes.CLOUD, false, player.pos,
                (100 * newHeight).toInt(),
                newHeight, 0.0, newHeight, 0.1
            )
            whackSound.playSoundAt(player.world, player.blockPos)
        }
        player.stopUsing()
    }

    override fun onFall(amount: Int, player: ServerPlayerEntity, fallDistance: Float, damageMultiplier: Float): Int {
        if (!player.isUsing()) return amount
        val immuneHeight = immuneHeight.get(player)
        val reduction = fallReduction.get(player)
        return if (fallDistance < immuneHeight) 0 else (amount * reduction).toInt()
    }
}