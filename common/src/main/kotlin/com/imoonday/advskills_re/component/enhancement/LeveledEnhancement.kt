package com.imoonday.advskills_re.component.enhancement

import net.minecraft.nbt.*

abstract class LeveledEnhancement : Enhancement() {

    abstract val valuePerLvl: Double

    override fun getValue(level: Int): Double = valuePerLvl * level

    override fun toNbt(): NbtCompound = super.toNbt().apply {
        putDouble("valuePerLvl", valuePerLvl)
    }
}