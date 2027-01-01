//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest.predicate;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;

public record QuestPredicateType<T extends QuestCondition>(MapCodec<T> codec) {
	public static final Registry<QuestPredicateType<?>> REGISTRY = new MappedRegistry<>(
			ResourceKey.createRegistryKey(QuestMod.id("type")), Lifecycle.stable()
	);

	public static final QuestPredicateType<QuestKilledEntityPredicate> KILLED_ENTITY = register(
			"killed_entity", new QuestPredicateType<>(QuestKilledEntityPredicate.CODEC)
	);

	public static final QuestPredicateType<QuestUseItemOnPredicate> USE_ITEM_ON = register(
			"use_item_on", new QuestPredicateType<>(QuestUseItemOnPredicate.CODEC)
	);

	public static final QuestPredicateType<QuestHasItemPredicate> HAS_ITEM = register(
			"has_item", new QuestPredicateType<>(QuestHasItemPredicate.CODEC)
	);

	public static final QuestPredicateType<QuestCurrentQuestPredicate> CURRENT_QUEST = register(
			"current_quest", new QuestPredicateType<>(QuestCurrentQuestPredicate.CODEC)
	);

	public static <T extends QuestCondition> QuestPredicateType<T> register(String id, QuestPredicateType<T> type) {
		return Registry.register(QuestPredicateType.REGISTRY, QuestMod.id(id), type);
	}

	public static void initialize() {}
}
