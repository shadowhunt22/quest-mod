//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest.predicate;

import dev.shadowhunter22.quest.QuestContext;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record QuestKilledEntityPredicate(Identifier entityId) implements QuestCondition {
    public static MapCodec<QuestKilledEntityPredicate> CODEC = RecordCodecBuilder.mapCodec(instance ->
		instance.group(
			Identifier.CODEC.fieldOf("entity").forGetter(QuestKilledEntityPredicate::entityId)
		).apply(instance, QuestKilledEntityPredicate::new)
	);

	@Override
	public boolean test(QuestContext context) {
		if (!(context.source() instanceof ServerPlayer) || context.target() == null) {
			return false;
		}

		return BuiltInRegistries.ENTITY_TYPE.getKey(context.target().getType()).equals(this.entityId);
	}

	@Override
	public QuestPredicateType<?> type() {
		return QuestPredicateType.KILLED_ENTITY;
	}
}
