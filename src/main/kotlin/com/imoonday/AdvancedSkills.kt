package com.imoonday

import com.imoonday.config.*
import com.imoonday.init.*
import com.imoonday.network.*
import com.imoonday.skill.*
import com.imoonday.util.*
import net.fabricmc.api.*
import net.minecraft.util.*
import org.slf4j.*

const val MOD_ID = "advanced_skills"
val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

object AdvancedSkills : ModInitializer {

    override fun onInitialize() {
        Config.load()
        Skills.init()
        Channels.register()
        ModCommands.init()
        SkillArgumentType.register()
        ModItemGroups.init()
        ModItems.init()
        ModBlocks.init()
        ModEffects.init()
        ModSounds.init()
        ModEntities.init()
        ModGameRules.init()
        EventHandler.register()
    }

    fun id(name: String): Identifier = Identifier(MOD_ID, name)
}