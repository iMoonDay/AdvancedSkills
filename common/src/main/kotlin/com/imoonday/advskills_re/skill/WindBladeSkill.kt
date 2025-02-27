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
import net.minecraft.util.math.*
import kotlin.math.*

class WindBladeSkill : Skill(
    SkillConfig(
        id = "wind_blade",
        types = listOf(SkillType.ENHANCEMENT),
        cooldown = 10,
        rarity = SkillRarity.RARE
    )
), PostAttackTrigger, PersistentTrigger, DeathTrigger, UsingRenderTrigger {

    private val tornadoSpeed = param("tornado_speed", 0.25)
        .enhance("speed")
        .value(0.05)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT_PERCENT)
        .build()
    private val tornadoCount = param("extra_tornado_count", 0)
        .min(0)
        .enhance("count")
        .value(1.0)
        .operation(EnhancementOperation.ADDITION)
        .descArg(ArgFormatter.INT)
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.startUsing(user, this)

    override fun postSweepAttack(player: PlayerEntity, target: LivingEntity) {
        super.postSweepAttack(player, target)
        if (!player.isUsing() || player.world.isClient) return
        val tornadoSpeed = player.horizontalRotationVector * tornadoSpeed.get(player)
        val extraTornados = tornadoCount.get(player)
        spawnTornado(player, tornadoSpeed, target)
        calculateRadians(extraTornados).forEach {
            spawnTornado(player, tornadoSpeed.rotateY(-it.toFloat()), target)
        }
        player.stopAndCooldown()
    }

    private fun calculateRadians(n: Int): List<Double> {
        val negativeCount = floor(n / 2.0).toInt()
        val positiveCount = n - negativeCount

        val radians = mutableListOf<Double>()

        if (negativeCount > 0) {
            for (i in 0 until negativeCount) {
                val r = -(i + 1) * SPREAD_ANGLE / (negativeCount + 1)
                radians.add(r * PI / 180.0)
            }
        }

        if (positiveCount > 0) {
            for (i in 0 until positiveCount) {
                val r = (i + 1) * SPREAD_ANGLE / (positiveCount + 1)
                radians.add(r * PI / 180.0)
            }
        }

        return radians
    }

    private fun spawnTornado(
        player: PlayerEntity,
        velocity: Vec3d,
        target: LivingEntity
    ) {
        player.world.spawnEntity(TornadoEntity(player.world, player, velocity).apply {
            setPosition(target.pos)
        })
    }

    override fun onDeath(player: ServerPlayerEntity, source: DamageSource) {
        super.onDeath(player, source)
        if (player.isUsing()) {
            player.startCooling()
        }
    }

    companion object {

        private const val SPREAD_ANGLE = 45.0
    }
}