//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.block.entity;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

public class PedestalBlockEntity extends BlockEntity {
	private Item item = Items.AIR;

	public float oldSpin;
	public float currentSpin;

	public PedestalBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntityTypes.PEDESTAL_BLOCK_ENTITY, pos, state);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);

		output.putString("item", BuiltInRegistries.ITEM.getKey(this.item).toString());
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		String string = input.getStringOr("item", "minecraft:air");

		Identifier id = Identifier.tryParse(string);

		if (id != null) {
			Optional<Holder.Reference<Item>> item = BuiltInRegistries.ITEM.get(id);

			item.ifPresent(itemReference -> this.item = itemReference.value());
		}
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		return this.saveWithoutMetadata(registries);
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, PedestalBlockEntity entity) {
		entity.oldSpin = entity.currentSpin;

		entity.currentSpin += 2.5f;
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		Containers.dropContents(this.level, this.worldPosition, NonNullList.withSize(1, this.item.getDefaultInstance()));
	}

	public Item getItem() {
		return this.item;
	}

	public void setItem(Item item) {
		this.item = item;

		if (item == Items.AIR) {
			this.oldSpin = 0.0f;
			this.currentSpin = 0.0f;
		}
	}
}
