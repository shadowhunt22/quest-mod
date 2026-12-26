//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest.predicate;

import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.Story;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record QuestUseItemOnPredicate(Holder<Item> item, Holder<Block> block, int target) implements QuestCondition {
	public static final MapCodec<QuestUseItemOnPredicate> CODEC = RecordCodecBuilder.mapCodec(instance ->
		instance.group(
				RegistryCodecs.holder(Registries.ITEM).fieldOf("using").forGetter(QuestUseItemOnPredicate::item),
				RegistryCodecs.holder(Registries.BLOCK).fieldOf("on").forGetter(QuestUseItemOnPredicate::block),
				Codec.intRange(1, 999).fieldOf("required_count").forGetter(QuestUseItemOnPredicate::target)
		).apply(instance, QuestUseItemOnPredicate::new)
	);

	@Override
	public boolean test(QuestContext questContext) {
		return questContext.story().getCurrentQuestProgress() >= this.target;
	}

	@Override
	public boolean onItemUse(Story story, ItemStack stack, BlockState state) {
		if (stack.is(this.item) && state.is(this.block)) {
			return true;
		}

		return QuestCondition.super.onItemUse(story, stack, state);
	}

	@Override
	public QuestPredicateType<?> type() {
		return QuestPredicateType.USE_ITEM_ON;
	}
}
