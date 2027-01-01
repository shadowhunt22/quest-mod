//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.block;

import dev.shadowhunter22.world.block.entity.ModBlockEntityTypes;
import dev.shadowhunter22.world.block.entity.PedestalBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

public class PedestalBlock extends BaseEntityBlock {
	public PedestalBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (level.getBlockEntity(pos) instanceof PedestalBlockEntity entity) {
			ItemStack playerItem = player.getItemInHand(hand);

			if (entity.getItem() == Items.AIR && playerItem.is(Items.AIR)) {
				return InteractionResult.PASS;
			}

			if (entity.getItem() != Items.AIR && !playerItem.is(Items.AIR)) {
				return InteractionResult.PASS;
			}

			if (!player.getMainHandItem().is(Items.AIR)) {
				entity.setItem(player.getMainHandItem().getItem());

				if (!player.isCreative()) {
					player.getMainHandItem().consume(1, player);
				}

			} else {
				Item item = entity.getItem();

				player.addItem(new ItemStack(item));

				entity.setItem(Items.AIR);
			}

			return InteractionResult.SUCCESS;
		}

		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
		return level.isClientSide() ? createTickerHelper(
				type,
				ModBlockEntityTypes.PEDESTAL_BLOCK_ENTITY,
				PedestalBlockEntity::tick
		) : null;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PedestalBlockEntity(pos, state);
	}
}
