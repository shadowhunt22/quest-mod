//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;
import java.util.UUID;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.network.s2c.SyncQuestScreenS2CPayload;
import dev.shadowhunter22.party.PartyMember;
import dev.shadowhunter22.party.PartyMemberClient;
import dev.shadowhunter22.quest.Story;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class QuestGuideVillager extends PathfinderMob implements InteractableEntity {
	private final SequencedSet<UUID> playersInteracting = new LinkedHashSet<>();
	private final SequencedSet<UUID> readyPlayers = new LinkedHashSet<>();

	private boolean wasCountingDown = false;
	private int ticksAllPlayersReady = 0;

	public QuestGuideVillager(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
	}

	@Override
	public void tick() {
		super.tick();

		if (this.level().isClientSide()) {
			return;
		}

		if (!this.playersInteracting.isEmpty()) {
			Entity target = this.level().getEntity(this.playersInteracting.getLast());

			if (target != null) {
				this.getLookControl().setLookAt(
						target
				);
			}
		}

		if (this.allPlayersReady()) {
			this.wasCountingDown = true;

			if (this.ticksAllPlayersReady % 20 == 0) {
				int secondsElapsed = this.ticksAllPlayersReady / 20;
				boolean finished = this.ticksAllPlayersReady >= 100;

				this.syncPlayersInteractionScreen(secondsElapsed, finished);

				if (finished) {
					this.readyPlayers.clear();
					this.playersInteracting.clear();
					this.ticksAllPlayersReady = 0;
					this.wasCountingDown = false;

					return;
				}
			}

			++this.ticksAllPlayersReady;
		} else if (this.wasCountingDown) {
			this.ticksAllPlayersReady = 0;
			this.wasCountingDown = false;
		}
	}

	@Override
	public void startInteraction(Player player) {
		this.playersInteracting.add(player.getUUID());

		this.syncPlayersInteractionScreen();
	}

	@Override
	public void endInteraction(Player player) {
		this.playersInteracting.remove(player.getUUID());
		this.readyPlayers.remove(player.getUUID());

		this.syncPlayersInteractionScreen();
	}

	@Override
	public boolean isInteracting() {
		return !this.playersInteracting.isEmpty();
	}

	@Override
	public boolean isInteractable() {
		return true;
	}

	public void addReadyPlayer(UUID uuid) {
		if (!this.readyPlayers.remove(uuid)) {
			this.readyPlayers.add(uuid);
		}

		this.syncPlayersInteractionScreen(-1, false);
	}

	private boolean allPlayersReady() {
		if (this.level().isClientSide()) {
			return false;
		}

		ServerLevel level = (ServerLevel) this.level();

		Story story = QuestMod.getSavedStoryData(level.getServer());

		return story.getPartyMembers().size() == this.readyPlayers.size();
	}

	public void syncPlayersInteractionScreen() {
		this.syncPlayersInteractionScreen(-1, false);
	}

	public void syncPlayersInteractionScreen(int secondsElapsed, boolean close) {
		if (this.level().isClientSide()) {
			return;
		}

		ServerLevel level = (ServerLevel) this.level();

		Story story = QuestMod.getSavedStoryData(level.getServer());
		List<PartyMember> partyMembers = story.getPartyMembers();

		List<ServerPlayer> interactingPlayers = new ArrayList<>();
		List<PartyMemberClient> interactingPlayersData = new ArrayList<>();

		for (PartyMember member : partyMembers) {
			if (level.getPlayerByUUID(member.id()) instanceof ServerPlayer player) {
				interactingPlayers.add(player);
			}

			interactingPlayersData.add(
					new PartyMemberClient(
							member.name(),
							member.id(),
							this.playersInteracting.contains(member.id()),
							this.readyPlayers.contains(member.id())
					)
			);
		}

		SyncQuestScreenS2CPayload payload = new SyncQuestScreenS2CPayload(
				this.getUUID(),
				interactingPlayersData,
				secondsElapsed,
				close
		);

		for (ServerPlayer player : interactingPlayers) {
			ServerPlayNetworking.send(
					player,
					payload
			);
		}
	}
}
