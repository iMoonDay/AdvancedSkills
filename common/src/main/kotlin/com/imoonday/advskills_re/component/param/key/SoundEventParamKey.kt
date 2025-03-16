package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.client.*
import com.imoonday.advskills_re.skill.*
import net.minecraft.client.sound.SoundInstance
import net.minecraft.entity.*
import net.minecraft.entity.player.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.util.math.*
import net.minecraft.util.math.random.Random
import net.minecraft.world.*
import java.util.*
import kotlin.jvm.optionals.*

class SoundEventParamKey(
    skill: Skill,
    name: String,
    defaultNonnull: SoundEvent
) : ParamKey<Optional<SoundEvent>>(skill, name, Optional.of(defaultNonnull)) {

    override fun get(): Optional<SoundEvent> =
        Optional.ofNullable(skill.getSoundEventParam(name, defaultValue.getOrNull()))

    fun getOrNull(): SoundEvent? = get().orElse(null)

    fun playSound(entity: Entity) {
        val random = entity.world.random
        get().ifPresent { entity.playSound(it, random.create(), random.create()) }
    }

    fun playSoundAt(world: World, pos: BlockPos, except: PlayerEntity? = null) {
        val random = world.random
        get().ifPresent {
            world.playSound(
                except, pos, it, SoundCategory.VOICE, random.create(), random.create()
            )
        }
    }

    fun playSoundFromEntity(entity: Entity, except: PlayerEntity? = null) {
        val random = entity.world.random
        get().ifPresent {
            entity.world.playSoundFromEntity(
                except, entity, it, entity.soundCategory, random.create(), random.create()
            )
        }
    }

    fun playSoundToClient(player: ServerPlayerEntity) {
        val random = player.world.random
        get().ifPresent { player.playSound(it, SoundCategory.VOICE, random.create(), random.create()) }
    }

    private fun Random.create() = nextFloat() * 0.2f + 0.9f
}