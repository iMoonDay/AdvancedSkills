package com.imoonday.advskills_re.client.render.skill

import com.imoonday.advskills_re.client.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import net.minecraft.client.render.*
import net.minecraft.client.render.entity.*
import net.minecraft.client.render.entity.feature.*
import net.minecraft.client.render.entity.model.*
import net.minecraft.client.util.*
import net.minecraft.client.util.math.*
import net.minecraft.entity.player.*
import net.minecraft.item.*
import net.minecraft.util.math.*

interface SkillAboveHeadRenderer<T> : IPlayerFeatureRenderer<T> where T : Skill, T : FeatureRendererTrigger {

    override fun <E : PlayerEntity, M : EntityModel<E>> render(
        skill: T,
        matrices: MatrixStack,
        provider: VertexConsumerProvider,
        light: Int,
        player: E,
        limbAngle: Float,
        limbDistance: Float,
        tickDelta: Float,
        animationProgress: Float,
        headYaw: Float,
        headPitch: Float,
        renderer: FeatureRendererContext<E, M>,
        context: EntityRendererFactory.Context
    ) {
        val clientPlayer = clientPlayer ?: return
        if (!skill.shouldRenderFeature(player, clientPlayer)) return
        if (player.isInvisible || player.isInvisibleTo(clientPlayer)) return

        matrices.push()
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f))
        matrices.translate(-0.25, 0.65, -0.25)
        matrices.scale(0.5f, 0.5f, 0.5f)
        val model = context.modelManager.getModel(getRenderModel(skill))
        context.itemRenderer.renderBakedItemQuads(
            matrices,
            provider.getBuffer(TexturedRenderLayers.getEntityTranslucentCull()),
            model.getQuads(null, null, player.random),
            ItemStack.EMPTY,
            0xF000F0,
            OverlayTexture.DEFAULT_UV
        )
        matrices.pop()
    }

    fun getRenderModel(skill: T): ModelIdentifier = skill.modelId

    companion object {

        fun <T> create(model: ModelIdentifier? = null): SkillAboveHeadRenderer<T> where T : Skill, T : FeatureRendererTrigger =
            object : SkillAboveHeadRenderer<T> {

                override fun getRenderModel(skill: T): ModelIdentifier = model ?: super.getRenderModel(skill)
            }
    }
}