package com.imoonday.advskills_re.client.render.skill

import com.imoonday.advskills_re.client.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import net.minecraft.client.render.*
import net.minecraft.client.render.entity.*
import net.minecraft.client.util.math.*
import net.minecraft.entity.player.*
import net.minecraft.item.*
import net.minecraft.util.math.*

object SkillUsingRenderer {

    private val skills: MutableSet<FeatureRendererTrigger> = mutableSetOf()

    fun register(renderer: FeatureRendererTrigger) {
        skills.add(renderer)
    }

    fun render(
        matrices: MatrixStack,
        provider: VertexConsumerProvider,
        player: PlayerEntity,
        context: EntityRendererFactory.Context
    ) {
        val clientPlayer = clientPlayer ?: return
        if (player.isInvisible || player.isInvisibleTo(clientPlayer)) return

        val list = skills.filter { it.shouldRenderFeature(player, clientPlayer) }
        if (list.isEmpty()) return

        matrices.push()
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f))
        matrices.translate(-0.125, 0.65, -0.125)
        matrices.scale(0.25f, 0.25f, 0.25f)
        matrices.translate(-0.625 * (list.size - 1), 0.0, 0.0)
        list.forEach {
            val model = context.modelManager.getModel(it.asSkill().modelId)
            context.itemRenderer.renderBakedItemQuads(
                matrices,
                provider.getBuffer(TexturedRenderLayers.getEntityTranslucentCull()),
                model.getQuads(null, null, player.random),
                ItemStack.EMPTY,
                0xF000F0,
                OverlayTexture.DEFAULT_UV
            )
            matrices.translate(1.25, 0.0, 0.0)
        }
        matrices.pop()
    }
}