package com.imoonday.advskills_re.component.enhancement

data class EnhancementConfig(
    val id: String,
    val operation: EnhancementOperation = EnhancementOperation.NONE,
    val valuePerLevel: Double = 0.0,
    val maxLevel: Int = 5,
    val descArg: ArgFormatter? = null,
    val genericText: Boolean = false
)