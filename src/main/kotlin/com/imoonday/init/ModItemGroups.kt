package com.imoonday.init

import com.imoonday.*
import com.imoonday.skill.Skill
import com.imoonday.util.*
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup
import net.minecraft.item.ItemGroup
import net.minecraft.item.Items
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys

object ModItemGroups {

    val ITEM_GROUP_KEY = register("advanced_skills")
    val GROUP: ItemGroup = FabricItemGroup.builder()
        .icon { ModItems.UNIQUE_SKILL_FRUIT.defaultStack ?: Items.BARRIER.defaultStack }
        .displayName(TranslationUtils.translate("key", "category", arrayOf<Any>()))
        .entries { _, entries ->
            ModItems.FRUITS.forEach { entries.add(it) }
            Skill.getValidSkills().mapNotNull { it.item }.forEach { entries.add(it) }
        }
        .build()!!

    fun init() {
        GROUP.register()
    }

    private fun register(id: String): RegistryKey<ItemGroup> {
        return RegistryKey.of(RegistryKeys.ITEM_GROUP, AdvancedSkills.id(id))!!
    }

    private fun ItemGroup.register() = Registry.register(Registries.ITEM_GROUP, ITEM_GROUP_KEY, this)!!
}