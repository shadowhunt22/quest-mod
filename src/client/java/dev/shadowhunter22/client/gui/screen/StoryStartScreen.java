//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.gui.screen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import dev.shadowhunter22.client.gui.components.PlayerGuiWidget;
import dev.shadowhunter22.network.c2s.RequestPartyMemberInformationC2SPayload;
import dev.shadowhunter22.network.c2s.TellQuestGuideReadyC2SPayload;
import dev.shadowhunter22.party.PartyMember;
import dev.shadowhunter22.party.PartyMemberClient;
import dev.shadowhunter22.quest.QuestInteraction;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class StoryStartScreen extends AbstractInteractableEntityQuestScreen {
	private final HashMap<UUID, PartyMemberClient> members = new HashMap<>();

	private int secondsUntilClosing = 0;
	private boolean isSelfReady = false;

	protected StoryStartScreen(Entity entity, QuestInteraction.Entry interaction) {
		super(Component.empty(), entity, interaction);

		ClientPlayNetworking.send(
				new RequestPartyMemberInformationC2SPayload(entity.getUUID())
		);
	}

	@Override
	protected void init() {
		List<Player> players = this.getPlayers();

		if (players.isEmpty()) {
			return;
		}

		int totalWidth = (players.size() - 1) * 90 + 85;

		int x = Math.max(5, (this.width - totalWidth) / 2);
		int y = Math.max(8, (this.height - 175) / 2);

		for (Player player : players) {
			PartyMemberClient member = this.members.get(player.getUUID());

			int centerX = x + 85 / 2;

			this.addRenderableWidget(
					new PlayerGuiWidget(
							x,
							y,
							85,
							120,
							(AbstractClientPlayer) player
					)
			);

			Component ready = member.isReady()
					? Component.literal("Ready").withColor(TextColor.GREEN)
					: Component.literal("Not Ready").withColor(TextColor.RED);

			int textWidth = this.minecraft.font.width(ready);
			int labelY = y + 125;

			this.addRenderableWidget(
					new StringWidget(
							centerX - textWidth / 2,
							labelY,
							textWidth,
							this.minecraft.font.lineHeight,
							ready,
							this.minecraft.font
					)
			);

			if (member.id().equals(this.minecraft.player.getUUID())) {
				this.addRenderableWidget(
						Button.builder(member.isReady() ? Component.literal("Undo") : Component.literal("Ready"), (_) -> {
							this.isSelfReady = !member.isReady();
							this.sendReady(this.isSelfReady);
						}).bounds(centerX - 75 / 2, labelY + this.minecraft.font.lineHeight + 6, 75, 16).build()
				);
			}

			x += 90;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);

		if (this.members.isEmpty()) {
			return;
		}

		boolean allReady = this.members.values().stream().allMatch(PartyMemberClient::isReady);

		if (!allReady && this.isSelfReady) {
			String text = "Waiting for others party members...";

			graphics.text(
					this.font,
					text,
					this.width / 2 - this.font.width(text) / 2,
					19,
					-1
			);
		} else if (this.secondsUntilClosing != -1) {
			String text = String.format("Starting in %s...", 5 - this.secondsUntilClosing);

			graphics.text(
					this.font,
					text,
					this.width / 2 - this.font.width(text) / 2,
					19,
					-1
			);
		}
	}

	public void updateScreen(List<PartyMemberClient> members, int value) {
		this.members.clear();

		for (PartyMemberClient member : members) {
			this.members.put(member.id(), member);
		}

		this.secondsUntilClosing = value;

		this.rebuildWidgets();
	}

	private List<Player> getPlayers() {
		List<Player> players = new ArrayList<>();

		for (PartyMemberClient member : this.members.values()) {
			if (!member.isInteracting()) {
				continue;
			}

			Player player = this.minecraft.level.getPlayerByUUID(member.id());

			if (player != null) {
				players.add(player);
			}
		}

		return players;
	}

	private void sendReady(boolean ready) {
		ClientPlayNetworking.send(
				new TellQuestGuideReadyC2SPayload(this.entity.getUUID(), this.minecraft.player.getUUID(), ready)
		);
	}
}
