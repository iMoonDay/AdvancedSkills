package com.imoonday.advskills_re.client.render.entity.feature

import com.imoonday.advskills_re.client.render.skill.*
import net.minecraft.client.render.*
import net.minecraft.client.render.entity.*
import net.minecraft.client.render.entity.feature.*
import net.minecraft.client.render.entity.model.*
import net.minecraft.client.util.math.*
import net.minecraft.entity.player.*

class SkillUsingLayer<T : PlayerEntity, M : EntityModel<T>>(
    renderer: FeatureRendererContext<T, M>,
    private val context: EntityRendererFactory.Context
) : FeatureRenderer<T, M>(renderer) {

    override fun render(
        stack: MatrixStack,
        vertexConsumers: VertexConsumerProvider,
        light: Int,
        entity: T,
        limbAngle: Float,
        limbDistance: Float,
        tickDelta: Float,
        animationProgress: Float,
        headYaw: Float,
        headPitch: Float,
    ) = SkillUsingRenderer.render(stack, vertexConsumers, entity, context)
}
