//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.renderer.level;

import java.util.ArrayList;
import java.util.List;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.world.entity.InteractableEntity;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class InteractionKeyRenderer {
	public static final InteractionKeyRenderer INSTANCE = new InteractionKeyRenderer();

	private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withLocation(QuestMod.id("pipeline/interaction_key"))
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexShader("core/position_tex_color")
			.withFragmentShader("core/position_tex_color")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withCull(false)
			.build();

	private final Minecraft client = Minecraft.getInstance();

	private List<State> states = new ArrayList<>();

	private final StagedVertexBuffer buffer = new StagedVertexBuffer(() -> "Interaction Key Renderer Buffer", RenderType.SMALL_BUFFER_SIZE);

	@Nullable
	private StagedVertexBuffer.Draw draw;

	private TextureHandle texture;

	private InteractionKeyRenderer() {
	}

	public static void initialize() {
		LevelExtractionEvents.END_EXTRACTION.register(INSTANCE::extractInteractionKeyRenderState);
		LevelRenderEvents.BEFORE_RENDER_PASS.register(INSTANCE::prepare);
		LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(context -> INSTANCE.executeDraw(context.renderPass()));
		LevelRenderEvents.AFTER_RENDER_PASS.register(_ -> INSTANCE.endFrame());
	}

	public static void close() {
		INSTANCE.buffer.close();
	}

	private void prepare(LevelTerrainRenderContext context) {
		// POLISH: DO NOT RESTRICT THE TEXTURE TO BEING JUST SHOWING 'E' AS THE INTERACTION KEY
		// probably could create a texture atlas of all qwerty and
		// number keys, and have a record class that has all UV coords registered
		this.texture = this.client.getTextureManager().getTexture(QuestMod.id("textures/quest/interaction_key.png"));

		RenderPipeline pipeline = PIPELINE;
		VertexFormat format = pipeline.getVertexFormatBinding(0);
		PrimitiveTopology topology = pipeline.getPrimitiveTopology();

		this.draw = this.buffer.appendDraw(format, topology);

		this.renderInteractionKey(context, this.draw);

		this.buffer.upload();
	}

	private void renderInteractionKey(LevelTerrainRenderContext context, StagedVertexBuffer.Draw draw) {
		if (this.client.level == null) {
			return;
		}

		final VertexConsumer builder = this.buffer.getVertexBuilder(draw);

		Matrix4f matrix = new Matrix4f();

		Vec3 cameraPos = context.levelState().cameraRenderState.pos;

		for (State state : this.states) {
			matrix.identity();

			matrix.translate(
					(float) (state.x - cameraPos.x),
					(float) (state.y - cameraPos.y),
					(float) (state.z - cameraPos.z)
			);

			matrix.rotate(context.levelState().cameraRenderState.orientation);
			matrix.scale(0.5f);

			builder
					.addVertex(matrix, -0.5f, 0.5f, 0.0f)
					.setUv(0, 0)
					.setColor(255, 255, 255, 255);

			builder
					.addVertex(matrix, -0.5f, -0.5f, 0.0f)
					.setUv(0, 1)
					.setColor(255, 255, 255, 255);

			builder
					.addVertex(matrix, 0.5f, -0.5f, 0.0f)
					.setUv(1, 1)
					.setColor(255, 255, 255, 255);

			builder
					.addVertex(matrix, 0.5f, 0.5f, 0.0f)
					.setUv(1, 0)
					.setColor(255, 255, 255, 255);
		}
	}

	private void executeDraw(RenderPass pass) {
		// GuiRenderer#executeDraw

		if (this.draw == null) {
			return;
		}

		StagedVertexBuffer.ExecuteInfo info = this.buffer.getExecuteInfo(this.draw);

		if (info == null) {
			return;
		}

		GpuBufferSlice dynamicTransforms = RenderSystem
				.getDynamicUniforms()
				.writeTransform(
						RenderSystem.getModelViewMatrixCopy(),
						new Vector4f(1, 1, 1, 1),
						new Vector3f(),
						new Matrix4f()
				);

		RenderPipeline pipeline = PIPELINE;

		pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, pass.activeSubpass()));
		RenderSystem.bindDefaultUniforms(pass);
		pass.setUniform("DynamicTransforms", dynamicTransforms);
		pass.setUniform("Sampler0", this.texture.textureView(), this.texture.sampler());

		pass.setVertexBuffer(0, info.vertexBuffer().slice());
		pass.setIndexBuffer(info.indexBuffer(), info.indexType());
		pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);

		this.draw = null;
	}

	private void extractInteractionKeyRenderState(LevelExtractionContext context) {
		this.states.clear();

		List<Entity> entities = context.level().getEntities(this.client.player, this.client.player.getBoundingBox().inflate(2));

		for (Entity entity : entities) {
			if (!(entity instanceof InteractableEntity interactableEntity) || !interactableEntity.isInteractable()) {
				continue;
			}

			if (!isInteractableEntityWithinView(this.client.player, entity)) {
				continue;
			}

			long gameTime = this.client.level.getGameTime();
			float partialTick = this.client.getDeltaTracker().getGameTimeDeltaPartialTick(false);

			double speed = 0.15;
			double amplitude = 0.18;

			double previousOffset = Math.sin((gameTime - 1L) * speed) * amplitude;
			double currentOffset = Math.sin(gameTime * speed) * amplitude;

			double yBobOffset = Mth.lerp(partialTick, previousOffset, currentOffset);

			double xPos = Mth.lerp(partialTick, entity.oldPosition().x, entity.position().x);
			double yPos = Mth.lerp(partialTick, entity.oldPosition().y, entity.position().y);
			double zPos = Mth.lerp(partialTick, entity.oldPosition().z, entity.position().z);

			yPos = yPos + entity.getBbHeight() + 0.55f + yBobOffset;

			this.states.add(
					new State(xPos, yPos, zPos)
			);
		}
	}

	public void endFrame() {
		this.buffer.endFrame();
	}

	public static boolean isInteractableEntityWithinView(Player player, Entity entity) {
		Vec3 lookVector = player.getLookAngle().normalize();
		Vec3 entityLocation = entity.getEyePosition().subtract(player.getEyePosition()).normalize();

		return lookVector.dot(entityLocation) > 0.65 && player.hasLineOfSight(entity);
	}

	private record State(double x, double y, double z) {
	}
}
