//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest;

import java.util.Optional;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.predicate.QuestCondition;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jspecify.annotations.Nullable;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class Quest {
	public static Codec<Quest> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					Codec.STRING.fieldOf("name").forGetter(Quest::getName),
					Codec.STRING.fieldOf("description").forGetter(Quest::getDescription),
					RegistryCodecs.holder(Registries.ITEM).fieldOf("reward_item").forGetter(Quest::getRewardItem),
					Identifier.CODEC.optionalFieldOf("previous").forGetter(quest -> Optional.ofNullable(quest.previousQuest)),
					Identifier.CODEC.optionalFieldOf("next").forGetter(quest -> Optional.ofNullable(quest.nextQuest)),
					QuestCondition.CODEC.fieldOf("completion_condition").forGetter(Quest::getCompletionCondition),
					Identifier.CODEC.optionalFieldOf("interaction").forGetter(quest -> Optional.ofNullable(quest.questInteraction))
			).apply(instance, Quest::new)
	);

	public static final Identifier NONE = QuestMod.id("none");
	public static final Identifier DUNGEON = QuestMod.id("dungeon");
	public static final Identifier CREATURE_OF_THE_LIGHT = QuestMod.id("creature_of_the_light");
	public static final Identifier THE_SUNKEN_FORGE = QuestMod.id("the_sunken_forge");
	public static final Identifier THE_DECAYING_CHAPEL = QuestMod.id("the_decaying_chapel");

	private final String name;
	private final String description;
	private final Holder<Item> rewardItem;
	@Nullable private final Identifier previousQuest;
	@Nullable private final Identifier nextQuest;
	private final QuestCondition completionCondition;

	// POLISH:
	// need to find a way to cleanly handle entity interactions that
	// doesn't involve a hard one-way relationship with Quest
	@Nullable private final Identifier questInteraction;

	public Quest(
			String name,
			String description,
			Holder<Item> rewardItem,
			Optional<Identifier> previousQuest,
			Optional<Identifier> nextQuest,
			QuestCondition completionCondition,
			Optional<Identifier> questInteraction
	) {
		this.name = name;
		this.description = description;
		this.rewardItem = rewardItem;
		this.previousQuest = previousQuest.orElse(null);
		this.nextQuest = nextQuest.orElse(null);
		this.completionCondition = completionCondition;
		this.questInteraction = questInteraction.orElse(null);
	}

	public String getName() {
		return this.name;
	}

	public String getDescription() {
		return this.description;
	}

	public Holder<Item> getRewardItem() {
		return this.rewardItem;
	}

	public @Nullable Quest getPreviousQuest(RegistryAccess registryAccess) {
		return QuestLookup.lookup(registryAccess, this.previousQuest);
	}

	public @Nullable Quest getNextQuest(RegistryAccess registryAccess) {
		return QuestLookup.lookup(registryAccess, this.nextQuest);
	}

	public QuestCondition getCompletionCondition() {
		return this.completionCondition;
	}

	public QuestInteraction getQuestInteraction(RegistryAccess registryAccess) {
		return QuestLookup.lookupInteraction(registryAccess, this.questInteraction);
	}
}

