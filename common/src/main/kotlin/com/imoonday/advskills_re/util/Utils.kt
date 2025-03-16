package com.imoonday.advskills_re.util

import com.imoonday.advskills_re.*
import com.imoonday.advskills_re.api.*
import com.imoonday.advskills_re.mixin.*
import dev.architectury.event.*
import net.minecraft.entity.*
import net.minecraft.entity.effect.*
import net.minecraft.nbt.*
import net.minecraft.server.*
import net.minecraft.server.network.*
import net.minecraft.server.world.*
import net.minecraft.text.*
import net.minecraft.util.*
import net.minecraft.util.math.*
import java.awt.*
import java.io.*
import java.nio.file.*
import kotlin.io.path.*
import kotlin.math.*
import kotlin.random.*

fun Color.alpha(alpha: Int): Color = Color(this.red, this.green, this.blue, alpha)

fun Color.alpha(multiplier: Double): Color = alpha((this.alpha * multiplier).toInt())

fun StatusEffectInstance.setDuration(duration: Int) {
    (this as StatusEffectInstanceAccessor).setDuration(duration)
}

val Box.blockPosSequence: Sequence<BlockPos>
    get() {
        val set = mutableSetOf<BlockPos>()
        for (x in floor(minX).toInt()..floor(maxX).toInt()) {
            for (z in floor(minZ).toInt()..floor(maxZ).toInt()) {
                for (y in floor(minY).toInt()..floor(maxY).toInt()) {
                    set.add(BlockPos(x, y, z))
                }
            }
        }
        return set.asSequence()
    }

fun id(name: String): Identifier = Identifier(MOD_ID, name)

fun itemId(name: String): Identifier = id("textures/item/$name.png")

fun Vec3d.toBlockPos(): BlockPos = BlockPos.ofFloored(this)

fun String.toText(): MutableText = Text.literal(this)

fun String.toIdentifier() = Identifier.tryParse(this)

fun Boolean?.toEventResult(): EventResult = EventResult.interrupt(this)

val Entity.horizontalRotationVector: Vec3d
    get() = getRotationVector(0f, yaw)

fun <T> Collection<T>.randomByWeight(
    weightMapper: (T) -> Int,
    defaultValue: T
): T {
    if (isEmpty()) return defaultValue

    val totalWeight = sumOf { weightMapper(it) }

    if (totalWeight <= 0) return defaultValue

    val randomValue = Random.nextInt(totalWeight)

    var currentWeight = 0
    for (item in this) {
        currentWeight += weightMapper(item)
        if (randomValue < currentWeight) {
            return item
        }
    }

    return defaultValue
}

fun <T> Collection<T>.randomByWeight(
    weightMapper: (T) -> Int,
    count: Int,
    defaultValue: T
): List<T> {
    if (count <= 0) return emptyList()
    if (isEmpty()) return List(count) { defaultValue }

    val totalWeight = sumOf { weightMapper(it) }

    if (totalWeight <= 0) return List(count) { defaultValue }

    val weightedItems = map { it to weightMapper(it) }

    val selectedItems = mutableListOf<T>()

    while (selectedItems.size < count && selectedItems.size < size) {
        val randomValue = Random.nextInt(totalWeight)
        var currentWeight = 0

        for ((item, weight) in weightedItems) {
            currentWeight += weight
            if (randomValue < currentWeight && item !in selectedItems) {
                selectedItems.add(item)
                break
            }
        }
    }

    while (selectedItems.size < count) {
        selectedItems.add(defaultValue)
    }

    return selectedItems.toList()
}

fun <T> Collection<T>.toText(
    formatter: (T) -> Text?,
    separator: Text = ", ".toText(),
    prefix: Text = Text.empty(),
    suffix: Text = Text.empty(),
): MutableText {
    var text = prefix.copy()
    if (isEmpty()) return text

    forEachIndexed { i, item ->
        val formattedText = formatter(item)
        if (formattedText != null) {
            text = text.append(formattedText)
            if (i != size - 1) {
                text = text.append(separator)
            }
        } else if (i != size - 1) {
            text.siblings.removeLast()
        }
    }

    return text.append(suffix)
}

fun NbtCompound.clear() = keys.toSet().forEach(::remove)

fun NbtCompound.replaceAll(nbt: NbtCompound?) {
    clear()
    nbt?.let { copyFrom(it) }
}

val Entity.centerPos: Vec3d
    get() = Vec3d(pos.x, pos.y + height / 2, pos.z)

val Entity.wasHorizontalCollision: Boolean
    get() = (this as CollisionRecorder).wasHorizontalCollision()

val Entity.wasVerticalCollision: Boolean
    get() = (this as CollisionRecorder).wasVerticalCollision()

val Entity.wasGroundCollision: Boolean
    get() = (this as CollisionRecorder).wasGroundCollision()

fun Entity.hasMoved(): Boolean = prevX != x || prevY != y || prevZ != z

inline fun <reified T : Number> Number.toNumber(): T = when (T::class) {
    Byte::class -> this.toByte()
    Short::class -> this.toShort()
    Int::class -> this.toInt()
    Long::class -> this.toLong()
    Float::class -> this.toFloat()
    Double::class -> this.toDouble()
    Number::class -> this
    else -> throw IllegalArgumentException("Unsupported type")
} as T

fun ServerWorld.addTask(interval: Int, repeat: Int, task: () -> Boolean) {
    if (repeat <= 0) return
    (this as TaskHandler).addTask(LoopTask(interval, repeat, task))
}

fun ServerWorld.executeAndAddTask(interval: Int, repeat: Int, task: () -> Boolean) {
    if (repeat <= 0) return

    task()
    addTask(interval, repeat - 1, task)
}

fun ServerPlayerEntity.addTask(interval: Int, repeat: Int, task: () -> Boolean) =
    serverWorld.addTask(interval, repeat, task)

fun ServerPlayerEntity.executeAndAddTask(interval: Int, repeat: Int, task: () -> Boolean) =
    serverWorld.executeAndAddTask(interval, repeat, task)

fun Path.listAllFiles(glob: String = "*"): List<Path> = mutableListOf<Path>().apply {
    listDirectoryEntries().forEach {
        if (it.isDirectory()) {
            addAll(it.listAllFiles(glob))
        } else if (glob == "*" || it.name.matches(glob.toRegex())) {
            add(it)
        }
    }
}

val serverConfig: WorldSavePath = WorldSavePath("serverconfig")

val MinecraftServer.serverConfigPath: Path
    get() {
        val serverConfig = getSavePath(serverConfig)
        if (!serverConfig.isDirectory()) {
            try {
                serverConfig.createDirectories()
            } catch (e: IOException) {
                throw RuntimeException(e)
            }
        }
        return serverConfig
    }

fun String.equalsOrMatches(s: String, prefix: String = "/", suffix: String = "/"): Boolean = try {
    this == s
        || s.length > prefix.length + suffix.length
        && s.startsWith(prefix)
        && s.endsWith(suffix)
        && matches(s.removePrefix(prefix).removeSuffix(suffix).toRegex())
} catch (e: Exception) {
    false
}