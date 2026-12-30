//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.gui.screen;

import java.util.List;
import java.util.Random;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.network.c2s.InteractionWithInteractableEntityC2SPayload;
import dev.shadowhunter22.quest.QuestInteraction;
import dev.shadowhunter22.world.entity.InteractableEntity;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;

import com.mojang.blaze3d.platform.InputConstants;

public class InteractableEntityScreen extends Screen {
	private final Entity entity;
	private final QuestInteraction.Entry interaction;
	private final Random random = new Random();

	private boolean isDoneRenderingOutString = false;
	private String currentDialogueString;
	private String currentlyRenderedString = "";
	private int dialogueIndex = 0;
	private long tickCount = 0L;
	private boolean keyTextureToggle = false;

	public InteractableEntityScreen(Entity entity, QuestInteraction.Entry interaction) {
		super(Component.empty());

		this.entity = entity;
		this.interaction = interaction;

		this.currentDialogueString = interaction.dialogue().getFirst();
	}

	@Override
	protected void extractMenuBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		super.extractMenuBackground(graphics, x, y, width, height);
	}

	@Override
	protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {
		super.extractBlurredBackground(graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		int x = (this.width / 2) - this.width / 4;
		int y = this.height - 96;
		int width = this.width / 2;
		int height = 64;

		graphics.blitSprite(
				GuiPipeline.TEXTURED,
				QuestMod.id("interaction"),
				x,
				y,
				width,
				height
		);

		if (!this.interaction.dialogue().isEmpty()) {
			MutableComponent text = Component.literal(this.currentlyRenderedString);

			if (this.interaction.obfuscated()) {
				text.withStyle(ChatFormatting.OBFUSCATED);
			}

			graphics.textWithWordWrap(
					this.minecraft.font,
					text,
					x + 8,
					y + 8,
					width - 16,
					-16777216,
					false
			);
		}

		if (this.isDoneRenderingOutString && this.dialogueIndex + 1 != this.interaction.dialogue().size()) {
			graphics.blit(
					GuiPipeline.TEXTURED,
					this.keyTextureToggle ? QuestMod.id("textures/quest/down_key.png") : QuestMod.id("textures/quest/down_key_pressed.png"),
					x + width - 24,
					y + height - 24,
					0,
					0,
					16,
					16,
					16,
					16
			);
		}

		// TODO: IF THERE IS AN ACTION, SEND A PACKET TO THE SERVER TO EXECUTE IT
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		++this.tickCount;

		super.tick();

		if (!this.isDoneRenderingOutString && this.tickCount % this.random.nextInt(2, 5) == 0) {
			this.renderString();
		}

		if (this.tickCount % 20 == 0 && this.isDoneRenderingOutString) {
			this.keyTextureToggle = !keyTextureToggle;
		}
	}

	private void renderString() {
		int nextSpace = this.currentDialogueString.indexOf(" ");

		if (nextSpace == -1 && this.currentDialogueString.isEmpty()) {
			return;
		}

		String string;

		if (nextSpace == -1) {
			string = this.currentDialogueString;
			this.currentDialogueString = "";
		} else {
			string = this.currentDialogueString.substring(0, nextSpace + 1);
			this.currentDialogueString = this.currentDialogueString.substring(nextSpace + 1);
		}

		this.currentlyRenderedString += string;

		if (this.currentDialogueString.isEmpty()) {
			this.tickCount = 0;
			this.isDoneRenderingOutString = true;
			this.keyTextureToggle = true;
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isEscape() && this.shouldCloseOnEsc()) {
			this.onClose();

			return true;
		}

		switch (event.keycode()) {
			case InputConstants.KEYCODE_UP:
				if (this.dialogueIndex - 1 >= 0) {
					--this.dialogueIndex;

					this.currentDialogueString = this.interaction.dialogue().get(this.dialogueIndex);
					this.currentlyRenderedString = "";
					this.isDoneRenderingOutString = false;

					return true;
				}

				break;

			case InputConstants.KEYCODE_DOWN:
				if (!this.isDoneRenderingOutString) {
					this.currentlyRenderedString += this.currentDialogueString;
					this.currentDialogueString = "";
					this.isDoneRenderingOutString = true;

					return true;
				}

				if (this.dialogueIndex + 1 < this.interaction.dialogue().size()) {
					++this.dialogueIndex;

					this.currentDialogueString = this.interaction.dialogue().get(this.dialogueIndex);
					this.currentlyRenderedString = "";
					this.isDoneRenderingOutString = false;

					return true;
				} else {
					this.onClose();
				}

				break;
		}

		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		ClientPlayNetworking.send(new InteractionWithInteractableEntityC2SPayload(this.entity.getUUID(), this.minecraft.player.getUUID(), false));

		super.onClose();
	}
}
