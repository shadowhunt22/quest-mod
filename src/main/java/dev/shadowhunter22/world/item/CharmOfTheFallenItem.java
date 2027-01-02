//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.item;

import java.util.ArrayList;
import java.util.List;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.party.PartyMember;
import dev.shadowhunter22.quest.Story;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import org.jspecify.annotations.Nullable;

public class CharmOfTheFallenItem extends FolkloreItem{
	public CharmOfTheFallenItem(Properties properties) {
		super(properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		if (owner instanceof Player player) {
			if (!this.isHolding(player)) {
				return;
			}

			List<Player> players = this.getNearbyPartyMembers(level, owner.getBoundingBox().inflate(8));

			for (Player nearbyPlayer : players) {
				nearbyPlayer.addEffect(
						new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, false, true)
				);
			}
		}
	}

	private List<Player> getNearbyPartyMembers(ServerLevel level, AABB bb) {
		List<Player> players = new ArrayList<>();

		Story story = QuestMod.getSavedStoryData(level.getServer());

		for (PartyMember member : story.getPartyMembers().stream().toList()) {
			Player player = level.getPlayerByUUID(member.id());

			if (player == null) {
				continue;
			}

			if (bb.contains(player.getX(), player.getY(), player.getZ())) {
				players.add(player);
			}
		}

		return players;
	}

	private boolean isHolding(Player player) {
		return player.getMainHandItem().is(ModItems.CHARM_OF_THE_FALLEN) || player.getOffhandItem().is(ModItems.CHARM_OF_THE_FALLEN);
	}
}
