package com.imoonday.advskills_re.component.condition

import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*

class ConditionGroup(val conditions: List<List<ObtainingCondition>> = emptyList()) {

    fun toNbt(): NbtList = conditions.toNbtList { list -> list.toNbtList { it.toNbt() } }

    fun copy(): ConditionGroup = ConditionGroup(conditions.map { it.toList() })

    fun test(player: PlayerEntity): Boolean = conditions.any { list -> list.all { it.test(player) } }

    fun joinToString(): String = conditions.joinToString(" | ") { list ->
        list.joinToString(" & ") { "[${it.description.string}]" }
    }

    fun isEmpty(): Boolean = conditions.isEmpty() || conditions.all { it.isEmpty() }

    fun isNotEmpty(): Boolean = conditions.isNotEmpty() || conditions.any { it.isNotEmpty() }

    companion object {

        @JvmStatic
        fun create(block: MutableList<MutableList<ObtainingCondition>>.() -> Unit): ConditionGroup {
            val conditions = mutableListOf<MutableList<ObtainingCondition>>().apply(block)
            return ConditionGroup(conditions.map { it.toList() })
        }

        @JvmStatic
        fun fromNbt(nbtList: NbtList): ConditionGroup = ConditionGroup(nbtList.mapNotNull { it as? NbtList }
            .map { list ->
                list.mapNotNull { element ->
                    (element as? NbtCompound)?.let { ObtainingCondition.fromNbt(it) }
                }
            })
    }
}