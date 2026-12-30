//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest.predicate;

import dev.shadowhunter22.quest.QuestContext;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record QuestHasItemPredicate(Holder<Item> item) implements QuestCondition {
	public static final MapCodec<QuestHasItemPredicate> CODEC = RecordCodecBuilder.mapCodec(instance ->
			instance.group(
					RegistryCodecs.holder(Registries.ITEM).fieldOf("item").forGetter(QuestHasItemPredicate::item)
			).apply(instance, QuestHasItemPredicate::new)
	);

	@Override
	public boolean test(QuestContext context) {
		if (context.source() instanceof Player player) {
			return player.getInventory().contains(new ItemStack(this.item.value()));
		}

		return false;
	}

	@Override
	public QuestPredicateType<?> type() {
		return QuestPredicateType.HAS_ITEM;
	}
}
