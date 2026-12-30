//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.gui.screen;

import java.util.List;

import dev.shadowhunter22.network.c2s.InteractionWithInteractableEntityC2SPayload;
import dev.shadowhunter22.quest.QuestInteraction;
import dev.shadowhunter22.world.entity.InteractableEntity;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public class InteractableEntityScreen extends Screen {
	private final Entity entity;
	private final QuestInteraction.Entry interaction;

	public InteractableEntityScreen(Entity entity, QuestInteraction.Entry interaction) {
		super(Component.empty());

		this.entity = entity;
		this.interaction = interaction;
	}

	@Override
	protected void extractMenuBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
	}

	@Override
	protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		if (!this.interaction.dialogue().isEmpty()) {
			graphics.text(
					this.minecraft.font,
					this.interaction.dialogue().getFirst(),
					50,
					50,
					-1
			);
		}

		// TODO:
		//  - CREATE A HUD RENDERER THAT RENDERS TEXT TO ADVANCE THE PARTY FORWARD IN THEIR QUEST
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		ClientPlayNetworking.send(new InteractionWithInteractableEntityC2SPayload(this.entity.getUUID(), this.minecraft.player.getUUID(), false));

		super.onClose();
	}
}
