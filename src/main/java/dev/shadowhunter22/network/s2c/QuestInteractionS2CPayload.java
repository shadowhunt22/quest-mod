//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.network.s2c;

import java.util.UUID;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestInteraction;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record QuestInteractionS2CPayload(UUID entityId, QuestInteraction.Entry interaction) implements CustomPacketPayload {
	public static final Identifier ID = QuestMod.id("quest_interaction");

	public static final CustomPacketPayload.Type<QuestInteractionS2CPayload> TYPE = new CustomPacketPayload.Type<>(ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, QuestInteractionS2CPayload> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC,
			QuestInteractionS2CPayload::entityId,
			QuestInteraction.Entry.STREAM_CODEC,
			QuestInteractionS2CPayload::interaction,
			QuestInteractionS2CPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
