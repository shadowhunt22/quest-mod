//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.party;

import java.util.UUID;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PartyMemberClient(String name, UUID id, boolean isInteracting, boolean isReady) {
	public static final StreamCodec<RegistryFriendlyByteBuf, PartyMemberClient> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8,
			PartyMemberClient::name,
			UUIDUtil.STREAM_CODEC,
			PartyMemberClient::id,
			ByteBufCodecs.BOOL,
			PartyMemberClient::isInteracting,
			ByteBufCodecs.BOOL,
			PartyMemberClient::isReady,
			PartyMemberClient::new
	);
}
