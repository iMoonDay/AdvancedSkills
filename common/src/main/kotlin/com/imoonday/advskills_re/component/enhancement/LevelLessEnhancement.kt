package com.imoonday.advskills_re.component.enhancement

import com.imoonday.advskills_re.component.condition.*
import net.minecraft.text.*

class LevelLessEnhancement(
    override val id: String,
    override val name: Text,
    override val description: String,
    override val weight: Weight,
    override val conditions: ConditionGroup = ConditionGroup()
) : Enhancement() {

    override val maxLevel: Int = 1
    override val operation: EnhancementOperation = EnhancementOperation.NONE
    override val descArg: ArgFormatter? = null
}