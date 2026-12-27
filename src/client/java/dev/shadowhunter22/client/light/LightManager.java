//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.light;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import dev.shadowhunter22.world.entity.LightSource;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.phys.Vec3;

public class LightManager {
	private static final Direction[] DIRECTIONS = Direction.values();

	private static Long2IntOpenHashMap LIGHT_MAP = new Long2IntOpenHashMap();

	public static void initialize() {
		ClientTickEvents.END_CLIENT_TICK.register(LightManager::tick);
	}

	private static void tick(Minecraft minecraft) {
    	ClientLevel level = minecraft.level;

		if (level == null) {
			return;
		}

		Set<LightSource> currentLightSources = new HashSet<>();

		for (Entity entity : level.entitiesForRendering()) {
			if (entity instanceof LivingEntity livingEntity && livingEntity.getMainHandItem().is(Items.TORCH) || entity instanceof ItemEntity item && item.getItem().is(Items.TORCH)) { // change to orb item
				currentLightSources.add(lightSourceFromNonLightSourceEntity(entity));
			} else if (entity instanceof LightSource source) {
				currentLightSources.add(source);
			}
		}

		Long2IntOpenHashMap previousLightMap = LIGHT_MAP;
		LIGHT_MAP = buildLightMap(level, currentLightSources);

		markSectionsDirty(minecraft.levelExtractor, previousLightMap, LIGHT_MAP);
	}

	private static LightSource lightSourceFromNonLightSourceEntity(Entity entity) {
		return new LightSource() {
			@Override
			public int getLightLevel() {
				return Blocks.TORCH.defaultBlockState().getLightEmission();
			}

			@Override
			public Vec3 getSourcePosition() {
				return entity.getClientPosition();
			}
		};
	}

	private static Long2IntOpenHashMap buildLightMap(ClientLevel level, Set<LightSource> sources) {
		Long2IntOpenHashMap result = new Long2IntOpenHashMap();

		for (LightSource source : sources) {
			for (Long2IntMap.Entry entry : spreadLight(level, source).long2IntEntrySet()) {
				if (entry.getIntValue() > result.get(entry.getLongKey())) {
					result.put(entry.getLongKey(), entry.getIntValue());
				}
			}
		}

		return result;
	}

	private static Long2IntOpenHashMap spreadLight(ClientLevel level, LightSource source) {
		Long2IntOpenHashMap result = new Long2IntOpenHashMap();
		ArrayDeque<BlockPos> propagationQueue = new ArrayDeque<>();

		Vec3 sourcePosition = source.getSourcePosition();
		BlockPos startPos = BlockPos.containing(sourcePosition);

		int offsetX = (int) (Math.floor((sourcePosition.x - startPos.getX()) * 16) - 8);
		int offsetY = (int) (Math.floor((sourcePosition.y - startPos.getY()) * 16) - 8);
		int offsetZ = (int) (Math.floor((sourcePosition.z - startPos.getZ()) * 16) - 8);

		// find smooth light level between 0-240 (15 * 16, from LightCoordsUtil.MAX_SMOOTH_LIGHT_LEVEL) using manhattan distance
		int manhattanDistance = Math.abs(offsetX) + Math.abs(offsetY) + Math.abs(offsetZ);
		int light = Math.clamp((source.getLightLevel() * 16L) - manhattanDistance, 0, 240);

		if (light <= 0) {
			return result;
		}

		result.put(startPos.asLong(), light);
		propagationQueue.add(startPos);

		while (!propagationQueue.isEmpty()) {
			BlockPos pos = propagationQueue.poll();
			int lightAtPos = result.get(pos.asLong());
			BlockState fromState = level.getBlockState(pos);

			// propagation ftw babyyyyy
			for (Direction direction : DIRECTIONS) {
				BlockPos neighborPos = pos.relative(direction);
				BlockState neighborState = level.getBlockState(neighborPos);

				int dampening = LightEngine.getLightDampeningInto(fromState, neighborState, direction, neighborState.getLightDampening());
				int loss = Math.max(1, dampening) * 16; // again, * 16 to get a smooth light level between 0-240 for smooth lighting AFTER finding the loss of light from dampening

				// find what direction we are heading in; necessary for smooooooooothness
				Direction.Axis axis = direction.getAxis();

				if (dampening <= 1 && pos.get(axis) == startPos.get(axis)) {
					int step = axis.choose(offsetX, offsetY, offsetZ) * direction.getAxisDirection().getStep();

					loss -= 2 * Math.max(0, step);
				}

				int finalLight = lightAtPos - loss;

				if (finalLight > result.get(neighborPos.asLong())) {
					result.put(neighborPos.asLong(), finalLight);
					propagationQueue.add(neighborPos);
				}
			}
		}

		return result;
	}

	public static int getLightLevelAtPos(double x, double y, double z) {
		return LIGHT_MAP.get(BlockPos.containing(x, y, z).asLong());
	}

	// ClientPacketListener#applyLightData -> ClientPacketListener#readSectionList -> ClientLevel#setSectionDirtyWithNeighbors -> LevelExtractor#setSectionRangeDirty/setSectionDirty
	// these methods show how a section is marked dirty to regenerate the lighting at a section pos
	//
	// after all is said and done: TODO: rip mod compat lol (make this work with mods like https://modrinth.com/mod/lambdynamiclights)
	// this whole lighting system can also *probably* be optimized lol
	private static void markSectionsDirty(LevelExtractor extractor, Long2IntOpenHashMap oldLightMap, Long2IntOpenHashMap newLightMap) {
		LongOpenHashSet positions = new LongOpenHashSet(oldLightMap.keySet());
		positions.addAll(newLightMap.keySet());

		LongOpenHashSet sectionsToUpdate = new LongOpenHashSet();

		for (long position : positions) {
			if (oldLightMap.get(position) == newLightMap.get(position)) {
				continue;
			}

			for (int x = -1; x <= 1; ++x) {
				for (int y = -1; y <= 1; ++y) {
					for (int z = -1; z <= 1; ++z) {
						sectionsToUpdate.add(
								SectionPos.asLong(
										SectionPos.blockToSectionCoord(BlockPos.getX(position) + x),
										SectionPos.blockToSectionCoord(BlockPos.getY(position) + y),
										SectionPos.blockToSectionCoord(BlockPos.getZ(position) + z)
								)
						);
					}
				}
			}
		}

		for (long section : sectionsToUpdate) {
			extractor.setSectionDirty(SectionPos.x(section), SectionPos.y(section), SectionPos.z(section));
		}
	}
}
