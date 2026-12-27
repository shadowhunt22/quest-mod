//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.sounds;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
	public static final SoundEvent ORB_BREAKING = register("entity.orb.breaking");

	public static void initialize() {}

	private static SoundEvent register(String id) {
		Identifier identifier = QuestMod.id(id);

		return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
	}
}
