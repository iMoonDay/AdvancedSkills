package com.imoonday.advskills_re.component.condition

import com.google.gson.*
import com.imoonday.advskills_re.component.condition.ObtainingCondition.Companion.getRangedInt
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.mixin.*
import com.imoonday.advskills_re.util.*
import com.mojang.logging.*
import net.minecraft.entity.player.*
import net.minecraft.item.*
import net.minecraft.nbt.*
import net.minecraft.registry.*
import net.minecraft.stat.*
import net.minecraft.text.*
import java.util.function.*
import kotlin.jvm.optionals.*

sealed class ObtainingCondition : Predicate<PlayerEntity> {

    abstract val description: Text

    abstract fun toNbt(): NbtCompound

    abstract fun toJson(): JsonElement

    class PlayerLevel(val playerLevel: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.playerLevel", playerLevel)

        override fun test(player: PlayerEntity): Boolean = player.experienceLevel inRange playerLevel

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 1)
            playerLevel.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("player_level", playerLevel.toString())
        }
    }

    class SkillLevel(val level: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.skillLevel", level)

        override fun test(player: PlayerEntity): Boolean = player.skillLevel inRange level

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 2)
            level.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("level", level.toString())
        }
    }

    class SkillCycle(val cycle: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.skillCycle", cycle)

        override fun test(player: PlayerEntity): Boolean = player.skillCycle inRange cycle

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 3)
            cycle.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("cycle", cycle.toString())
        }
    }

    class HasSkill(val skill: String) : ObtainingCondition() {

        override val description: Text =
            translate("obtainingCondition.hasSkill", Skills.fromIdNullable(skill)?.name ?: skill)

        override fun test(player: PlayerEntity): Boolean =
            getLearnedSkills(player).any { it.id.toString().equalsOrMatches(skill) }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 4)
            putString("skill", skill)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("skill", skill)
        }
    }

    class HasEnhancement(val skill: String, val enhancement: String, val level: RangedInt? = null) :
        ObtainingCondition() {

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
            return enhancement.second.maxLevel inRange (level ?: RangedInt(1))
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 5)
            putString("skill", skill)
            putString("enhancement", enhancement)
            level?.let { put("level", it.writeNbt()) }
        }

        override fun toJson() = JsonObject().apply {
            addProperty("skill", skill)
            addProperty("enhancement", enhancement)
            level?.let { addProperty("level", it.toString()) }
        }
    }

    class WorldDays(val days: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.worldDays", days)

        override fun test(player: PlayerEntity): Boolean = player.world.time / (20 * 60 * 60 * 24) inRange days

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 6)
            days.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("days", days.toString())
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

    class HasItem(val item: String, val count: RangedInt? = null, val slot: Int? = null) : ObtainingCondition() {

        private val isTag: Boolean = item.startsWith("#")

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

        private fun matches(stack: ItemStack) =
            if (isTag) stack.streamTags().anyMatch { it.id.toString().equalsOrMatches(item) }
            else Registries.ITEM.getId(stack.item).toString().equalsOrMatches(item)
                && stack.count inRange (count ?: RangedInt(1))

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 8)
            putString("item", item)
            count?.let { put("count", it.writeNbt()) }
            slot?.let { putInt("slot", it) }
        }

        override fun toJson() = JsonObject().apply {
            addProperty("item", item)
            count?.let { addProperty("count", it.toString()) }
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

    class Chunk(val chunkX: RangedInt, val chunkZ: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.chunk", chunkX, chunkZ)

        override fun test(player: PlayerEntity): Boolean =
            player.chunkPos.x inRange chunkX && player.chunkPos.z inRange chunkZ

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 13)
            put("chunkX", chunkX.writeNbt())
            put("chunkZ", chunkZ.writeNbt())
        }

        override fun toJson() = JsonObject().apply {
            addProperty("chunkX", chunkX.toString())
            addProperty("chunkZ", chunkZ.toString())
        }
    }

    class BlockPos(
        val x: RangedInt, val y: RangedInt, val z: RangedInt
    ) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.blockPos", x, y, z)

        override fun test(player: PlayerEntity): Boolean =
            player.blockX inRange x && player.blockY inRange y && player.blockZ inRange z

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 14)
            put("x", x.writeNbt())
            put("y", y.writeNbt())
            put("z", z.writeNbt())
        }

        override fun toJson() = JsonObject().apply {
            addProperty("x", x.toString())
            addProperty("y", y.toString())
            addProperty("z", z.toString())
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

    class SkillAmount(val amount: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.skillAmount", amount)

        override fun test(player: PlayerEntity): Boolean = getSkillContainer(player).skillSize inRange amount

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 17)
            amount.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("amount", amount.toString())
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

    class Scoreboard(val scoreboard: String, val value: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.scoreboard.value", scoreboard, value)

        override fun test(player: PlayerEntity): Boolean {
            val scoreboard = player.scoreboard
            val name = player.name.string
            val objective = scoreboard.getObjective(this.scoreboard)
            return scoreboard.playerHasObjective(name, objective)
                && scoreboard.getPlayerScore(name, objective).score inRange value
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 19)
            putString("scoreboard", scoreboard)
            value.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("scoreboard", scoreboard)
            addProperty("value", value.toString())
        }
    }

    class Advancement(val advancement: String) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.achievement", advancement)

        override fun test(player: PlayerEntity): Boolean {
            return player.hasAdvancement(advancement.toIdentifier() ?: return false)
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 20)
            putString("achievement", advancement)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("achievement", advancement)
        }
    }

    class Stat(val statType: String, val id: String, val value: RangedInt) : ObtainingCondition() {

        override val description: Text
            get() {
                val key = getStatTranslationKey()
                return if (key == null) {
                    translate("obtainingCondition.stat.normal", statType, id, value)
                } else {
                    translate("obtainingCondition.stat.withName", Text.translatable(key), value)
                }
            }

        override fun test(player: PlayerEntity): Boolean {
            val type = statType.toIdentifier() ?: return false
            val id = id.toIdentifier() ?: return false
            return player.getStat(type, id) inRange value
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 21)
            putString("stat", statType)
            putString("id", id)
            value.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("stat", statType)
            addProperty("id", id)
            addProperty("value", value.toString())
        }

        private fun getStatTranslationKey(): String? {
            val type = statType.toIdentifier() ?: return null
            val id = id.toIdentifier() ?: return null
            val statType: StatType<Any?> = (Registries.STAT_TYPE[type] ?: return null) as StatType<Any?>
            val obj = statType.registry.get(id)
            if (obj == null || !statType.hasStat(obj)) return null
            val stat = statType.getOrCreateStat(obj)
            return net.minecraft.stat.Stat.getName(statType, stat)
        }
    }

    class DayTime(val time: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.dayTime", time)

        override fun test(player: PlayerEntity): Boolean = player.world.timeOfDay inRange time

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 22)
            time.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("time", time.toString())
        }
    }

    class HasStatusEffect(val effect: String, val duration: RangedInt? = null, val level: RangedInt? = null) :
        ObtainingCondition() {

        override val description: Text
            get() {
                val id = effect.toIdentifier()
                val name = Registries.STATUS_EFFECT.get(id)?.name ?: effect
                return if (level == null) {
                    if (duration == null) translate("obtainingCondition.hasStatusEffect.normal", name)
                    else translate("obtainingCondition.hasStatusEffect.withDuration", name, duration)
                } else if (duration == null) {
                    translate("obtainingCondition.hasStatusEffect.withLevel", name, level)
                } else {
                    translate("obtainingCondition.hasStatusEffect.withDurationAndLevel", name, duration, level)
                }
            }

        override fun test(player: PlayerEntity): Boolean {
            val id = effect.toIdentifier()
            val effect = Registries.STATUS_EFFECT.get(id) ?: return false
            val statusEffect = player.getStatusEffect(effect)
            return statusEffect != null
                && (duration == null || statusEffect.duration inRange duration)
                && (level == null || statusEffect.amplifier inRange level)
        }

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 23)
            putString("effect", effect)
            duration?.let { put("duration", it.writeNbt()) }
            level?.let { put("level", it.writeNbt()) }
        }

        override fun toJson() = JsonObject().apply {
            addProperty("effect", effect)
            duration?.let { addProperty("duration", it.toString()) }
            level?.let { addProperty("level", it.toString()) }
        }
    }

    class PlayerHealth(val health: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.playerHealth", health)

        override fun test(player: PlayerEntity): Boolean = player.health inRange health

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 24)
            health.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("health", health.toString())
        }
    }

    class PlayerFood(val food: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.playerFood", food)

        override fun test(player: PlayerEntity): Boolean = player.hungerManager.foodLevel inRange food

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 25)
            food.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("food", food.toString())
        }
    }

    class PlayerSaturation(val saturation: RangedInt) : ObtainingCondition() {

        override val description: Text = translate("obtainingCondition.playerSaturation", saturation)

        override fun test(player: PlayerEntity): Boolean = player.hungerManager.saturationLevel inRange saturation

        override fun toNbt() = NbtCompound().apply {
            putInt(NBT_TYPE_KEY, 26)
            saturation.writeNbt(this)
        }

        override fun toJson() = JsonObject().apply {
            addProperty("saturation", saturation.toString())
        }
    }

    companion object {

        private val LOGGER = LogUtils.getLogger()
        private const val NBT_TYPE_KEY = "type"

        fun fromNbt(nbt: NbtCompound): ObtainingCondition? = when (nbt.getInt(NBT_TYPE_KEY)) {
            1 -> PlayerLevel(nbt.getRangedInt("playerLevel"))
            2 -> SkillLevel(nbt.getRangedInt("level"))
            3 -> SkillCycle(nbt.getRangedInt("cycle"))
            4 -> HasSkill(nbt.getString("skill"))
            5 -> HasEnhancement(
                nbt.getString("skill"),
                nbt.getString("enhancement"),
                if (nbt.contains("level")) nbt.getRangedInt("level") else null
            )

            6 -> WorldDays(nbt.getRangedInt("days"))
            7 -> PlayerTag(nbt.getString("tag"))
            8 -> HasItem(
                nbt.getString("item"),
                if (nbt.contains("count")) nbt.getRangedInt("count") else null,
                if (nbt.contains("slot")) nbt.getInt("slot") else null
            )

            9 -> HasNbt(
                nbt.getString("nbt"),
                if (nbt.contains("value")) nbt.getString("value") else null
            )

            10 -> Dimension(nbt.getString("dimension"))
            11 -> Biome(nbt.getString("biome"))
            12 -> GameRule(nbt.getString("rule"), nbt.getString("value"))
            13 -> Chunk(nbt.getRangedInt("chunkX"), nbt.getRangedInt("chunkZ"))
            14 -> BlockPos(
                nbt.getRangedInt("x"),
                nbt.getRangedInt("y"),
                nbt.getRangedInt("z")
            )

            15 -> Team(nbt.getString("team"))
            16 -> Permission(nbt.getInt("permission"))
            17 -> SkillAmount(nbt.getRangedInt("amount"))
            18 -> PlayerName(nbt.getString("name"))
            19 -> Scoreboard(nbt.getString("scoreboard"), nbt.getRangedInt("value"))
            20 -> Advancement(nbt.getString("achievement"))
            21 -> Stat(nbt.getString("stat"), nbt.getString("id"), nbt.getRangedInt("value"))
            22 -> DayTime(nbt.getRangedInt("time"))
            23 -> HasStatusEffect(
                nbt.getString("effect"),
                if (nbt.contains("duration")) nbt.getRangedInt("duration") else null,
                if (nbt.contains("level")) nbt.getRangedInt("level") else null
            )

            24 -> PlayerHealth(nbt.getRangedInt("health"))
            25 -> PlayerFood(nbt.getRangedInt("food"))
            26 -> PlayerSaturation(nbt.getRangedInt("saturation"))

            else -> null
        }

        private fun NbtCompound.getRangedInt(key: String) = RangedInt.fromNbt(getCompound(key))

        fun fromJson(json: JsonObject): ObtainingCondition? {
            try {
                return when {
                    json.has("playerLevel") -> PlayerLevel(json.getRangedInt("playerLevel"))
                    json.has("level") -> SkillLevel(json.getRangedInt("level"))
                    json.has("cycle") -> SkillCycle(json.getRangedInt("cycle"))
                    json.has("skill") -> if (json.has("enhancement")) {
                        HasEnhancement(
                            json["skill"].asString,
                            json["enhancement"].asString,
                            if (json.has("level")) json.getRangedInt("level") else null
                        )
                    } else {
                        HasSkill(json["skill"].asString)
                    }

                    json.has("days") -> WorldDays(json.getRangedInt("days"))
                    json.has("tag") -> PlayerTag(json["tag"].asString)
                    json.has("item") -> HasItem(
                        json["item"].asString,
                        if (json.has("count")) json.getRangedInt("count") else null,
                        if (json.has("slot")) json["slot"].asInt else null
                    )

                    json.has("nbt") -> HasNbt(
                        json["nbt"].asString,
                        if (json.has("value")) json["value"].asString else null
                    )

                    json.has("dimension") -> Dimension(json["dimension"].asString)
                    json.has("biome") -> Biome(json["biome"].asString)
                    json.has("rule") && json.has("value") -> GameRule(
                        json["rule"].asString,
                        json["value"].asString
                    )

                    json.has("chunkX") && json.has("chunkZ") -> Chunk(
                        json.getRangedInt("chunkX"),
                        json.getRangedInt("chunkZ")
                    )

                    json.has("x")
                        && json.has("y")
                        && json.has("z") -> BlockPos(
                        json.getRangedInt("x"),
                        json.getRangedInt("y"),
                        json.getRangedInt("z")
                    )

                    json.has("team") -> Team(json["team"].asString)
                    json.has("permission") -> Permission(json["permission"].asInt)
                    json.has("amount") -> SkillAmount(json.getRangedInt("amount"))
                    json.has("name") -> PlayerName(json["name"].asString)
                    json.has("scoreboard") -> Scoreboard(json["scoreboard"].asString, json.getRangedInt("value"))
                    json.has("advancement") -> Advancement(json["advancement"].asString)
                    json.has("stat") && json.has("id") ->
                        Stat(json["stat"].asString, json["id"].asString, json.getRangedInt("value"))

                    json.has("time") -> DayTime(json.getRangedInt("time"))
                    json.has("effect") -> HasStatusEffect(
                        json["effect"].asString,
                        if (json.has("duration")) json.getRangedInt("duration") else null,
                        if (json.has("level")) json.getRangedInt("level") else null
                    )

                    json.has("health") -> PlayerHealth(json.getRangedInt("health"))
                    json.has("food") -> PlayerFood(json.getRangedInt("food"))
                    json.has("saturation") -> PlayerSaturation(json.getRangedInt("saturation"))

                    else -> null
                }
            } catch (e: Exception) {
                LOGGER.error("Failed to parse obtaining condition from json: $json", e)
                return null
            }
        }

        private fun JsonObject.getRangedInt(key: String): RangedInt =
            if (has(key)) RangedInt.parse(this[key].asString)
            else RangedInt()
    }
}