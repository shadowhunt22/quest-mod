//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.gui.screen;

import java.util.UUID;

import dev.shadowhunter22.network.c2s.InteractionWithInteractableEntityC2SPayload;
import dev.shadowhunter22.quest.QuestInteraction;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public abstract class AbstractInteractableEntityQuestScreen extends Screen {
	protected final Entity entity;
	protected final QuestInteraction.Entry interaction;

	public AbstractInteractableEntityQuestScreen(Component title, Entity entity, QuestInteraction.Entry interaction) {
		super(title);

		this.entity = entity;
		this.interaction = interaction;
	}

	public AbstractInteractableEntityQuestScreen(Entity entity, QuestInteraction.Entry interaction) {
		this(Component.empty(), entity, interaction);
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

	public UUID getEntityId() {
		return this.entity.getUUID();
	}
}
