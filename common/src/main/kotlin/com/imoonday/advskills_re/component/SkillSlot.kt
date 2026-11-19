package com.imoonday.advskills_re.component

import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.enums.*
import com.imoonday.advskills_re.util.*
import net.minecraft.entity.player.*
import net.minecraft.nbt.*
import net.minecraft.text.*

sealed class SkillSlot(
    val index: Int,
    skill: Skill = Skills.EMPTY,
) {

    var skill = skill
        private set
    abstract val type: String
    open val u: Int = (index - 1) * 9
    abstract val v: Int
    val tooltip: Text
        get() = translate("skillSlot.$type", index)

    fun isEmpty() = skill.isEmpty
    fun toNbt(): NbtCompound = NbtCompound().apply {
        putInt("index", index)
        putString("type", this@SkillSlot.type)
        putString("skill", skill.id.toString())
    }

    abstract fun copyWithIndex(index: Int): SkillSlot

    abstract fun canEquip(skill: Skill): Boolean

    fun equip(skill: Skill, callback: (Boolean) -> Unit = {}): Boolean =
        if (this.skill != skill && canEquip(skill)) {
            this.skill = skill
            callback(true)
            true
        } else {
            callback(false)
            false
        }

    fun unequip(callback: (Boolean) -> Unit = {}): Boolean =
        if (skill.isEmpty) {
            callback(false)
            false
        } else {
            skill = Skills.EMPTY
            callback(true)
            true
        }

    fun unequipIf(predicate: (Skill) -> Boolean, callback: (Boolean) -> Unit = {}): Boolean =
        if (predicate(skill)) {
            unequip(callback)
        } else false

    class Generic(index: Int, skill: Skill = Skills.EMPTY) : SkillSlot(index, skill) {

        override val type: String = "generic"
        override val v: Int = 0

        override fun canEquip(skill: Skill): Boolean = true

        override fun copyWithIndex(index: Int): Generic = Generic(index, skill)
    }

    class Active(index: Int, skill: Skill = Skills.EMPTY) : SkillSlot(index, skill) {

        override val type: String = "active"
        override val v: Int = 9
        override fun canEquip(skill: Skill): Boolean =
            SkillType.PASSIVE !in skill.types || skill.isEmpty

        override fun copyWithIndex(index: Int): Active = Active(index, skill)
    }

    class Passive(index: Int, skill: Skill = Skills.EMPTY) : SkillSlot(index, skill) {

        override val type: String = "passive"
        override val v: Int = 9 * 2

        override fun canEquip(skill: Skill): Boolean =
            SkillType.PASSIVE in skill.types || skill.isEmpty

        override fun copyWithIndex(index: Int): Passive = Passive(index, skill)
    }

    companion object {

        val indexTexture = id("textures/gui/index.png")

        fun fromNbt(tag: NbtCompound): SkillSlot {
            val index = tag.getInt("index")
            val type = tag.getString("type")
            val skill = Skills.fromId(tag.getString("skill"))
            return when (type) {
                "active" -> Active(index, skill)
                "passive" -> Passive(index, skill)
                else -> Generic(index, skill)
            }
        }

        fun isValidIndex(player: PlayerEntity, index: Int): Boolean = getSkillContainer(player).getSlot(index) != null
    }
}