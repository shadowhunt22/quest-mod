//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import net.minecraft.world.phys.Vec3;

public interface LightSource {
	int getLightLevel();

	Vec3 getSourcePosition();
}
