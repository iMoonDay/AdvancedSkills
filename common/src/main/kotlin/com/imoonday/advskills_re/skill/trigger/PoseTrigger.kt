package com.imoonday.advskills_re.skill.trigger

import net.minecraft.entity.*
import net.minecraft.entity.player.*

interface PoseTrigger : SkillTrigger {

    fun getPose(player: PlayerEntity): EntityPose? = null
}