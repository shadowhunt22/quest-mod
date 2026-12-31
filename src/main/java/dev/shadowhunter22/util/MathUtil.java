//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.util;

import java.util.List;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

public class MathUtil {
	public static double calculateSpeedToDistance(double distance, int ticks, double drag) {
		if (ticks <= 0) {
			return 0;
		}

		if (Math.abs(1.0 - drag) < 1e-9) {
			return (distance / ticks);
		}

		double numerator = distance * (1 - drag);
		double denominator = 1 - Math.pow(drag, ticks);

		if (Math.abs(denominator) < 1e-12) {
			return (float) (distance / ticks);
		}

		return numerator / denominator;
	}

	public static @Nullable Vec3 calculateCenterPos(Entity origin, List<Entity> entities) {
		if (entities.isEmpty()) {
			return null;
		}

		int n = entities.size() + 1;

		Vec3 originPos = origin.position();
		Vec3 listPositionSum = Vec3.ZERO;

		for (Entity entity : entities) {
			Vec3 entityPos = entity.getEyePosition();

			listPositionSum = listPositionSum.add(entityPos);
		}

		listPositionSum = listPositionSum.add(0, 2.5, 0);

		return new Vec3((originPos.x + listPositionSum.x) / n, (originPos.y + listPositionSum.y) / n, (originPos.z + listPositionSum.z) / n)
				.subtract(originPos);
	}
}
