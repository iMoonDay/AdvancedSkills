package com.imoonday.util

import com.imoonday.*
import com.imoonday.mixin.*
import net.fabricmc.fabric.api.client.keybinding.v1.*
import net.minecraft.client.*
import net.minecraft.client.gui.*
import net.minecraft.client.option.*
import net.minecraft.client.util.*
import net.minecraft.entity.effect.*
import net.minecraft.text.*
import net.minecraft.util.*
import net.minecraft.util.math.*
import org.lwjgl.glfw.*
import java.awt.*
import kotlin.math.*

object Utils {

    fun alpha(color: Color, alpha: Int): Color = Color(color.red, color.green, color.blue, alpha)

    fun alpha(color: Color, multiplier: Double): Color = alpha(color, (color.alpha * multiplier).toInt())

    fun setDuration(effectInstance: StatusEffectInstance, duration: Int) {
        (effectInstance as StatusEffectInstanceAccessor).setDuration(duration)
    }

    fun getBlockPosSet(box: Box): Set<BlockPos> {
        val set = mutableSetOf<BlockPos>()
        for (x in floor(box.minX).toInt()..floor(box.maxX).toInt()) {
            for (z in floor(box.minZ).toInt()..floor(box.maxZ).toInt()) {
                for (y in floor(box.minY).toInt()..floor(box.maxY).toInt()) {
                    set.add(BlockPos(x, y, z))
                }
            }
        }
        return set
    }

    fun itemId(name: String): Identifier = AdvancedSkills.id("textures/item/$name.png")

    fun getVolume(box: Box): Double = box.xLength * box.yLength * box.zLength

    fun toBlockPos(vec3d: Vec3d): BlockPos = BlockPos.ofFloored(vec3d)

    fun isPressedInScreen(keyBinding: KeyBinding): Boolean {
        val client = MinecraftClient.getInstance()
        return client.window?.let {
            getKeyCategory(keyBinding) == InputUtil.Type.KEYSYM
                && InputUtil.isKeyPressed(it.handle, getKeyCode(keyBinding))
                || getKeyCategory(keyBinding) == InputUtil.Type.MOUSE
                && GLFW.glfwGetMouseButton(it.handle, getKeyCode(keyBinding)) == GLFW.GLFW_PRESS
        } ?: false
    }

    fun getKeyCode(keyBinding: KeyBinding): Int = KeyBindingHelper.getBoundKeyOf(keyBinding).code

    fun getKeyCategory(keyBinding: KeyBinding) =
        KeyBindingHelper.getBoundKeyOf(keyBinding).category

    fun drawTextWithBackground(
        context: DrawContext,
        text: Text,
        centerX: Int,
        y: Int,
        color: Int,
        backgroundColor: Int,
        shadow: Boolean = true,
    ) {
        MinecraftClient.getInstance()?.textRenderer?.run {
            val width = getWidth(text)
            val x = centerX - width / 2
            context.fill(x - 1, y - 1, x + width + 1, y + fontHeight + 1, backgroundColor)
            context.drawText(this, text, x, y, color, shadow)
        }
    }

    fun drawTextWithBackground(
        context: DrawContext,
        text: String,
        centerX: Int,
        y: Int,
        color: Int,
        backgroundColor: Int,
        shadow: Boolean = true,
    ) = drawTextWithBackground(context, toText(text), centerX, y, color, backgroundColor, shadow)

    fun toText(text: String): MutableText = Text.literal(text)

    fun toIdentifier(text: String): Identifier? = Identifier.tryParse(text)
}