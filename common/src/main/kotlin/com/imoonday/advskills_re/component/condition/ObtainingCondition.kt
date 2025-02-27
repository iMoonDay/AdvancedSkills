package com.imoonday.advskills_re.component.condition

import com.google.gson.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.mixin.*
import com.imoonday.advskills_re.util.*
import com.mojang.logging.*
import net.minecraft.entity.player.*
import net.minecraft.item.*
import net.minecraft.nbt.*
import net.minecraft.registry.*
import net.minecraft.text.*
import java.util.function.*
import kotlin.jvm.optionals.*

sealed class ObtainingCondition : Predicate<PlayerEntity> {

    abstract val description: Text

    abstract fun toNbt(): NbtCompound

    abstract fun toJson(): JsonElement

    class PlayerLevel(val playerLevel: Int) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.playerLevel", playerLevel)

        override fun test(player: PlayerEntity): Boolean = player.experienceLevel >= playerLevel

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 1)
            putInt("playerLevel", playerLevel)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("player_level", playerLevel)
        }
    }

    class SkillLevel(val level: Int) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.skillLevel", level)

        override fun test(player: PlayerEntity): Boolean = player.skillLevel >= level

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 2)
            putInt("level", level)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("level", level)
        }
    }

    class SkillCycle(val cycle: Int) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.skillCycle", cycle)

        override fun test(player: PlayerEntity): Boolean = player.skillCycle >= cycle

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 3)
            putInt("cycle", cycle)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("cycle", cycle)
        }
    }

    class HasSkill(val skill: String) : ObtainingCondition() {

        override val description: Text =
            translate("obtainingCondition.hasSkill", Skills.fromIdNullable(skill)?.name ?: skill)

        override fun test(player: PlayerEntity): Boolean =
            player.learnedSkills.any { it.id.toString().equalsOrMatches(skill) }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 4)
            putString("skill", skill)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("skill", skill)
        }
    }

    class HasEnhancement(val skill: String, val enhancement: String, val level: Int? = null) : ObtainingCondition() {

        override val description: Text
            get() {
                val skill = Skills.fromIdNullable(skill)
                val name = skill?.name ?: this.skill
                val enhancement = skill?.getEnhancement(enhancement)?.name ?: enhancement
                return if (level == null) translate("obtainingCondition.hasEnhancement.normal", name, enhancement)
                else translate("obtainingCondition.hasEnhancement.withLevel", name, enhancement, level)
            }

        override fun test(player: PlayerEntity): Boolean {
            val skill = Skills.fromIdNullable(skill) ?: return false
            val enhancement = player.getEnhancement(skill, enhancement) ?: return false
            return enhancement.second.maxLevel >= (level ?: 1)
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 5)
            putString("skill", skill)
            putString("enhancement", enhancement)
            level?.let { putInt("level", it) }
        }

        override fun toJson() = JsonObject().apply {
            addProperty("skill", skill)
            addProperty("enhancement", enhancement)
            level?.let { addProperty("level", it) }
        }
    }

    class WorldDays(val days: Int) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.worldDays", days)

        override fun test(player: PlayerEntity): Boolean = player.world.time / (20 * 60 * 60 * 24) >= days

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 6)
            putInt("days", days)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("days", days)
        }
    }

    class PlayerTag(val tag: String) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.playerTag", tag)

        override fun test(player: PlayerEntity): Boolean =
            player.commandTags.contains(tag) || player.commandTags.any { it.equalsOrMatches(tag) }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 7)
            putString("tag", tag)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("tag", tag)
        }
    }

    class HasItem(val item: String, val count: Int? = null, val slot: Int? = null) : ObtainingCondition() {

        override val description: Text
            get() {
                val item = Registries.ITEM.getOrEmpty(this.item.toIdentifier()).getOrNull()?.name ?: this.item
                return if (count == null) {
                    if (slot == null) translate("obtainingCondition.hasItem.normal", item)
                    else translate("obtainingCondition.hasItem.withSlot", item, slot)
                } else {
                    if (slot == null) translate("obtainingCondition.hasItem.withCount", item, count)
                    else translate("obtainingCondition.hasItem.withCountAndSlot", item, count, slot)
                }
            }

        override fun test(player: PlayerEntity): Boolean {
            val inventory = player.inventory
            return if (slot == null) inventory.containsAny(::matches)
            else matches(inventory.getStack(slot))
        }

        private fun matches(it: ItemStack) =
            Registries.ITEM.getId(it.item).toString().equalsOrMatches(item) && it.count >= (count ?: 1)

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 8)
            putString("item", item)
            count?.let { putInt("count", it) }
            slot?.let { putInt("slot", it) }
        }

        override fun toJson() = JsonObject().apply {
            addProperty("item", item)
            count?.let { addProperty("count", it) }
            slot?.let { addProperty("slot", it) }
        }
    }

    class HasNbt(val nbt: String, val value: String? = null) : ObtainingCondition() {

        override val description: Text =
            if (value == null) translate("obtainingCondition.hasNbt.normal", nbt)
            else translate("obtainingCondition.hasNbt.withValue", nbt, value)

        override fun test(player: PlayerEntity): Boolean {
            var nbt = NbtCompound().apply { player.writeNbt(this) }
            val keys = this.nbt.split(".")
            if (keys.isEmpty()) return false
            keys.dropLast(1).forEach { nbt = nbt.getCompound(it) }
            return if (value == null) nbt.contains(keys.last())
            else nbt.get(keys.last())
                ?.asString()
                ?.equalsOrMatches(value) ?: false
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 9)
            putString("nbt", nbt)
            value?.let { putString("value", it) }
        }

        override fun toJson() = JsonObject().apply {
            addProperty("nbt", nbt)
            value?.let { addProperty("value", it) }
        }
    }

    class Dimension(val dimension: String) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.dimension", dimension)

        override fun test(player: PlayerEntity): Boolean =
            player.world.dimensionKey.value.toString().equalsOrMatches(dimension)

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 10)
            putString("dimension", dimension)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("dimension", dimension)
        }
    }

    class Biome(val biome: String) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.biome", biome)

        override fun test(player: PlayerEntity): Boolean =
            player.world.getBiome(player.blockPos).matches { it.value.toString().equalsOrMatches(biome) }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 11)
            putString("biome", biome)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("biome", biome)
        }
    }

    class GameRule(val rule: String, val value: String) : ObtainingCondition() {

        override val description: Text
            get() {
                val rule = GameRulesAccessor.getRuleTypes().keys
                    .filter { it.name.equalsOrMatches(this.rule) }
                    .takeIf { it.isNotEmpty() }
                    ?.joinToString { Text.translatable(it.translationKey).string } ?: this.rule
                return translate("obtainingCondition.gameRule", rule, value)
            }

        override fun test(player: PlayerEntity): Boolean {
            val gameRules = player.world.gameRules
            return GameRulesAccessor.getRuleTypes().keys.any {
                it.name.equalsOrMatches(rule) && gameRules[it].serialize().equalsOrMatches(value)
            }
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 12)
            putString("rule", rule)
            putString("value", value)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("rule", rule)
            addProperty("value", value)
        }
    }

    class Chunk(val chunkX: Int, val chunkZ: Int) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.chunk", chunkX, chunkZ)

        override fun test(player: PlayerEntity): Boolean =
            player.chunkPos.x == chunkX && player.chunkPos.z == chunkZ

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 13)
            putInt("chunkX", chunkX)
            putInt("chunkZ", chunkZ)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("chunkX", chunkX)
            addProperty("chunkZ", chunkZ)
        }
    }

    class BlockPos(
        val startX: Int, val startY: Int, val startZ: Int,
        val endX: Int, val endY: Int, val endZ: Int
    ) : ObtainingCondition() {

        override val description: Text =
            translate("obtainingCondition.blockPos", startX, startY, startZ, endX, endY, endZ)

        override fun test(player: PlayerEntity): Boolean =
            player.blockX in startX..endX && player.blockY in startY..endY && player.blockZ in startZ..endZ

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 14)
            putInt("startX", startX)
            putInt("startY", startY)
            putInt("startZ", startZ)
            putInt("endX", endX)
            putInt("endY", endY)
            putInt("endZ", endZ)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("startX", startX)
            addProperty("startY", startY)
            addProperty("startZ", startZ)
            addProperty("endX", endX)
            addProperty("endY", endY)
            addProperty("endZ", endZ)
        }
    }

    class Team(val team: String) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.team", team)

        override fun test(player: PlayerEntity): Boolean = player.scoreboardTeam?.name?.equalsOrMatches(team) ?: false

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 15)
            putString("team", team)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("team", team)
        }
    }

    class Permission(val permission: Int) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.permission", permission)

        override fun test(player: PlayerEntity): Boolean = player.hasPermissionLevel(permission)

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 16)
            putInt("permission", permission)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("permission", permission)
        }
    }

    class SkillAmount(val amount: Int) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.skillAmount", amount)

        override fun test(player: PlayerEntity): Boolean = player.skillContainer.skillSize >= amount

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 17)
            putInt("amount", amount)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("amount", amount)
        }
    }

    class PlayerName(val name: String) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.playerName", name)

        override fun test(player: PlayerEntity): Boolean = player.name.string.equalsOrMatches(name)

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 18)
            putString("name", name)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("name", name)
        }
    }

    class Scoreboard(val scoreboard: String, val min: Int, val max: Int) : ObtainingCondition() {

        override val description: Text = if (min == max) {
            translate("obtainingCondition.scoreboard.value", scoreboard, min)
        } else {
            translate("obtainingCondition.scoreboard.range", scoreboard, min, max)
        }

        constructor(scoreboard: String, value: Int) : this(scoreboard, value, value)

        override fun test(player: PlayerEntity): Boolean {
            val scoreboard = player.scoreboard
            val name = player.name.string
            val objective = scoreboard.getObjective(this.scoreboard)
            return scoreboard.playerHasObjective(name, objective)
                && scoreboard.getPlayerScore(name, objective).score in min..max
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 19)
            putString("scoreboard", scoreboard)
            putInt("min", min)
            putInt("max", max)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("scoreboard", scoreboard)
            addProperty("min", min)
            addProperty("max", max)
        }
    }

    companion object {

        private val LOGGER = LogUtils.getLogger()
        private const val NBT_TYPE_KEY = "type"

        fun fromNbt(nbt: NbtCompound): ObtainingCondition? = when (nbt.getInt(NBT_TYPE_KEY)) {
            1 -> PlayerLevel(nbt.getInt("playerLevel"))
            2 -> SkillLevel(nbt.getInt("level"))
            3 -> SkillCycle(nbt.getInt("cycle"))
            4 -> HasSkill(nbt.getString("skill"))
            5 -> HasEnhancement(
                nbt.getString("skill"),
                nbt.getString("enhancement"),
                if (nbt.contains("level")) nbt.getInt("level") else null
            )

            6 -> WorldDays(nbt.getInt("days"))
            7 -> PlayerTag(nbt.getString("tag"))
            8 -> HasItem(
                nbt.getString("item"),
                if (nbt.contains("count")) nbt.getInt("count") else null,
                if (nbt.contains("slot")) nbt.getInt("slot") else null
            )

            9 -> HasNbt(
                nbt.getString("nbt"),
                if (nbt.contains("value")) nbt.getString("value") else null
            )

            10 -> Dimension(nbt.getString("dimension"))
            11 -> Biome(nbt.getString("biome"))
            12 -> GameRule(nbt.getString("rule"), nbt.getString("value"))
            13 -> Chunk(nbt.getInt("chunkX"), nbt.getInt("chunkZ"))
            14 -> BlockPos(
                nbt.getInt("startX"), nbt.getInt("startY"), nbt.getInt("startZ"),
                nbt.getInt("endX"), nbt.getInt("endY"), nbt.getInt("endZ")
            )

            15 -> Team(nbt.getString("team"))
            16 -> Permission(nbt.getInt("permission"))
            17 -> SkillAmount(nbt.getInt("amount"))
            18 -> PlayerName(nbt.getString("name"))
            19 -> Scoreboard(nbt.getString("scoreboard"), nbt.getInt("min"), nbt.getInt("max"))
            else -> null
        }

        fun fromJson(json: JsonObject): ObtainingCondition? {
            try {
                return when {
                    json.has("playerLevel") -> PlayerLevel(json["playerLevel"].asInt)
                    json.has("level") -> SkillLevel(json["level"].asInt)
                    json.has("cycle") -> SkillCycle(json["cycle"].asInt)
                    json.has("skill") -> if (json.has("enhancement")) {
                        HasEnhancement(
                            json["skill"].asString,
                            json["enhancement"].asString,
                            json["level"]?.takeIf { !it.isJsonNull }?.asInt
                        )
                    } else {
                        HasSkill(json["skill"].asString)
                    }

                    json.has("days") -> WorldDays(json["days"].asInt)
                    json.has("tag") -> PlayerTag(json["tag"].asString)
                    json.has("item") -> HasItem(
                        json["item"].asString,
                        json["count"]?.takeIf { !it.isJsonNull }?.asInt,
                        json["slot"]?.takeIf { !it.isJsonNull }?.asInt
                    )

                    json.has("nbt") -> HasNbt(
                        json["nbt"].asString,
                        json["value"]?.takeIf { !it.isJsonNull }?.asString
                    )

                    json.has("dimension") -> Dimension(json["dimension"].asString)
                    json.has("biome") -> Biome(json["biome"].asString)
                    json.has("rule") && json.has("value") -> GameRule(
                        json["rule"].asString,
                        json["value"].asString
                    )

                    json.has("chunkX") && json.has("chunkZ") -> Chunk(
                        json["chunkX"].asInt,
                        json["chunkZ"].asInt
                    )

                    json.has("startX")
                        && json.has("startY")
                        && json.has("startZ")
                        && json.has("endX")
                        && json.has("endY")
                        && json.has("endZ") -> BlockPos(
                        json["startX"].asInt,
                        json["startY"].asInt,
                        json["startZ"].asInt,
                        json["endX"].asInt,
                        json["endY"].asInt,
                        json["endZ"].asInt
                    )

                    json.has("team") -> Team(json["team"].asString)
                    json.has("permission") -> Permission(json["permission"].asInt)
                    json.has("amount") -> SkillAmount(json["amount"].asInt)
                    json.has("name") -> PlayerName(json["name"].asString)
                    json.has("scoreboard") -> if (json.has("value")) {
                        Scoreboard(json["scoreboard"].asString, json["value"].asInt)
                    } else if (json.has("min") || json.has("max")) {
                        Scoreboard(
                            json["scoreboard"].asString,
                            (if (json.has("min")) json["min"] else json["max"]).asInt,
                            (if (json.has("max")) json["max"] else json["min"]).asInt
                        )
                    } else {
                        null
                    }

                    else -> null
                }
            } catch (e: Exception) {
                LOGGER.error("Failed to parse obtaining condition from json: $json", e)
                return null
            }
        }
    }
}