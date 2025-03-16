package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*

class BloodBarrierSkill : Skill(
    SkillConfig(
        id = "blood_barrier",
        types = listOf(SkillType.DEFENSE, SkillType.RESTORATION),
        cooldown = 30,
        rarity = SkillRarity.MYTHIC,
    )
), AutoStopTrigger, PostDamagedTrigger {

    private val duration = paramDuration("duration", 30 * 20)
        .genericText()
        .build()
    private val reducingInterval = paramDuration("reducing_interval", 20 * 5).build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.toggleUsing(user, this)

    override fun getMaxUseTime(player: PlayerEntity): Int = duration.get(player)

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        super.serverTick(player, usedTime)
        val data = player.getPersistentData()
        val amount = data.getFloat(NBT_ABSORPTION_AMOUNT)
        if (amount > 0.0f) {
            val origin = player.absorptionAmount
            if (origin > 0.0f) {
                val tick = data.getInt(NBT_TICK_COUNT)
                val interval = reducingInterval.get(player)
                if (tick >= interval) {
                    player.absorptionAmount -= 1.0f.coerceAtMost(amount)
                    val value = origin - player.absorptionAmount
                    if (value > 0.0f) {
                        data.putFloat(NBT_ABSORPTION_AMOUNT, amount - value)
                        data.putInt(NBT_TICK_COUNT, tick - interval)
                    }
                } else {
                    data.putInt(NBT_TICK_COUNT, tick + 1)
                }
            } else {
                data.remove(NBT_ABSORPTION_AMOUNT)
                data.remove(NBT_TICK_COUNT)
            }
        } else if (amount < 0.0f) {
            data.remove(NBT_ABSORPTION_AMOUNT)
            data.remove(NBT_TICK_COUNT)
        }
    }

    override fun postDamaged(amount: Float, source: DamageSource, player: ServerPlayerEntity, attacker: LivingEntity?) {
        if (!player.isUsing()) return
        val filledAmount = (player.maxHealth - player.health + amount).coerceAtMost(player.maxHealth)
        player.absorptionAmount += filledAmount
        val data = player.getPersistentData()
        data.putFloat(NBT_ABSORPTION_AMOUNT, data.getFloat(NBT_ABSORPTION_AMOUNT) + filledAmount)
        data.remove(NBT_TICK_COUNT)
    }

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    companion object {

        private const val NBT_ABSORPTION_AMOUNT = "AbsorptionAmount"
        private const val NBT_TICK_COUNT = "TickCount"
    }
}