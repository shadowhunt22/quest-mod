//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.gui.components;

import java.util.HashMap;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;

import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import org.jspecify.annotations.Nullable;

public class PlayerGuiWidget extends AbstractWidget {
	private static final HashMap<UUID, PlayerSkin> SKIN_CACHE = new HashMap<>();

	private static final Vector3fc TRANSLATION = new Vector3f(0.0F, 1.0F, 0.0F);
	private static final Quaternionfc ANGLE = new Quaternionf().rotationXYZ(0, 3.15F, (float) Math.PI);

	private final Minecraft minecraft = Minecraft.getInstance();

	private final AbstractClientPlayer player;
	private final AvatarRenderState state;

	public PlayerGuiWidget(int x, int y, int width, int height, final AbstractClientPlayer player) {
		super(x, y, width, height, Component.empty());

		this.player = player;

		this.state = (AvatarRenderState) this.minecraft.getEntityRenderDispatcher()
				.getRenderer(this.player)
				.createRenderState();
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		this.extractSkin();
		this.extractPlayerRenderState(graphics);

		float scale = 0.65F * this.getHeight() / 2.125F;

		int x0 = this.getX();
		int y0 = this.getY();
		int x1 = this.getX() + this.getWidth();
		int y1 = this.getY() + this.getHeight();

		graphics.entity(
				this.state,
				scale,
				TRANSLATION,
				ANGLE,
				null,
				x0,
				y0,
				x1,
				y1
		);
	}

	private void extractSkin() {
		if (!SKIN_CACHE.containsKey(this.player.getUUID())) {
			SKIN_CACHE.put(
					this.player.getUUID(),
					this.minecraft
						.getSkinManager()
						.createLookup(this.player.getGameProfile(), true)
						.get()
			);
		}
	}

	@SuppressWarnings("unchecked")
	private void extractPlayerRenderState(GuiGraphicsExtractor graphics) {
		EntityRenderer<? super Player, AvatarRenderState> renderer = (EntityRenderer<? super Player, AvatarRenderState>) this.minecraft
						.getEntityRenderDispatcher()
						.getRenderer(this.player);

		this.state.skin = SKIN_CACHE.get(this.player.getUUID());

		renderer.extractRenderState(this.player, this.state, graphics.deltaTracker().getGameTimeDeltaTicks());

		this.setStaticState(this.state);
	}

	private void setStaticState(AvatarRenderState state) {
		state.walkAnimationPos = 0.0F;
		state.walkAnimationSpeed = 0.0F;
		state.yRot = 0.0F;
		state.xRot = 0.0F;
		state.bodyRot = 0.0F;
		state.isCrouching = false;
		state.isPassenger = false;
		state.scale = 1.0F;
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
	}

	@Override
	public @Nullable ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
		return null;
	}

	@Override
	public void playDownSound(SoundManager soundManager) {
	}
}
