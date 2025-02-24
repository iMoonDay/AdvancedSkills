package com.imoonday.advskills_re.component.enhancement

import com.google.gson.annotations.*

enum class EnhancementOperation {

    @SerializedName("none")
    NONE,

    @SerializedName("addition")
    ADDITION,

    @SerializedName("multiply_base")
    MULTIPLY_BASE,

    @SerializedName("multiply_total")
    MULTIPLY_TOTAL
}