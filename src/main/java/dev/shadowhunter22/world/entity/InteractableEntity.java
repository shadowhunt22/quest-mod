//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import net.minecraft.world.entity.player.Player;

public interface InteractableEntity {
	void startInteraction(Player player);
	void endInteraction(Player player);

	boolean isInteracting();

	boolean shouldRenderKey();
}
