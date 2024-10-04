package com.imoonday.skill

import com.imoonday.*
import com.imoonday.util.*
import net.minecraft.client.MinecraftClient
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.text.Text

class EmptySkill : Skill(
    id = AdvancedSkills.id("empty"),
    name = TranslationUtils.translateSkill("empty", "name", arrayOf<Any>()),
    description = Text.empty(),
    rarity = Rarity.USELESS,
    invalid = true
) {

    override fun use(user: ServerPlayerEntity): UseResult = UseResult.fail(Text.empty())

    override fun getItemTooltips(client: MinecraftClient, displayName: Boolean): List<Text> = emptyList()
}