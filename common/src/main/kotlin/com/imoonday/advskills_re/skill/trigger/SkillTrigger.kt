package com.imoonday.advskills_re.skill.trigger

import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.sound.*
import net.minecraft.util.*
import kotlin.Pair
import kotlin.jvm.optionals.*

interface SkillTrigger {

    fun asSkill(): Skill
    fun PlayerEntity.isUsing(): Boolean = isUsing(asSkill())
    fun PlayerEntity.isCooling(): Boolean = isCooling(asSkill())
    fun PlayerEntity.hasEquipped(): Boolean = hasEquipped(asSkill())
    fun PlayerEntity.getActiveData(): NbtCompound = this.getActiveData(asSkill()) ?: throw NO_DATA_EXCEPTION()
    fun PlayerEntity.getPersistentData(): NbtCompound =
        this.getPersistentData(asSkill()) ?: throw NO_DATA_EXCEPTION()

    fun PlayerEntity.clearPersistentData() = this.clearPersistentData(asSkill())
    fun PlayerEntity.getUsedTime(): Int = getUsedTime(asSkill())
    fun PlayerEntity.modifyUsedTime(operation: (Int) -> Int) = modifyUsedTime(asSkill(), operation)
    fun PlayerEntity.startCooling(cooldown: Int? = null) = startCooling(asSkill(), cooldown)
    fun PlayerEntity.stopCooling() = stopCooling(asSkill())
    fun PlayerEntity.modifyCooldown(operation: (Int) -> Int) = modifyCooldown(asSkill(), operation)
    fun PlayerEntity.startUsing(data: ((NbtCompound) -> Unit)? = null): Boolean =
        startUsing(asSkill(), data?.let { NbtCompound().apply(it) })

    fun PlayerEntity.stopUsing(): Boolean = stopUsing(asSkill())
    fun PlayerEntity.toggleUsing(data: NbtCompound? = null): Boolean = toggleUsing(asSkill(), data)
    fun PlayerEntity.isReady(): Boolean = hasEquipped() && !isCooling() && !isUsing()
    fun PlayerEntity.stopAndCooldown(cooldown: Int? = null) = stopAndCooldown(asSkill(), cooldown)
    fun PlayerEntity.getEnhancements(): Map<Enhancement, EnhancementData> = getEnhancements(asSkill())

    fun PlayerEntity.getEnhancement(id: String): Pair<Enhancement, EnhancementData>? =
        getEnhancement(asSkill(), id)

    fun PlayerEntity.getEnhancementValue(id: String): Double {
        val pair = getEnhancement(asSkill(), id) ?: return 0.0
        return pair.first.getValue(pair.second.currentLevel)
    }

    fun getDoubleParam(
        name: String,
        player: PlayerEntity?,
        default: Double?,
        min: Double = Double.MIN_VALUE,
        max: Double = Double.MAX_VALUE
    ): Double {
        val skill = asSkill()
        val parameter = skill.getParam(name)?.asDouble() ?: return default ?: 0.0
        val baseValue = parameter.baseValue

        if (player == null) return baseValue
        return Enhancement.calculateValue<Double>(player.getEnhancements(skill, parameter), baseValue)
            .coerceIn(min, max)
    }

    fun getFloatParam(
        name: String,
        player: PlayerEntity?,
        default: Float?,
        min: Float = Float.MIN_VALUE,
        max: Float = Float.MAX_VALUE
    ): Float {
        val skill = asSkill()
        val parameter = skill.getParam(name)?.asFloat() ?: return default ?: 0f
        val baseValue = parameter.baseValue

        if (player == null) return baseValue
        return Enhancement.calculateValue<Float>(player.getEnhancements(skill, parameter), baseValue).coerceIn(min, max)
    }

    fun getIntParam(
        name: String,
        player: PlayerEntity?,
        default: Int?,
        min: Int = Int.MIN_VALUE,
        max: Int = Int.MAX_VALUE
    ): Int {
        val skill = asSkill()
        val param = skill.getParam(name)
        val parameter = param?.asInt() ?: return default ?: 0
        val baseValue = parameter.baseValue

        if (player == null) return baseValue
        return Enhancement.calculateValue<Int>(player.getEnhancements(skill, parameter), baseValue).coerceIn(min, max)
    }

    fun getBooleanParam(name: String, player: PlayerEntity?, default: Boolean?): Boolean {
        val skill = asSkill()
        val parameter = skill.getParam(name)?.asBoolean() ?: return default ?: false
        val baseValue = parameter.baseValue
        return if (player != null && parameter.enhancements.any {
                player.getEnhancement(it)?.second?.activated == true
            }) !baseValue else baseValue
    }

    fun getStringParam(name: String, default: String?): String {
        val skill = asSkill()
        val parameter = skill.getParam(name)?.asString() ?: return default ?: ""
        return parameter.baseValue
    }

    fun getIdentifierParam(name: String, default: Identifier?): Identifier? = try {
        getStringParam(name, "").toIdentifier() ?: default
    } catch (e: IllegalArgumentException) {
        null
    }

    fun getSoundEventParam(name: String, default: SoundEvent?): SoundEvent? {
        val skill = asSkill()
        val parameter = skill.getParam(name)?.asSoundEvent() ?: return default
        return parameter.baseValue.getOrDefault(default)
    }

    fun getListParam(name: String): ListParameter =
        asSkill().getParam(name)?.asList() ?: ListParameter(listOf(), listOf())

    fun PlayerEntity.hasEnhancement(id: String): Boolean =
        getEnhancement(asSkill(), id) != null

    companion object {

        private val NO_DATA_EXCEPTION = { IllegalStateException("Error! Trying to access data for an unlearned skill") }
    }
}