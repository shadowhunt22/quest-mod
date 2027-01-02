//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.attachment;

import java.util.function.BooleanSupplier;

import dev.shadowhunter22.QuestMod;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import com.mojang.serialization.Codec;

public class ModDataAttachmentTypes {
	public static final AttachmentType<Boolean> PLAYER_SWORD_DASHING = AttachmentRegistry.create(
			QuestMod.id("player_sword_dashing"),
			builder -> builder
					.initializer(() -> false)
	);

	public static final AttachmentType<Integer> PLAYER_SWORD_DASHING_TICKS = AttachmentRegistry.create(
			QuestMod.id("player_sword_dashing"),
			builder -> builder
					.initializer(() -> 0)
	);

	public static void initialize() {
	}
}
