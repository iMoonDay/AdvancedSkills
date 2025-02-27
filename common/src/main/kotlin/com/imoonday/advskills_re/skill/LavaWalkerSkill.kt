package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.*
import net.minecraft.entity.damage.*
import net.minecraft.entity.player.*
import net.minecraft.fluid.*
import net.minecraft.registry.tag.*
import net.minecraft.server.network.*
import net.minecraft.sound.*

class LavaWalkerSkill : Skill(
    SkillConfig(
        id = "lava_walker",
        types = listOf(SkillType.ENHANCEMENT),
        cooldown = 30,
        rarity = SkillRarity.EPIC
    )
), WalkOnFluidTrigger, AutoStopTrigger, FluidMovementTrigger,
    UsingRenderTrigger, DamageTrigger, LavaTrigger {

    private val activationSound = param("activation_sound", SoundEvents.BLOCK_LAVA_AMBIENT).build()
    private val duration = paramDuration("duration", 20 * 20)
        .genericText()
        .build()

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.toggleUsing(user, this) {
        activationSound.playSoundFromEntity(user)
    }

    override fun canWalkOnFluid(player: PlayerEntity, state: FluidState): Boolean =
        player.isUsing() && state.isOf(Fluids.LAVA) && player.getFluidHeight(FluidTags.LAVA) < 0.02

    override fun getMaxUseTime(player: PlayerEntity): Int = duration.get(player)

    override fun onStop(player: ServerPlayerEntity) {
        super.onStop(player)
        player.startCooling()
    }

    override fun ignoreFluid(player: PlayerEntity, tag: TagKey<Fluid>): Boolean {
        val isOnLava = player.world.getFluidState(player.blockPos)
            .isIn(FluidTags.LAVA) && player.world.getFluidState(player.eyePos.toBlockPos()).isEmpty
        val fluidHeight = player.world.getFluidState(player.blockPos).height - (player.y - player.blockY)
        return player.isUsing() && tag == FluidTags.LAVA && (isOnLava && fluidHeight < 0.02)
    }

    override fun getMovementInFluid(player: PlayerEntity, tag: TagKey<Fluid>, speed: Double): Double =
        if (!player.isUsing() || tag != FluidTags.LAVA) speed else 0.0

    override fun ignoreDamage(
        amount: Float,
        source: DamageSource,
        player: ServerPlayerEntity,
        attacker: Entity?
    ): Boolean =
        player.isUsing() && source.isOf(DamageTypes.HOT_FLOOR) || super.ignoreDamage(amount, source, player, attacker)

    override fun ignoreLava(player: PlayerEntity): Boolean = ignoreFluid(player, FluidTags.LAVA)
}