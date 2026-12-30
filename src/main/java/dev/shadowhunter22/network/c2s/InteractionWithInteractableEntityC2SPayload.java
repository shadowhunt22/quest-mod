//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.network.c2s;

import java.util.UUID;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record InteractionWithInteractableEntityC2SPayload(UUID interactableEntityId, UUID playerId, boolean isStarting) implements CustomPacketPayload {
	public static final Identifier ID = QuestMod.id("interaction_with_interactable_entity_c2s");

	public static final CustomPacketPayload.Type<InteractionWithInteractableEntityC2SPayload> TYPE = new CustomPacketPayload.Type<>(ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, InteractionWithInteractableEntityC2SPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC,
			InteractionWithInteractableEntityC2SPayload::interactableEntityId,
			UUIDUtil.STREAM_CODEC,
			InteractionWithInteractableEntityC2SPayload::playerId,
			ByteBufCodecs.BOOL,
			InteractionWithInteractableEntityC2SPayload::isStarting,
			InteractionWithInteractableEntityC2SPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
