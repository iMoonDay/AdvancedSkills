package com.imoonday.advskills_re.component.enhancement

import com.imoonday.advskills_re.component.condition.*
import net.minecraft.text.*

class MultiplyTotalEnhancement(
    override val id: String,
    override val name: Text,
    override val description: String,
    override val valuePerLvl: Double,
    override val maxLevel: Int,
    override val weight: Weight,
    override val descArg: ArgFormatter? = null,
    override val conditions: ConditionGroup = ConditionGroup()
) : LeveledEnhancement() {

    override val operation: EnhancementOperation = EnhancementOperation.MULTIPLY_TOTAL

    override fun getEnhancedValue(level: Int, baseValue: Double): Double = baseValue * (1.0 + getValue(level))
}