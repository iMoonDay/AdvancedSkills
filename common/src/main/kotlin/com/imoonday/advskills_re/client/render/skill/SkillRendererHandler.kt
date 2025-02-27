package com.imoonday.advskills_re.client.render.skill

import com.imoonday.advskills_re.api.*
import com.imoonday.advskills_re.client.*
import com.imoonday.advskills_re.client.render.skill.special.*
import com.imoonday.advskills_re.init.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.trigger.client.render.*
import net.minecraft.client.gui.*
import net.minecraft.client.network.*
import net.minecraft.client.render.*
import net.minecraft.client.util.*
import net.minecraft.client.util.math.*
import net.minecraft.entity.*

object SkillRendererHandler {

    private val overlayRenderers: MutableMap<Skill, IOverlayRenderer<Skill>> = mutableMapOf()
    private val hudRenderers: MutableMap<Skill, IHudRenderer<Skill>> = mutableMapOf()
    private val crosshairRenderers: MutableMap<Skill, ICrosshairRenderer<Skill>> = mutableMapOf()
    private val entityRenderers: MutableMap<Skill, IEntityRenderer<Skill>> = mutableMapOf()
    private val playerEntityRenderers: MutableMap<Skill, IPlayerEntityRenderer<Skill>> = mutableMapOf()
    private val livingFeatureRenderers: MutableMap<Skill, ILivingFeatureRenderer<Skill>> = mutableMapOf()
    private val playerFeatureRenderers: MutableMap<Skill, IPlayerFeatureRenderer<Skill>> = mutableMapOf()
    private val worldRenderers: MutableMap<Skill, IWorldRenderer<Skill>> = mutableMapOf()
    private val livingEntityRenderers: MutableMap<Skill, IPostLivingEntityRenderer<Skill>> = mutableMapOf()

    private val shieldModel = Skills.ABSOLUTE_DEFENSE.modelId

    @JvmStatic
    @Suppress("UNCHECKED_CAST")
    fun <T> T.registerRenderer(renderer: IRenderer<T>) where T : Skill, T : RenderTrigger {
        if (renderer is IOverlayRenderer) overlayRenderers[this] = renderer as IOverlayRenderer<Skill>
        if (renderer is IHudRenderer) hudRenderers[this] = renderer as IHudRenderer<Skill>
        if (renderer is ICrosshairRenderer) crosshairRenderers[this] = renderer as ICrosshairRenderer<Skill>
        if (renderer is IEntityRenderer) entityRenderers[this] = renderer as IEntityRenderer<Skill>
        if (renderer is IPlayerEntityRenderer) playerEntityRenderers[this] = renderer as IPlayerEntityRenderer<Skill>
        if (renderer is ILivingFeatureRenderer) livingFeatureRenderers[this] =
            renderer as ILivingFeatureRenderer<Skill>
        if (renderer is IPlayerFeatureRenderer) playerFeatureRenderers[this] =
            renderer as IPlayerFeatureRenderer<Skill>
        if (renderer is IWorldRenderer) worldRenderers[this] = renderer as IWorldRenderer<Skill>
        if (renderer is IPostLivingEntityRenderer) livingEntityRenderers[this] =
            renderer as IPostLivingEntityRenderer<Skill>
    }

    @JvmStatic
    fun renderOverlay(drawContext: DrawContext) = overlayRenderers.forEach { it.value.render(it.key, drawContext) }

    @JvmStatic
    fun renderHud(drawContext: DrawContext) = hudRenderers.forEach { it.value.render(it.key, drawContext) }

    @JvmStatic
    fun renderCrosshair(context: DrawContext) {
        if (ClientConfig.get().hideSkillCrosshair) return
        if (client?.entityRenderDispatcher?.camera?.isThirdPerson == true) return

        val filteredRenderers = crosshairRenderers.filter { (skill, renderer) ->
            renderer.shouldRenderCrosshair(skill)
        }

        val minRenderer = filteredRenderers.minByOrNull { (skill, renderer) -> renderer.getPriority(skill) }
        val maxRenderer = filteredRenderers.maxByOrNull { (skill, renderer) -> renderer.getPriority(skill) }

        minRenderer?.run { value.render(key, context) }
        maxRenderer?.run { value.render(key, context) }
    }

    @JvmStatic
    fun renderEntity(
        camera: Camera,
        entity: Entity,
        yaw: Float,
        tickDelta: Float,
        matrices: MatrixStack,
        vertexConsumers: VertexConsumerProvider,
        light: Int
    ) = entityRenderers.forEach {
        it.value.render(it.key, camera, entity, yaw, tickDelta, matrices, vertexConsumers, light)
    }

    @JvmStatic
    fun renderPlayerEntity(
        player: AbstractClientPlayerEntity,
        yaw: Float,
        tickDelta: Float,
        matrices: MatrixStack,
        vertexConsumers: VertexConsumerProvider,
        light: Int
    ): Boolean = playerEntityRenderers.any {
        it.value.render(it.key, player, yaw, tickDelta, matrices, vertexConsumers, light)
    }

    @JvmStatic
    fun forEachLivingFeatureRenderer(
        action: (Skill, ILivingFeatureRenderer<Skill>) -> Unit
    ) = livingFeatureRenderers.forEach { action(it.key, it.value) }

    @JvmStatic
    fun forEachPlayerFeatureRenderer(
        action: (Skill, IPlayerFeatureRenderer<Skill>) -> Unit
    ) = playerFeatureRenderers.forEach { action(it.key, it.value) }

    @JvmStatic
    fun renderAfterEntities(context: WorldRenderContext) = worldRenderers.forEach {
        it.value.renderAfterEntities(it.key, context)
    }

    @JvmStatic
    fun renderLast(context: WorldRenderContext) = worldRenderers.forEach {
        it.value.renderLast(it.key, context)
    }

    @JvmStatic
    fun renderPostLivingEntity(
        entity: LivingEntity,
        yaw: Float,
        tickDelta: Float,
        matrices: MatrixStack,
        vertexConsumers: VertexConsumerProvider,
        light: Int
    ) = livingEntityRenderers.forEach {
        it.value.render(it.key, entity, yaw, tickDelta, matrices, vertexConsumers, light)
    }

    fun register() {
        with(Skills) {
            CHARGED_SWEEP.registerSkillAboveHeadRenderer()
            DOPING.registerSkillAboveHeadRenderer()
            ITEM_ATTRACTION.registerSkillAboveHeadRenderer()
            METEOR_SHOWER.registerSkillAboveHeadRenderer()
            TAUNT.registerSkillAboveHeadRenderer()
            TIME_REWIND.registerSkillAboveHeadRenderer()
            WATER_WALKER.registerSkillAboveHeadRenderer()
            WIND_BLADE.registerSkillAboveHeadRenderer()
            RETURN.registerSkillAboveHeadRenderer()
            LAVA_WALKER.registerSkillAboveHeadRenderer()

            ABSOLUTE_DEFENSE.registerSkillAroundRenderer()
            ACTIVE_DEFENSE.registerSkillAroundRenderer()
            DAMAGE_ABSORPTION.registerSkillAroundRenderer()
            MICRO_BOUNCE.registerSkillAroundRenderer(shieldModel)
            RAPID_BOUNCE.registerSkillAroundRenderer(shieldModel)
            EXTREME_BOUNCE.registerSkillAroundRenderer(shieldModel)
            PERFECT_BOUNCE.registerSkillAroundRenderer(shieldModel)
            NEGATIVE_RESISTANCE.registerSkillAroundRenderer()
            DEATH_ARCHIVE.registerSkillAroundRenderer(shieldModel)

            PRIMARY_FREEZE.registerRenderer(PrimaryFreezeSkillRenderer())
            DISGUISE.registerRenderer(DisguiseSkillRenderer())
            BLOOD_SEAL.registerRenderer(BloodSealSkillRenderer())
            GRAPPLING_HOOK.registerRenderer(GrapplingHookSkillRenderer())
            PRIMARY_CONFINEMENT.registerRenderer(PrimaryConfinementSkillRenderer())
            ORE_PERCEPTION.registerRenderer(OrePerceptionSkillRenderer())
            INSIGHTFUL_EYE.registerRenderer(InsightfulEyeSkillRenderer())
            SWORD_SOUL_GUARDING.registerRenderer(SwordSoulGuardingSkillRenderer())
            SPACE_BLAST.registerRenderer(SpaceBlastSkillRenderer())
        }
    }

    private fun <T> T.registerSkillAboveHeadRenderer(model: ModelIdentifier? = null) where T : Skill, T : FeatureRendererTrigger =
        this.registerRenderer(SkillAboveHeadRenderer.create(model))

    private fun <T> T.registerSkillAroundRenderer(model: ModelIdentifier? = null) where T : Skill, T : RenderPostLivingTrigger =
        this.registerRenderer(SkillAroundRenderer.create(model))
}