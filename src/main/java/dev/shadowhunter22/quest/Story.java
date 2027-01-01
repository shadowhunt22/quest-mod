//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.party.PartyMember;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jspecify.annotations.Nullable;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class Story extends SavedData {
	public static final Codec<Story> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
				Codec.list(PartyMember.CODEC).fieldOf("party_members").forGetter(Story::getPartyMembers),
				Codec.unboundedMap(Identifier.CODEC, Quest.CODEC).fieldOf("quests").forGetter(Story::getQuests),
				Quest.CODEC.optionalFieldOf("current_quest").forGetter(story -> Optional.ofNullable(story.currentQuest)),
				Codec.INT.optionalFieldOf("current_quest_progress", 0).forGetter(Story::getCurrentQuestProgress)
			).apply(instance, Story::new)
	);

	public static final SavedDataType<Story> TYPE = new SavedDataType<>(
			QuestMod.id("story"), Story::createDefault, CODEC, null
	);

	@Nullable private Quest currentQuest;
	private int currentQuestProgress;
	private final List<PartyMember> partyMembers;
	private final Map<Identifier, Quest> quests;

	public Story(List<PartyMember> partyMembers, Map<Identifier, Quest> quests, Optional<Quest> currentQuest, int currentQuestProgress) {
		this.partyMembers = new ArrayList<>(partyMembers);
		this.quests = new HashMap<>(quests);
		this.currentQuest = currentQuest.orElse(null);
		this.currentQuestProgress = currentQuestProgress;
	}

	public static Story createDefault() {
		return new Story(new ArrayList<>(), new HashMap<>(), Optional.empty(), 0);
	}

	public void addPartyMember(Player player) {
		this.partyMembers.add(
				new PartyMember(player.getGameProfile().name(), player.getUUID(), Optional.empty(), PartyMember.Role.UNASSIGNED)
		);

		this.setDirty();
	}

	public List<PartyMember> getPartyMembers() {
		return this.partyMembers;
	}

	public boolean removePartyMember(Player player) {
		return removePartyMember(player.getUUID());
	}

	public boolean removePartyMember(UUID id) {
		boolean removed = this.partyMembers.removeIf(m -> m.id().equals(id));

		if (removed) {
			this.setDirty();

			return true;
		}

		return false;
	}

	public void disbandParty() {
		this.partyMembers.clear();

		this.setDirty();
	}

	public Map<Identifier, Quest> getQuests() {
		return this.quests;
	}

	public @Nullable Quest getCurrentQuest() {
		return this.currentQuest;
	}

	public void setCurrentQuest(Quest quest) {
		this.currentQuest = quest;

		this.setDirty();
	}

	public int getCurrentQuestProgress() {
		return this.currentQuestProgress;
	}

	public void incrementCurrentQuestProgress() {
		this.currentQuestProgress += 1;
	}

	public boolean hasPartyMember(Player executingPlayer) {
		return this.partyMembers
				.stream()
				.anyMatch(member -> member.id().equals(executingPlayer.getUUID()));
	}

	public void evaluateCurrentQuest(QuestContext context) {
		if (this.currentQuest != null) {
			boolean completed = this.currentQuest.getCompletionCondition().test(context);

			if (completed) {
				this.currentQuestProgress = 0;

				for (ServerPlayer player : context.level().players()) {
					player.sendSystemMessage(
							Component.literal("The party completed the " + this.currentQuest.getName() + " Quest!")
					);
				}

				this.currentQuest = this.currentQuest.getNextQuest(context.level().registryAccess());

				this.setDirty();

				System.out.println("boo yeah!");
			}
		}
	}
}
