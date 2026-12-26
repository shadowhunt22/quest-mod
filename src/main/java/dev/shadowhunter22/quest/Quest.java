//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest;

import java.util.Optional;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.predicate.QuestCondition;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

// probably can be a record lol
public class Quest {
	public static Codec<Quest> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					Codec.STRING.fieldOf("name").forGetter(Quest::getName),
					Codec.STRING.fieldOf("description").forGetter(Quest::getDescription),
					Identifier.CODEC.fieldOf("reward_item").forGetter(quest -> BuiltInRegistries.ITEM.getKey(quest.rewardItem)),
					QuestCondition.CODEC.fieldOf("completion_condition").forGetter(Quest::getCompletionCondition)
			).apply(instance, Quest::new)
	);

	public static final Identifier DUNGEON = QuestMod.id("dungeon");

	private final String name;
	private final String description;
	private final Item rewardItem;
	private final QuestCondition completionCondition;

	public Quest(String name, String description, Identifier rewardItem, QuestCondition completionCondition) {
		this.name = name;
		this.description = description;

		Optional<Holder.Reference<Item>> itemReference = BuiltInRegistries.ITEM.get(rewardItem);

		this.rewardItem = itemReference.map(Holder.Reference::value).orElse(Items.AIR);
		this.completionCondition = completionCondition;
	}

	public String getName() {
		return this.name;
	}

	public String getDescription() {
		return this.description;
	}

	public Item getRewardItem() {
		return this.rewardItem;
	}

	public QuestCondition getCompletionCondition() {
		return this.completionCondition;
	}
}

