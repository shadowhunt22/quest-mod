//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.network.c2s;

import java.util.UUID;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.Quest;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TellQuestGuideReadyC2SPayload(UUID entityId, UUID playerId, boolean ready) implements CustomPacketPayload {
	public static final Identifier ID = QuestMod.id("tell_quest_guide_ready");

	public static final CustomPacketPayload.Type<TellQuestGuideReadyC2SPayload> TYPE = new CustomPacketPayload.Type<>(ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, TellQuestGuideReadyC2SPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC,
			TellQuestGuideReadyC2SPayload::entityId,
			UUIDUtil.STREAM_CODEC,
			TellQuestGuideReadyC2SPayload::playerId,
			ByteBufCodecs.BOOL,
			TellQuestGuideReadyC2SPayload::ready,
			TellQuestGuideReadyC2SPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
