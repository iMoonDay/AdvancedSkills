package com.imoonday.screen

import com.imoonday.config.UIConfig
import com.imoonday.render.SkillSlotRenderer
import com.imoonday.util.*
import io.wispforest.owo.ui.base.BaseOwoScreen
import io.wispforest.owo.ui.component.Components
import io.wispforest.owo.ui.container.Containers
import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.core.*
import net.minecraft.client.gui.DrawContext
import org.lwjgl.glfw.GLFW

class SkillSlotScreen : BaseOwoScreen<FlowLayout>() {

    override fun createAdapter(): OwoUIAdapter<FlowLayout> = OwoUIAdapter.create(this, Containers::verticalFlow)!!

    override fun build(rootComponent: FlowLayout) {
        rootComponent.surface(Surface.VANILLA_TRANSLUCENT)
            .horizontalAlignment(HorizontalAlignment.CENTER)
            .verticalAlignment(VerticalAlignment.TOP)
            .padding(Insets.top(5))

        rootComponent.child(
            Components.label(
                TranslationUtils.translate("screen", "slot.title", arrayOf<Any>())
            )
        )

        rootComponent.mouseDrag().subscribe { mouseX, mouseY, _, _, button ->
            return@subscribe if (button == 0) {
                val layout = SkillSlotRenderer.getValidLayout(clientPlayer!!.skillContainer.slotSize)
                UIConfig.instance.uiOffsetX =
                    client!!.window.scaledWidth - mouseX.toInt() - 18 * layout.maxOf { it.size } - 2
                UIConfig.instance.uiOffsetY = mouseY.toInt() - client!!.window.scaledHeight / 2 + (9 * layout.size) + 2
                true
            } else {
                false
            }
        }

        rootComponent.mouseDown().subscribe { _, _, button ->
            return@subscribe if (button == 1) {
                UIConfig.instance.uiOffsetX = 0
                UIConfig.instance.uiOffsetY = 0
                true
            } else false
        }
    }

    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        super.render(context, mouseX, mouseY, delta)
        client?.let {
            SkillSlotRenderer.render(it, context)
        }
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        val amount = if (hasShiftDown()) 10 else 1
        when (keyCode) {
            GLFW.GLFW_KEY_LEFT, Utils.getKeyCode(client!!.options.leftKey) -> {
                UIConfig.instance.uiOffsetX += amount
            }

            GLFW.GLFW_KEY_RIGHT, Utils.getKeyCode(client!!.options.rightKey) -> {
                UIConfig.instance.uiOffsetX -= amount
            }

            GLFW.GLFW_KEY_UP, Utils.getKeyCode(client!!.options.forwardKey) -> {
                UIConfig.instance.uiOffsetY -= amount
            }

            GLFW.GLFW_KEY_DOWN, Utils.getKeyCode(client!!.options.backKey) -> {
                UIConfig.instance.uiOffsetY += amount
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }
}