package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.server.network.*

abstract class PassiveSkill(
    config: SkillConfig,
    private val toggleable: Boolean = false,
    customToggles: Boolean = toggleable
) : Skill(config), EquipTrigger, AttributeTrigger, RespawnTrigger {

    private val toggleableParam = if (customToggles) param("toggleable", toggleable).build() else null

    override fun initConfig(config: SkillConfig) {
        super.initConfig(config)
        config.addTypeToTopIfAbsent(SkillType.PASSIVE)
    }

    override fun use(user: ServerPlayerEntity): UseResult = if (isToggleable(user)) {
        val active = user.toggleUsing(writeStartUsingData(user))
        if (active) onActivated(user) else onDeactivated(user)
        UseResult.consume(translateActive(this, active))
    } else {
        UseResult.passive(name)
    }

    open fun onActivated(user: ServerPlayerEntity) {
        user.addAttributes()
    }

    open fun writeStartUsingData(user: ServerPlayerEntity): NbtCompound? = null

    open fun onDeactivated(user: ServerPlayerEntity) {
        user.removeAttributes()
    }

    override fun postEquipped(player: ServerPlayerEntity, slot: SkillSlot) {
        if (isAvailable(player)) {
            onActivated(player)
        }
    }

    override fun postUnequipped(player: ServerPlayerEntity, slot: SkillSlot) {
        onDeactivated(player)
    }

    override fun afterRespawn(player: ServerPlayerEntity) {
        if (isAvailable(player)) {
            onActivated(player)
        }
    }

    override fun keepUsingAfterRespawn(player: ServerPlayerEntity): Boolean = isToggleable(player)

    fun isToggleable(player: PlayerEntity) = toggleableParam?.get(player) ?: toggleable

    fun isAvailable(player: PlayerEntity) = !isToggleable(player) || player.isUsing()
}