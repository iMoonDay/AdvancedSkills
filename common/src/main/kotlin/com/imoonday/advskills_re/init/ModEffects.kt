package com.imoonday.advskills_re.init

import com.imoonday.advskills_re.*
import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.effect.*
import dev.architectury.registry.registries.*
import net.minecraft.entity.*
import net.minecraft.entity.effect.*
import net.minecraft.nbt.*
import net.minecraft.registry.*
import java.util.function.*

object ModEffects {

    @JvmField
    val EFFECTS: DeferredRegister<StatusEffect> = DeferredRegister.create(MOD_ID, RegistryKeys.STATUS_EFFECT)

    @JvmField
    val SYNC_CLIENT_EFFECTS: MutableList<SyncClientEffect> = mutableListOf()

    @JvmField
    val DISARM = register("disarm", ::DisarmEffect)

    @JvmField
    val SILENCE = register("silence", ::SilenceEffect)

    @JvmField
    val FREEZE = register("freeze", ::FreezeEffect)

    @JvmField
    val CONFINEMENT = register("confinement", ::ConfinementEffect)

    @JvmField
    val SERIOUS_INJURY = register("serious_injury", ::SeriousInjuryEffect)

    @JvmField
    val VULNERABLE = register("vulnerable", ::VulnerableEffect)

    fun <T : StatusEffect> register(id: String, factory: Supplier<T>): RegistrySupplier<T> {
        if (factory is SyncClientEffect) SYNC_CLIENT_EFFECTS.add(factory)
        return EFFECTS.register(id, factory)
    }

    fun init() = EFFECTS.register()
}

val LivingEntity.isDisarmed: Boolean
    get() = this.hasStatusEffect(ModEffects.DISARM)
val LivingEntity.isSilenced: Boolean
    get() = this.hasStatusEffect(ModEffects.SILENCE)
val LivingEntity.isForceFrozen: Boolean
    get() = this.hasStatusEffect(ModEffects.FREEZE)
val LivingEntity.isConfined: Boolean
    get() = this.hasStatusEffect(ModEffects.CONFINEMENT)
val LivingEntity.isSeriousInjured: Boolean
    get() = this.hasStatusEffect(ModEffects.SERIOUS_INJURY)
val LivingEntity.isVulnerable: Boolean
    get() = this.hasStatusEffect(ModEffects.VULNERABLE)

val LivingEntity.vulnerableLevel: Int
    get() = (getStatusEffect(ModEffects.VULNERABLE.get())?.amplifier?.plus(1))
        ?: this.getSyncEffectData(ModEffects.VULNERABLE).getInt("level")

private fun LivingEntity.hasStatusEffect(effect: Supplier<out StatusEffect>): Boolean {
    val statusEffect = effect.get()
    return if (statusEffect is SyncClientEffect) statusEffect.syncId in properties.getCompound("syncEffects").keys
    else hasStatusEffect(statusEffect)
}

private fun LivingEntity.getSyncEffectData(effect: Supplier<out SyncClientEffect>): NbtCompound =
    properties.getCompound("syncEffects").getCompound(effect.get().syncId)