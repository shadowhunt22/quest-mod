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

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.party.PartyMember;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jspecify.annotations.Nullable;

public class Story extends SavedData {
	public static final Codec<Story> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
				Codec.list(PartyMember.CODEC).fieldOf("party_members").forGetter(Story::getPartyMembers),
				Codec.unboundedMap(Identifier.CODEC, Quest.CODEC).fieldOf("party_members").forGetter(Story::getQuests),
				Quest.CODEC.optionalFieldOf("current_quest").forGetter(story -> story.currentQuest)
			).apply(instance, Story::new)
	);

	public static final SavedDataType<Story> TYPE = new SavedDataType<>(
			QuestMod.id("story"), Story::createDefault, CODEC, null
	);

	private Optional<Quest> currentQuest;
	private final List<PartyMember> partyMembers;
	private final Map<Identifier, Quest> quests;

	public Story(List<PartyMember> partyMembers, Map<Identifier, Quest> quests, Optional<Quest> currentQuest) {
		this.partyMembers = partyMembers;
		this.quests = quests;
		this.currentQuest = currentQuest;
	}

	public static Story createDefault() {
		return new Story(new ArrayList<>(), new HashMap<>(),  Optional.empty());
	}

	public void addPartyMember(Player player) {
		this.partyMembers.add(
				new PartyMember(player.getGameProfile().name(), player.getUUID(), null, PartyMember.Role.UNASSIGNED)
		);

		this.setDirty();
	}

	public void removePartyMember(Player player) {
		this.partyMembers.removeIf(member -> member.id().equals(player.getUUID()));

		this.setDirty();
	}

	public List<PartyMember> getPartyMembers() {
		return this.partyMembers;
	}

	public Map<Identifier, Quest> getQuests() {
		return this.quests;
	}

	public @Nullable Quest getCurrentQuest() {
		return this.currentQuest.orElse(null);
	}

	public void setCurrentQuest(Quest quest) {
		this.currentQuest = Optional.of(quest);

		this.setDirty();
	}
}
