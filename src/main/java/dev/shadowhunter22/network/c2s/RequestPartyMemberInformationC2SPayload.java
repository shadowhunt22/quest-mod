//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.network.c2s;

import java.util.UUID;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RequestPartyMemberInformationC2SPayload(UUID entityId) implements CustomPacketPayload {
	private static final Identifier ID = QuestMod.id("request_party_member_information");

	public static final CustomPacketPayload.Type<RequestPartyMemberInformationC2SPayload> TYPE = new CustomPacketPayload.Type<>(ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, RequestPartyMemberInformationC2SPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC,
			RequestPartyMemberInformationC2SPayload::entityId,
			RequestPartyMemberInformationC2SPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
