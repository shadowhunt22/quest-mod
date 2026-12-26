//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import org.jspecify.annotations.Nullable;

public record QuestContext(ServerLevel level, Story story, @Nullable Entity source, @Nullable Entity target) {
}
