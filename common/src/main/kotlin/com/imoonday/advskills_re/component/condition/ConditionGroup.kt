package com.imoonday.advskills_re.component.condition

import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*

class ConditionGroup(val conditions: List<List<ObtainingCondition>> = emptyList()) {

    fun toNbt(): NbtList = conditions.toNbtList { list -> list.toNbtList { it.toNbt() } }

    fun copy(): ConditionGroup = ConditionGroup(conditions.map { it.toList() })

    fun test(player: PlayerEntity): Boolean = isEmpty() || conditions.any { list -> list.all { it.test(player) } }

    fun joinToString(): String = conditions.joinToString(" | ") { list ->
        list.joinToString(" & ") { "[${it.description.string}]" }
    }

    fun isEmpty(): Boolean = conditions.isEmpty() || conditions.all { it.isEmpty() }

    fun isNotEmpty(): Boolean = conditions.isNotEmpty() || conditions.any { it.isNotEmpty() }

    class Builder {

        private val conditions = mutableListOf<MutableList<ObtainingCondition>>()
        private var currentList: MutableList<ObtainingCondition>? = null

        fun and(vararg conditions: ObtainingCondition): Builder {
            var list = currentList
            if (list == null) {
                list = next()
            }
            list.addAll(conditions)
            return this
        }

        fun or(): Builder {
            next()
            return this
        }

        private fun next(): MutableList<ObtainingCondition> {
            val list = mutableListOf<ObtainingCondition>()
            conditions.add(list)
            currentList = list
            return list
        }

        fun build(): ConditionGroup = ConditionGroup(conditions.map { it.toList() })
    }

    companion object {

        @JvmStatic
        fun builder(): Builder = Builder()

        @JvmStatic
        fun fromNbt(nbtList: NbtList): ConditionGroup = ConditionGroup(nbtList.mapNotNull { it as? NbtList }
            .map { list ->
                list.mapNotNull { element ->
                    (element as? NbtCompound)?.let { ObtainingCondition.fromNbt(it) }
                }
            })
    }
}