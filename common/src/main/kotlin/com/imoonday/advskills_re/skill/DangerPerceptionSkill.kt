package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.entity.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.settings.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.attribute.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.mob.*
import net.minecraft.entity.passive.*
import net.minecraft.entity.player.*
import net.minecraft.entity.projectile.*
import net.minecraft.entity.projectile.thrown.*
import net.minecraft.particle.*
import net.minecraft.potion.*
import net.minecraft.server.network.*

class DangerPerceptionSkill : Skill(
    SkillSettings(
        id = "danger_perception",
        types = listOf(SkillType.PASSIVE),
        cooldown = 12,
        rarity = SkillRarity.SUPERB
    )
), AutoStopTrigger, AttributeTrigger, DamageTrigger, UsingRenderTrigger {

    override fun initSettings(settings: SkillSettings) {
        super.initSettings(settings)
        settings
            .addParameter(PARAM_SPEED_SOUND, DEFAULT_SPEED_SOUND)
            .addParameter(
                name = PARAM_DURATION,
                baseValue = DEFAULT_DURATION,
                enhancementId = ENHANCEMENT_DURATION,
                value = 0.2,
                operation = EnhancementOperation.MULTIPLY_TOTAL,
                maxLevel = 5,
                descArg = ArgFormatter.INT_PERCENT
            ).addParameter(
                name = PARAM_SPEED_BOOST,
                baseValue = DEFAULT_SPEED_BOOST,
                enhancementId = ENHANCEMENT_SPEED,
                value = 0.06,
                operation = EnhancementOperation.ADDITION,
                maxLevel = 5,
                descArg = ArgFormatter.INT_PERCENT
            ).addParameter(
                name = PARAM_DETECT_RANGE,
                baseValue = DEFAULT_DETECT_RANGE,
                enhancementId = ENHANCEMENT_RANGE,
                value = 0.4,
                operation = EnhancementOperation.ADDITION,
                maxLevel = 5,
                descArg = ArgFormatter.FLOAT
            )
    }

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.passive(name)

    override fun getAttributes(player: PlayerEntity): Map<EntityAttribute, EntityAttributeModifier> = mapOf(
        EntityAttributes.GENERIC_MOVEMENT_SPEED to EntityAttributeModifier(
            createUuid("Danger Perception"),
            "Danger Perception",
            getDoubleParam(PARAM_SPEED_BOOST, player, DEFAULT_SPEED_BOOST, 0.0),
            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        )
    )

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) {
        super<AttributeTrigger>.postUnequipped(player, slot)
        super<AutoStopTrigger>.postUnequipped(player, slot)
    }

    override fun getMaxUseTime(player: PlayerEntity): Int = getIntParam(PARAM_DURATION, player, DEFAULT_DURATION, 0)

    override fun serverTick(player: ServerPlayerEntity, usedTime: Int) {
        if (!player.isCreative && !player.isSpectator && !player.abilities.invulnerable && (player.isUsing() || !player.isCooling())) {
            val range = getDoubleParam(PARAM_DETECT_RANGE, player, DEFAULT_DETECT_RANGE)
            val hasDanger = player.world
                .getOtherEntities(player, player.boundingBox.expand(range)) { dangerTest(player, it) }
                .isNotEmpty()
            if (hasDanger) {
                if (player.isUsing()) {
                    player.resetUsedTime(this)
                } else {
                    start(player)
                }
            }
        }
        super.serverTick(player, usedTime)
    }

    override fun onStop(player: ServerPlayerEntity) {
        player.startCooling()
        player.removeAttributes()
        super.onStop(player)
    }

    private fun dangerTest(player: ServerPlayerEntity, entity: Entity): Boolean = when {
        safetyList.any { it(player, entity) } -> false
        dangerList.any { it(player, entity) } -> true
        else -> false
    }

    override fun onDamaged(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: LivingEntity?,
    ): Float {
        if (!player.isUsing() || player.isCooling()) return amount
        if (source.source != null || source.attacker != null) {
            if (source.source != null && source.source == player) return amount
            if (source.attacker != null && source.attacker == player) return amount
            start(player)
        }
        return amount
    }

    private fun start(player: ServerPlayerEntity) {
        player.playSoundFromParam(PARAM_SPEED_SOUND, DEFAULT_SPEED_SOUND.get())
        player.startUsing()
        player.addAttributes()
        player.spawnParticles(
            ParticleTypes.CLOUD,
            false, player.pos, 15,
            0.0, 0.0, 0.0, 0.1
        )
    }

    object DangerTestEvents {

        fun addDangerCondition(condition: (ServerPlayerEntity, Entity) -> Boolean) {
            dangerList.add(condition)
        }

        fun addSafetyCondition(condition: (ServerPlayerEntity, Entity) -> Boolean) {
            safetyList.add(condition)
        }
    }

    companion object {

        private val dangerList: MutableList<(ServerPlayerEntity, Entity) -> Boolean> = mutableListOf()
        private val safetyList: MutableList<(ServerPlayerEntity, Entity) -> Boolean> = mutableListOf()

        // Default Values
        private const val DEFAULT_DURATION = 2 * 20
        private const val DEFAULT_SPEED_BOOST = 0.3
        private const val DEFAULT_DETECT_RANGE = 3.0
        private val DEFAULT_SPEED_SOUND = ModSounds.DASH

        // Parameter Names
        private const val PARAM_SPEED_SOUND = "speed_up_sound"  // 加速音效
        private const val PARAM_DURATION = "duration"  // 持续时间
        private const val PARAM_SPEED_BOOST = "speed_boost"  // 速度提升
        private const val PARAM_DETECT_RANGE = "detect_range"  // 检测范围

        // Enhancement IDs
        private const val ENHANCEMENT_DURATION = "duration"  // 对应持续时间
        private const val ENHANCEMENT_SPEED = "speed"  // 对应速度提升
        private const val ENHANCEMENT_RANGE = "range"  // 对应检测范围

        init {
            DangerTestEvents.addDangerCondition { player, entity ->
                entity.let {
                    when {
                        it is ProjectileEntity && !it.isOnGround && it.owner != player -> true
                        it is Monster && it.isAlive -> true
                        it is HostileEntity && it.isAlive && it.target == player -> true
                        it is PotionEntity &&
                            (PotionUtil.getPotion(it.stack).effects
                                .any { effect ->
                                    !effect.effectType.isBeneficial
                                }
                                || PotionUtil.getPotionEffects(it.stack)
                                .any { effect -> !effect.effectType.isBeneficial })
                        -> true

                        it is TntEntity -> true
                        it is PufferfishEntity && it.puffState > 0 -> true
                        it is FallingBlockEntity && it.blockX == player.blockX && it.blockY >= player.blockY && it.blockZ == player.blockZ -> true
                        it is ServerPlayerEntity
                            && it.anyTrigger<DangerTrigger> { skill -> skill.isDangerousTo(it, player) } -> true

                        else -> false
                    }
                }
            }
            DangerTestEvents.addSafetyCondition { player, entity ->
                entity is Servant && entity.owner == player
            }
        }
    }
}