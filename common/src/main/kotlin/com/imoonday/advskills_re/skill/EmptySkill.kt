package com.imoonday.advskills_re.skill

import com.imoonday.advskills_re.skill.config.*
import com.imoonday.advskills_re.util.*
import net.minecraft.server.network.*
import net.minecraft.text.*

class EmptySkill : Skill(
    SkillConfig(
        id = id("empty"),
        name = translateSkill("empty", "name"),
        description = Text.empty(),
        disabled = true,
    )
) {

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.fail(Text.empty())

    override fun getItemTooltips(displayName: Boolean, displayId: Boolean): MutableList<Text> = mutableListOf()

    override fun updateConfig(config: SkillConfig) = Unit

    companion object {

        @JvmStatic
        val INSTANCE by lazy { EmptySkill() }
    }
}