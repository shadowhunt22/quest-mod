//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest;

import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class Quest {
	public static Codec<Quest> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					Codec.STRING.fieldOf("name").forGetter(Quest::getName),
					Identifier.CODEC.fieldOf("id").forGetter(Quest::getId),
					Codec.STRING.fieldOf("description").forGetter(Quest::getDescription),
					Identifier.CODEC.fieldOf("rewardItem").forGetter(quest -> BuiltInRegistries.ITEM.getKey(quest.rewardItem)),
					Codec.BOOL.fieldOf("started").forGetter(Quest::isStarted),
					Codec.BOOL.fieldOf("completed").forGetter(Quest::isCompleted)
			).apply(instance, Quest::new)
	);

	private final String name;
	private final String description;
	private final Identifier id;
	private final Item rewardItem;

	private boolean started;
	private boolean completed;

	public Quest(String name, Identifier id, String description, Identifier rewardItem, boolean started, boolean completed) {
		this.name = name;
		this.id = id;
		this.description = description;

		Optional<Holder.Reference<Item>> itemReference = BuiltInRegistries.ITEM.get(rewardItem);

		this.rewardItem = itemReference.map(Holder.Reference::value).orElse(Items.AIR);

		this.started = started;
		this.completed = completed;
	}

	public String getName() {
		return this.name;
	}

	public String getDescription() {
		return this.description;
	}

	public Identifier getId() {
		return this.id;
	}

	public Item getRewardItem() {
		return this.rewardItem;
	}

	public boolean isStarted() {
		return this.started;
	}

	public boolean isCompleted() {
		return this.completed;
	}
}
