//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.network.s2c;

import java.util.List;
import java.util.UUID;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.party.PartyMemberClient;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SyncQuestScreenS2CPayload(UUID entityId, List<PartyMemberClient> members, int secondsUntilClose, boolean close) implements CustomPacketPayload {
	private static final Identifier ID = QuestMod.id("sync_party_members_interactions");

	public static final CustomPacketPayload.Type<SyncQuestScreenS2CPayload> TYPE = new CustomPacketPayload.Type<>(ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, SyncQuestScreenS2CPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC,
			SyncQuestScreenS2CPayload::entityId,
			PartyMemberClient.STREAM_CODEC.apply(ByteBufCodecs.list()),
			SyncQuestScreenS2CPayload::members,
			ByteBufCodecs.INT,
			SyncQuestScreenS2CPayload::secondsUntilClose,
			ByteBufCodecs.BOOL,
			SyncQuestScreenS2CPayload::close,
			SyncQuestScreenS2CPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
