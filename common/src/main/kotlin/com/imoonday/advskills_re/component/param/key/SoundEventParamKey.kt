package com.imoonday.advskills_re.component.param.key

import com.imoonday.advskills_re.skill.*
import net.minecraft.entity.*
import net.minecraft.entity.player.*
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

    fun playSoundAt(except: PlayerEntity?, world: World, pos: BlockPos) {
        val random = world.random
        get().ifPresent {
            world.playSound(
                except, pos, it, SoundCategory.PLAYERS, random.create(), random.create()
            )
        }
    }

    fun playSoundFromEntity(except: PlayerEntity?, entity: Entity) {
        val random = entity.world.random
        get().ifPresent {
            entity.world.playSoundFromEntity(
                except, entity, it, SoundCategory.PLAYERS, random.create(), random.create()
            )
        }
    }

    private fun Random.create() = nextFloat() * 0.2f + 0.9f
}