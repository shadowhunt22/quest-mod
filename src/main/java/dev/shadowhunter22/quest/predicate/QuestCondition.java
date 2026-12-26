//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest.predicate;

import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.Story;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.serialization.Codec;

public interface QuestCondition {
	Codec<QuestCondition> CODEC = QuestPredicateType.REGISTRY.byNameCodec()
			.dispatch("type", QuestCondition::type, QuestPredicateType::codec);

	boolean test(QuestContext questContext);

	default boolean onItemUse(Story story, ItemStack stack, BlockState state) {
		return false;
	}

	QuestPredicateType<?> type();
}
