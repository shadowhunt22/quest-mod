//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest.predicate;

import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.QuestLookup;

import net.minecraft.resources.Identifier;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record QuestCurrentQuestPredicate(Identifier questId) implements QuestCondition {
	public static final MapCodec<QuestCurrentQuestPredicate> CODEC = RecordCodecBuilder.mapCodec(instance ->
			instance.group(
				Identifier.CODEC.fieldOf("quest").forGetter(QuestCurrentQuestPredicate::questId)
			).apply(instance, QuestCurrentQuestPredicate::new)
	);

	@Override
	public boolean test(QuestContext context) {
		Quest quest = context.story().getCurrentQuest();

		if (quest == null) {
			return this.questId.equals(Quest.NONE);
		}

		return QuestLookup.lookupId(context.level().registryAccess(), quest).equals(this.questId);
	}

	@Override
	public QuestPredicateType<?> type() {
		return QuestPredicateType.CURRENT_QUEST;
	}
}
