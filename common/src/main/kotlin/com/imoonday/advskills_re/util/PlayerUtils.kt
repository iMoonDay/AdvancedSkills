package com.imoonday.advskills_re.util

import com.imoonday.advskills_re.api.*
import com.imoonday.advskills_re.client.*
import com.imoonday.advskills_re.component.*
import com.imoonday.advskills_re.component.choice.*
import com.imoonday.advskills_re.component.enhancement.*
import com.imoonday.advskills_re.component.param.*
import com.imoonday.advskills_re.config.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.network.*
import com.imoonday.advskills_re.network.c2s.*
import com.imoonday.advskills_re.network.s2c.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.trigger.*
import com.imoonday.advskills_re.util.PlayerUtils.getNextLevelExp
import com.imoonday.advskills_re.util.PlayerUtils.shouldDraw
import net.minecraft.entity.*
import net.minecraft.entity.player.*
import net.minecraft.entity.projectile.*
import net.minecraft.item.*
import net.minecraft.nbt.*
import net.minecraft.network.listener.*
import net.minecraft.network.packet.*
import net.minecraft.network.packet.s2c.play.*
import net.minecraft.particle.*
import net.minecraft.registry.*
import net.minecraft.server.network.*
import net.minecraft.sound.*
import net.minecraft.stat.*
import net.minecraft.text.*
import net.minecraft.util.*
import net.minecraft.util.hit.*
import net.minecraft.util.math.*
import net.minecraft.world.*
import kotlin.Pair
import kotlin.math.*

object PlayerUtils {

    fun getNextLevelExp(level: Int): Int = when {
        level >= 30 -> 112 + (level - 30) * 9
        level >= 15 -> 37 + (level - 15) * 5
        else -> 7 + level * 2
    }

    fun shouldDraw(level: Int): Boolean = when {
        level <= 0 -> false
        level in 1..14 -> level % 5 == 0
        level in 15..29 -> level % 3 == 0
        level in 30..80 -> level % 2 == 0
        else -> true
    }

    fun calculateLevelRequiredForDrawing(currentLevel: Int): Int {
        var level = currentLevel + 1
        while (true) {
            if (level > 100) {
                level -= 100
            }
            if (shouldDraw(level)) {
                return level
            }
            level++
        }
    }
}

fun getData(player: PlayerEntity): PlayerDataComponent = (player as PlayerDataContainer).dataComponent
fun getSkillContainer(player: PlayerEntity): SkillContainer = getData(player).container.also { it.correct(player) }
fun getLearnedSkills(player: PlayerEntity): Set<Skill> = getSkillContainer(player).getAllSkills()

fun PlayerEntity.syncData(force: Boolean = true) {
    if (this is ServerPlayerEntity) {
        if (force) {
            getData(this).sync()
        } else {
            getData(this).dirty = true
        }
    }
}

fun PlayerEntity.resetData() {
    getData(this).reset()
    getData(this).dirty = true
    properties = NbtCompound()
}

fun PlayerEntity.copyDataFrom(other: PlayerEntity) {
    getData(this).readFromNbt(getData(other).toNbt())
}

fun PlayerEntity.getSlot(index: Int): SkillSlot? = getSkillContainer(this).getSlot(index)

fun PlayerEntity.getSlot(slot: SkillSlot): SkillSlot? = getSkillContainer(this).getSlot(slot.index)

fun PlayerEntity.hasLearned(skill: Skill): Boolean = skill in getLearnedSkills(this)

fun PlayerEntity.getCooldown(skill: Skill): Int = getSkillContainer(this).getData(skill)?.cooldown ?: 0

fun PlayerEntity.isCooling(skill: Skill): Boolean = getCooldown(skill) > 0

fun PlayerEntity.startCooling(skill: Skill, cooldown: Int? = null) {
    if (isCooling(skill)) return
    cooldown(skill, cooldown)
}

fun PlayerEntity.cooldown(skill: Skill, cooldown: Int? = null) {
    modifySkillData(skill) {
        var time = skill.applyCooldownEnhancements(this, cooldown ?: skill.cooldown)
        forEachTrigger<CooldownTrigger> { trigger -> time = trigger.getCooldown(this, time) }
        it.cooldown = (if (isCreative) min(20, time) else time).coerceAtLeast(0)
        true
    }
}

fun PlayerEntity.stopCooling(skill: Skill) {
    if (!isCooling(skill)) return
    modifySkillData(skill) {
        it.cooldown = 0
        true
    }
}

fun PlayerEntity.modifyCooldown(skill: Skill, operation: (Int) -> Int) {
    modifySkillData(skill) {
        it.cooldown = skill.applyCooldownEnhancements(this, operation(it.cooldown))
        true
    }
}

fun PlayerEntity.modifySkillData(skill: Skill, operation: (SkillData) -> Boolean): Boolean =
    getSkillContainer(this).getData(skill)?.run {
        val modified = operation(this)
        syncData()
        return modified
    } ?: false

fun PlayerEntity.learn(skill: Skill, toast: Boolean = true, message: Boolean = true): Boolean =
    getSkillContainer(this).learn(skill) { result ->
        if (result) {
            getSkillContainer(this).getEmptySlot(skill)?.equip(skill)
            (this as? ServerPlayerEntity)?.let {
                Channels.LEARN_SKILL_S2C.sendToPlayer(it, LearnSkillS2CPacket(skill, toast))
            }
            if (message) {
                sendMessage(translate("learnSkill.message", skill.formattedName).styled {
                    it.withHoverEvent(
                        HoverEvent(
                            HoverEvent.Action.SHOW_ITEM,
                            HoverEvent.ItemStackContent(skill.item?.defaultStack ?: Items.AIR.defaultStack)
                        )
                    )
                })
                if (hasLearnedAll()) {
                    sendMessage(translate("learnSkill.all"))
                }
            }
        }
        syncData()
    }

fun PlayerEntity.learnAll() {
    if (getSkillContainer(this).getAllSkills().size != Skills.getEnabledSkills().size) {
        getSkillContainer(this).learnAll {
            getSkillContainer(this).getEmptySlot(it)?.equip(it)
        }
        syncData()
    }
    sendMessage(translate("learnSkill.all"))
}

fun PlayerEntity.hasLearnedAll(): Boolean = getLearnedSkills(this).size >= Skills.getEnabledSkills().size

fun PlayerEntity.forget(skill: Skill, message: Boolean = true): Boolean =
    getSkillContainer(this).forget(skill, { result ->
        if (result && message) {
            sendMessage(translate("forgetSkill.message", skill.name).styled {
                it.withHoverEvent(
                    HoverEvent(
                        HoverEvent.Action.SHOW_ITEM,
                        HoverEvent.ItemStackContent(skill.item?.defaultStack ?: Items.AIR.defaultStack)
                    )
                )
            })
        }
        syncData()
    }) { slot, result ->
        if (result && this is ServerPlayerEntity && skill is UnequipTrigger) {
            skill.postUnequipped(this, slot)
        }
    }

fun PlayerEntity.forgetAll() {
    if (getSkillContainer(this).getAllSkills().isNotEmpty()) {
        getSkillContainer(this).forgetAll { slot, skill ->
            if (this is ServerPlayerEntity && skill is UnequipTrigger) {
                skill.postUnequipped(this, slot)
            }
        }
        syncData()
    }
    sendMessage(translate("forgetSkill.all"))
}

fun PlayerEntity.learnRandomly(filter: (Skill) -> Boolean = { true }): Boolean =
    Skills.random { !hasLearned(it) && filter(it) }
        .takeUnless { it.isEmpty }
        ?.let { learn(it) } ?: false

fun PlayerEntity.enhanceRandomly(filter: (Skill, Enhancement) -> Boolean = { _, _ -> true }): Boolean =
    getLearnedSkills(this).flatMap { skill ->
        skill.availableEnhancements
            .filter { getEnhancementLvl(skill, it.id) < it.maxLevel }
            .map { skill to it }
            .filter { filter(it.first, it.second) }
    }.randomOrNull()?.let { enhance(it.first, it.second.id) } ?: false

val PlayerEntity.choiceData: ChoiceData
    get() = getData(this).choiceData

fun ServerPlayerEntity.addChoice() {
    val increment = (levelData.cycle + 1).coerceIn(1, 5)
    choiceData.count += increment
    choiceData.refreshableCount += increment
}

fun PlayerEntity.getChoice(): Choice = choiceData.get()

fun PlayerEntity.refreshSkillChoice(force: Boolean = false) =
    if (this is ServerPlayerEntity) {
        choiceData.refresh(this, force)
        syncData()
    } else {
        Channels.REFRESH_CHOICE_C2S.sendToServer(RefreshChoiceC2SRequest)
    }

fun PlayerEntity.canFreshChoice(): Boolean =
    !choiceData.isEmpty() && Choice.canGenerate(this) && choiceData.refreshableCount > 0

fun PlayerEntity.choose(id: Int): Boolean = when (id) {
    0 -> chooseFirst()
    1 -> chooseSecond()
    2 -> chooseThird()
    else -> false
}

private fun ServerPlayerEntity.choose(index: Int): Boolean {
    if (choiceData.isEmpty()) return false

    val choice = choiceData.get()
    val selected = when (index) {
        0 -> choice.first
        1 -> choice.second
        2 -> choice.third
        else -> return false
    }

    if (selected.isEmpty()) {
        choiceData.correct(this)
        syncData()
        return false
    }

    when (selected) {
        is SkillChoice -> learn(selected.skill)

        is EnhancementChoice -> enhance(selected.skill, selected.enhancementId)

        else -> return false
    }
    choiceData.next(this)
    syncData()
    return true
}

fun PlayerEntity.enhance(skill: Skill, id: String, level: Int? = null): Boolean {
    val enhancement = skill.getEnhancement(id) ?: return false

    getData(skill)?.let {
        val newEnhance = it.enhancements[id] == null
        val newLevel = it.getOrCreateEnhancementData(id, level).run {
            maxLevel = level ?: if (newEnhance) maxLevel else maxLevel + 1
            maxLevel
        }

        if (this is ServerPlayerEntity) {
            val enhancementName = enhancement.name.copy().formatted(Formatting.GREEN)
            val message = if (newEnhance) translate("enhanceSkill.new", skill.formattedName, enhancementName)
            else translate(
                "enhanceSkill.upgrade", skill.formattedName, enhancementName,
                newLevel.toString().toText().formatted(Formatting.AQUA)
            )
            Channels.ENHANCE_SKILL_S2C.sendToPlayer(this, EnhanceSkillS2CPacket(message))
        }
    } ?: return false

    syncData()
    return true
}

fun PlayerEntity.enhanceAll(skill: Skill, sendPacket: Boolean = true): Boolean = getData(skill)?.run {
    skill.availableEnhancements.forEach {
        getOrCreateEnhancementData(it.id, it.maxLevel).maxLevel = it.maxLevel
    }

    if (this@enhanceAll is ServerPlayerEntity && sendPacket) {
        Channels.ENHANCE_SKILL_S2C.sendToPlayer(this@enhanceAll, EnhanceSkillS2CPacket(Text.empty()))
    }
    syncData()
    true
} ?: false

fun PlayerEntity.deEnhance(skill: Skill, id: String): Boolean {
    getData(skill)?.enhancements?.remove(id) ?: return false

    syncData()
    return true
}

fun PlayerEntity.deEnhanceAll(skill: Skill): Boolean = getData(skill)?.run {
    enhancements.clear()
    syncData()
    true
} ?: false

fun PlayerEntity.chooseFirst(): Boolean = if (this is ServerPlayerEntity) choose(0) else {
    Channels.CHOOSE_SKILL_C2S.sendToServer(ChooseSkillC2SRequest(0))
    true
}

fun PlayerEntity.chooseSecond(): Boolean = if (this is ServerPlayerEntity) choose(1) else {
    Channels.CHOOSE_SKILL_C2S.sendToServer(ChooseSkillC2SRequest(1))
    true
}

fun PlayerEntity.chooseThird(): Boolean = if (this is ServerPlayerEntity) choose(2) else {
    Channels.CHOOSE_SKILL_C2S.sendToServer(ChooseSkillC2SRequest(2))
    true
}

val PlayerEntity.equippedSkills: List<Skill>
    get() = getSkillContainer(this).getAllSlots().map { it.skill }

fun PlayerEntity.hasEquipped(skill: Skill): Boolean = skill in equippedSkills

fun PlayerEntity.equip(skill: Skill): Boolean =
    getSkillContainer(this).getEmptySlot(skill)?.let { equip(skill, it.index) } ?: false

fun PlayerEntity.equip(skill: Skill, slot: SkillSlot): Boolean = equip(skill, slot.index)

fun PlayerEntity.equip(skill: Skill, index: Int): Boolean {
    if (world.isClient) {
        Channels.EQUIP_SKILL_C2S.sendToServer(EquipSkillC2SRequest(index, skill))
        return true
    } else if (this is ServerPlayerEntity) {
        if (skill.disabled && !skill.isEmpty) return false
        if (!skill.disabled && !hasLearned(skill)) return false
        val slot = getSkillContainer(this).getSlot(index) ?: return false
        if (slot.skill == skill || !slot.canEquip(skill)) return false
        val original = slot.skill
        var move = false
        if (!skill.disabled) getSkillContainer(this).getSlot(skill)?.let { it.unequip { move = true } }
        if (!move) {
            if (skill.disabled) {
                if (SkillChangeEvents.UNEQUIPPED.invoker().onUnequipped(this, slot, original).isFalse) {
                    syncData()
                    return false
                }
            } else if (SkillChangeEvents.UNEQUIPPED.invoker().onUnequipped(this, slot, original).isFalse
                || SkillChangeEvents.EQUIPPED.invoker().onEquipped(this, slot, skill).isFalse
            ) {
                syncData()
                return false
            }
        }
        slot.equip(skill) { syncData() }
        if (!move) {
            if (skill.disabled) {
                SkillChangeEvents.POST_UNEQUIPPED.invoker().postUnequipped(this, slot, original)
            } else {
                SkillChangeEvents.POST_EQUIPPED.invoker().postEquipped(this, slot, skill)
                if (!original.disabled) SkillChangeEvents.POST_UNEQUIPPED.invoker()
                    .postUnequipped(this, slot, original)
            }
        }
        syncData()
        return true
    }
    return false
}

fun PlayerEntity.getSkill(slot: Int) = getSkillContainer(this).getSlot(slot)?.skill ?: Skills.EMPTY

fun PlayerEntity.getSkill(slot: SkillSlot) = getSkillContainer(this).getSlot(slot.index)?.skill ?: Skills.EMPTY

var PlayerEntity.skillExp: Int
    get() {
        updateLevel()
        return levelData.experience
    }
    set(value) {
        levelData.experience = value
        updateLevel()
        syncData()
    }
var PlayerEntity.skillLevel: Int
    get() {
        updateCycle()
        return levelData.level
    }
    set(value) {
        levelData.level = value
        updateCycle()
        syncData()
    }
var PlayerEntity.skillCycle: Int
    get() {
        updateCycle()
        return levelData.cycle
    }
    set(value) {
        levelData.cycle = value
        syncData()
    }
val PlayerEntity.levelData: SkillLevelData
    get() = getData(this).level

private fun PlayerEntity.updateLevel() {
    updateCycle()
    var needed: Int
    var added = false
    while (levelData.experience >= getNextLevelExp(levelData.level).also { needed = it }) {
        levelData.experience -= needed
        levelData.level++
        updateCycle()
        if (shouldDraw(levelData.level) && this is ServerPlayerEntity) {
            addChoice()
            added = true
        }
    }
    if (added && this is ServerPlayerEntity) {
        if (Choice.canGenerate(this)) {
            sendMessage(translate("skillLevel.addChoice.${if (hasLearnedAll()) "enhance" else "learn"}"))
            playSound(SoundEvents.ENTITY_PLAYER_LEVELUP)
        }
        syncData()
    }
}

private fun PlayerEntity.updateCycle() {
    while (levelData.level > 100) {
        levelData.level -= 101
        levelData.cycle++
    }
}

val PlayerEntity.usingSkills: Set<Skill>
    get() = getSkillContainer(this).getAllSkills { _, data -> data.using }

fun PlayerEntity.startUsing(skill: Skill, data: NbtCompound? = null): Boolean {
    if (skill in usingSkills) return false
    if (skill.disabled) return false
    getData(skill)?.apply {
        using = true
        usedTime = 0
        this.activeData.replaceAll(data)
    }
    syncData()
    return true
}

fun PlayerEntity.stopUsing(skill: Skill): Boolean {
    if (skill !in usingSkills) return false
    stop(skill)
    syncData()
    return true
}

private fun PlayerEntity.stop(skill: Skill) {
    getData(skill)?.apply {
        using = false
        activeData.clear()
        SkillTriggerHandler.postStop(this@stop)
    }
}

fun PlayerEntity.toggleUsing(skill: Skill, data: NbtCompound? = null): Boolean =
    if (skill in usingSkills) {
        stopUsing(skill)
        false
    } else startUsing(skill, data)

fun PlayerEntity.isUsing(skill: Skill) = skill in usingSkills

fun PlayerEntity.stopAndCooldown(skill: Skill, cooldown: Int? = null) {
    if (skill in usingSkills) {
        stop(skill)
    }
    if (!isCooling(skill)) {
        cooldown(skill, cooldown)
    } else {
        syncData()
    }
}

fun PlayerEntity.getUsedTime(skill: Skill): Int = getData(skill)?.usedTime ?: 0

fun PlayerEntity.modifyUsedTime(skill: Skill, operation: (Int) -> Int) {
    getData(skill)?.usedTime = operation(getUsedTime(skill))
    syncData()
}

fun PlayerEntity.resetUsedTime(skill: Skill) {
    modifyUsedTime(skill) { 0 }
    syncData()
}

fun PlayerEntity.getActiveData(skill: Skill): NbtCompound? = getData(skill)?.activeData

fun PlayerEntity.getPersistentData(skill: Skill): NbtCompound? = getData(skill)?.persistentData

fun PlayerEntity.clearPersistentData(skill: Skill) {
    modifySkillData(skill) {
        it.persistentData.clear()
        true
    }
}

fun PlayerEntity.getData(skill: Skill): SkillData? = getSkillContainer(this).getData(skill)

fun PlayerEntity.isCharging(skill: Skill): Boolean = skill is LongPressTrigger && isUsing(skill)

fun PlayerEntity.getEnhancements(skill: Skill): Map<Enhancement, EnhancementData> =
    getData(skill)?.run {
        skill.availableEnhancements.mapNotNull {
            enhancements[it.id]?.run { it to this }
        }.toMap()
    } ?: emptyMap()

fun PlayerEntity.getEnhancements(skill: Skill, param: Parameter): Map<Enhancement, EnhancementData> =
    getEnhancements(skill).filterKeys { param.enhancements.contains(it.id) }

fun PlayerEntity.getEnhancement(skill: Skill, id: String): Pair<Enhancement, EnhancementData>? =
    getData(skill)?.let {
        skill.getEnhancement(id)?.run {
            it.enhancements[id]?.let { this to it }
        }
    }

fun PlayerEntity.getCurrentEnhancementLvl(skill: Skill, id: String): Int =
    getEnhancement(skill, id)?.second?.currentLevel ?: 0

fun PlayerEntity.getEnhancementLvl(skill: Skill, id: String): Int =
    getData(skill)?.enhancements?.get(id)?.maxLevel ?: 0

fun PlayerEntity.isMaxEnhancement(skill: Skill, id: String): Boolean =
    getEnhancement(skill, id)?.let { it.second.maxLevel >= it.first.maxLevel } ?: false

fun PlayerEntity.canLearn(skill: Skill): Boolean =
    !skill.disabled && !skill.isEmpty
        && !hasLearned(skill)
        && skill.drawable && skill.weight > 0
        && skill.config.conditions.test(this)

fun PlayerEntity.canEnhance(skill: Skill, id: String): Boolean {
    val enhancement = skill.getEnhancement(id) ?: return false
    return !skill.disabled && !skill.isEmpty && hasLearned(skill)
        && !isMaxEnhancement(skill, id)
        && (getEnhancement(skill, id)?.second?.let { enhancement.weight.getWeight(it.maxLevel + 1) }
        ?: enhancement.weight.getWeight(1)) > 0
        && enhancement.conditions.test(this)
}

fun PlayerEntity.addEnhancement(skill: Skill, id: String): Boolean =
    modifySkillData(skill) {
        if (skill.hasEnhancement(id)) {
            val enhancements = it.enhancements
            if (enhancements.containsKey(id)) {
                false
            } else {
                it.getOrCreateEnhancementData(id)
                true
            }
        } else {
            false
        }
    }

fun PlayerEntity.removeEnhancement(skill: Skill, id: String): Boolean =
    getData(skill)?.enhancements?.remove(id) != null

var ServerPlayerEntity.lastDamagedTime: Long
    get() = properties.getLong("lastDamagedTime")
    set(value) {
        properties.putLong("lastDamagedTime", value)
        syncProperties()
    }
var ServerPlayerEntity.lastBounceTime: Long
    get() = properties.getLong("lastBounceTime")
    set(value) {
        properties.putLong("lastBounceTime", value)
        syncProperties()
    }

fun ServerPlayerEntity.onDamage() {
    if (equippedSkills.none { it is BounceTrigger }) return
    lastDamagedTime = System.currentTimeMillis()
    val l = lastDamagedTime - lastBounceTime
    if (l < 1000) {
        sendMessage(translate("bounce.early", (l / 1000.0).toString()), true)
        lastBounceTime = 0
        lastDamagedTime = 0
    }
}

fun PlayerEntity.raycastVisualBlock(maxDistance: Double): HitResult =
    raycastBlock(maxDistance, RaycastContext.ShapeType.VISUAL)

fun PlayerEntity.raycastBlock(
    maxDistance: Double,
    shapeType: RaycastContext.ShapeType = RaycastContext.ShapeType.COLLIDER
): HitResult {
    val vec3d: Vec3d = getCameraPosVec(0f)
    val vec3d2: Vec3d = getRotationVec(0f)
    val vec3d3 = vec3d.add(vec3d2.x * maxDistance, vec3d2.y * maxDistance, vec3d2.z * maxDistance)
    return world.raycast(
        RaycastContext(
            vec3d,
            vec3d3,
            shapeType,
            RaycastContext.FluidHandling.NONE,
            this
        )
    )
}

inline fun <reified T : SkillTrigger> PlayerEntity.getTriggers(): List<T> =
    equippedSkills.filterIsInstance<T>()

inline fun <reified T : SkillTrigger> PlayerEntity.forEachTrigger(
    filter: (T) -> Boolean = { true },
    action: (T) -> Unit
) = getTriggers<T>().filter(filter).forEach(action)

inline fun <reified T : SkillTrigger> PlayerEntity.anyTrigger(mapper: (T) -> Boolean): Boolean =
    getTriggers<T>().map(mapper).any { it }

inline fun <reified T : SkillTrigger> PlayerEntity.allTriggers(mapper: (T) -> Boolean): Boolean =
    getTriggers<T>().map(mapper).all { it }

inline fun <reified T : SkillTrigger, R> PlayerEntity.foldTriggers(
    initial: R,
    operation: (acc: R, trigger: T) -> R
): R = getTriggers<T>().fold(initial, operation)

/**
 * @return The angle between the player and the given position, between 0 to π
 * */
fun PlayerEntity.calculateAngle(pos: Vec3d): Double {
    val vectorX = pos.x - x
    val vectorY = pos.y - eyeY
    val vectorZ = pos.z - z
    val vector = rotationVector.normalize()
    val pitchRadians = Math.toRadians(pitch.toDouble())
    val adjustedY = vectorY - tan(pitchRadians)
    val adjustedMagnitude = sqrt(vectorX.pow(2) + adjustedY.pow(2) + vectorZ.pow(2))
    val adjustedProduct = vectorX * vector.x + adjustedY * vector.y + vectorZ * vector.z
    val adjustedAngle = acos(adjustedProduct / adjustedMagnitude)
    return adjustedAngle
}

fun PlayerEntity.raycastLivingEntity(distance: Double): EntityHitResult? =
    raycastAllLivingEntities(distance, limit = 1).firstOrNull()

fun PlayerEntity.raycastAllLivingEntities(
    distance: Double,
    filter: (LivingEntity) -> Boolean = { true },
    limit: Int? = null
): List<EntityHitResult> {
    val cameraPos = getCameraPosVec(0f)
    val entities: MutableList<LivingEntity> = mutableListOf()
    val result: MutableList<EntityHitResult> = mutableListOf()
    while (limit == null || entities.size < limit) {
        ProjectileUtil.raycast(
            this,
            cameraPos,
            cameraPos.add(rotationVector.multiply(distance)),
            boundingBox.stretch(rotationVector.multiply(distance)),
            { !it.isSpectator && it.isAlive && it.isLiving && it is LivingEntity && it !in entities && filter(it) },
            distance * distance
        )?.takeUnless { it.type == HitResult.Type.MISS }?.let {
            entities += it.entity as LivingEntity
            result += it
        } ?: break
    }
    return result
}

fun PlayerEntity.sendPacket(packet: Packet<out PacketListener>) = if (this is ServerPlayerEntity) {
    networkHandler.sendPacket(packet)
} else {
    ClientUtils.sendToServer(packet)
}

fun ServerPlayerEntity.spawnParticles(
    type: ParticleEffect,
    force: Boolean,
    pos: Vec3d,
    count: Int,
    deltaX: Double,
    deltaY: Double,
    deltaZ: Double,
    speed: Double,
) {
    if (force) {
        val particleS2CPacket = ParticleS2CPacket(
            type, true,
            pos.x, pos.y, pos.z,
            deltaX.toFloat(), deltaY.toFloat(), deltaZ.toFloat(),
            speed.toFloat(), count
        )
        serverWorld.players.forEach {
            serverWorld.sendToPlayerIfNearby(it, true, pos.x, pos.y, pos.z, particleS2CPacket)
        }
    } else {
        serverWorld.spawnParticles(type, pos.x, pos.y, pos.z, count, deltaX, deltaY, deltaZ, speed)
    }
}

fun ServerPlayerEntity.playSound(sound: SoundEvent) = world.playSound(null, blockPos, sound, SoundCategory.PLAYERS)

fun ServerPlayerEntity.updateVelocity() = sendPacket(EntityVelocityUpdateS2CPacket(this))

fun PlayerEntity.addSkillExp(experience: Int) {
    var amount = experience
    val multiplier = WorldConfig.get().skillXpMultiplier ?: GlobalConfig.get().worldConfig.skillXpMultiplier
    if (multiplier != null && multiplier != 1.0) {
        amount = ceil(experience * multiplier).toInt()
    }
    skillExp += amount
}

fun PlayerEntity.hasAdvancement(id: Identifier): Boolean {
    return if (this is ServerPlayerEntity) {
        val advancement = server.advancementLoader[id] ?: return false
        advancementTracker.getProgress(advancement).isDone
    } else {
        ClientUtils.hasAdvancement(id)
    }
}

fun PlayerEntity.getStat(type: Identifier, id: Identifier): Int {
    val statType: StatType<Any?> = (Registries.STAT_TYPE[type] ?: return 0) as StatType<Any?>
    val obj = statType.registry.get(id)
    if (obj == null || !statType.hasStat(obj)) return 0
    val stat = statType.getOrCreateStat(obj)
    return if (this is ServerPlayerEntity) {
        statHandler.getStat(stat)
    } else {
        ClientUtils.getStat(stat)
    }
}