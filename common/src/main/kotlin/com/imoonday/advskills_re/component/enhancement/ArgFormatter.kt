package com.imoonday.advskills_re.component.enhancement

import com.google.gson.annotations.*
import kotlin.math.*

enum class ArgFormatter : (Double) -> String {
    @SerializedName("float")
    FLOAT {

        override fun format(value: Double): String {
            val formatted = String.format("%.2f", value)
            return formatted.replace(Regex("0+$"), "").replace(Regex("\\.$"), "")
        }
    },

    @SerializedName("int")
    INT {

        override fun format(value: Double): String = value.roundToInt().toString()
    },

    @SerializedName("int_percent")
    INT_PERCENT {

        override fun format(value: Double): String = "${(value * 100).roundToInt()}%"
    },

    @SerializedName("float_percent")
    FLOAT_PERCENT {

        override fun format(value: Double): String = "${value * 100}%"
    };

    abstract fun format(value: Double): String
    override fun invoke(value: Double): String =
        "${if (value < 0) "-" else "+"}${format(value.absoluteValue)}"
}