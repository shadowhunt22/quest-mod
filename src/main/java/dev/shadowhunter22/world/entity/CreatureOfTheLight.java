//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.SequencedSet;
import java.util.UUID;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.party.PartyMember;
import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.QuestInteraction;
import dev.shadowhunter22.quest.Story;
import dev.shadowhunter22.world.entity.ai.goal.ChaseMoveGoal;
import dev.shadowhunter22.world.entity.ai.goal.DashAttackGoal;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

public class CreatureOfTheLight extends PhaseBossEntity implements InteractableEntity {
	private final SequencedSet<UUID> playersInteracting = new LinkedHashSet<>();

	public CreatureOfTheLight(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);

		this.moveControl = new FlyingMoveControl<>(this, 20, true);

		this.setItemInHand(InteractionHand.MAIN_HAND, Items.NETHERITE_SWORD.getDefaultInstance());
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();

		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new RandomMoveGoal());

		this.goalSelector.addGoal(2, new DashAttackGoal(this));
		this.goalSelector.addGoal(3, new ChaseMoveGoal(this));
	}

	@Override
	protected Component getBossEventTitle() {
		return Component.literal("Creature of the Light");
	}

	@Override
	protected PathNavigation createNavigation(final Level level) {
		FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);

		flyingPathNavigation.setCanOpenDoors(false);
		flyingPathNavigation.setCanFloat(true);
		flyingPathNavigation.setRequiredPathLength(48.0f);

		return flyingPathNavigation;
	}

	@Override
	public void tick() {
		super.tick();

		if (this.level().isClientSide()) {
			return;
		}

		this.setNoGravity(true);

		this.fallDistance = 0;
	}

	@Override
	protected void tickPhase() {
		System.out.println(this.getPhase());

		switch (this.getPhase()) {
			case IDLING -> {
				this.lookControl.setLookAt(
						this.threats.getFirst()
				);

				if (this.getPhaseTicks() < 60) {
					return;
				}

				if (this.hasLineOfSight()) {
					this.setPhase(Phase.CHASING);
				}
			}
			case CHASING -> {
				Entity threat = this.threats.getFirst();

				double distance = this.distanceToSqr(threat);

				System.out.println(distance);

				if (!this.hasLineOfSight()) {
					this.setPhase(Phase.IDLING);
				} else if (this.getPhaseTicks() > 20 && distance < 144) {
					this.setPhase(Phase.SPECIAL_MOVE);
				}
			}
			case SPECIAL_MOVE -> {
				if (this.getPhaseTicks() < 50) {
					return;
				}

				double speed = this.getDeltaMovement().lengthSqr();

				if (speed < 0.04) {
					this.setPhase(Phase.RECOVERING);
				}
			}
			// TODO: ADD RETREAT PHASE
			case RECOVERING -> {
				if (this.getPhaseTicks() < 20) {
					return;
				}

				Entity threat = this.threats.getFirst();

				double distance = this.distanceToSqr(threat);
				boolean hasLineOfSight = this.hasLineOfSight();

				if (!hasLineOfSight || distance > 400) {
					this.setPhase(Phase.IDLING);
				} else if (distance < 144) {
					this.setPhase(Phase.SPECIAL_MOVE);
				} else {
					this.setPhase(Phase.CHASING);
				}
			}
		}

		if (this.threats.isEmpty()) {
			return;
		}

		Entity threat = this.threats.getFirst(); // TODO: IMPLEMENT A TARGET FIELD (IN PARENT CLASS?)

		if (this.isInBossMode() && this.getBoundingBox().inflate(1.3).intersects(threat.getBoundingBox())) {
			this.doHurtTarget((ServerLevel) this.level(), threat);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();

		if (this.level().isClientSide()) {
			return;
		}

		Entity target = this.getLookTarget();

		if (target != null) {
			double dx = target.getX() - this.getX();
			double dz = target.getZ() - this.getZ();

			float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
			float finalBodyYaw = Mth.rotLerp(0.25f, this.yBodyRot, targetYaw);

			this.setYRot(finalBodyYaw);
			this.setYBodyRot(finalBodyYaw);
		}
	}

	@Override
	public void travel(Vec3 input) {
		if (!this.isInteracting()) {
			this.travelFlying(input, this.getSpeed());
		}
	}

	@Override
	public void findThreats() {
		if (this.level().isClientSide()) {
			return;
		}

		this.threats.clear();

		MinecraftServer server = this.level().getServer();

		if (server == null) {
			return;
		}

		for (PartyMember partyMember : QuestMod.getSavedStoryData(server).getPartyMembers()) {
			this.threats.add(this.level().getPlayerByUUID(partyMember.id()));
		}

		if (this.isInBossMode()) {
			for (Entity threat : this.threats) {
				if (threat instanceof Player player) {
					this.bossEvent.addPlayer((ServerPlayer) player);
				}
			}
		}
	}

	private @Nullable Entity getLookTarget() {
		while (!this.playersInteracting.isEmpty()) {
			UUID focus = this.playersInteracting.getFirst();

			Entity target = this.level().getEntity(focus);

			if (target != null) {
				return target;
			}

			this.playersInteracting.remove(focus);
		}

		return !this.threats.isEmpty() && this.isInBossMode() ? this.threats.getFirst() : null;
	}

	private boolean hasLineOfSight() {
		return !this.threats.isEmpty() && this.threats.getFirst().asLivingEntity().hasLineOfSight(this);
	}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState onState, BlockPos pos) {
		if (onGround) {
			this.setDeltaMovement(this.getDeltaMovement().x, 0.25f, this.getDeltaMovement().z);
		}
	}

	@Override
	public void startInteraction(Player player) {
		this.playersInteracting.add(player.getUUID());
	}

	@Override
	public void endInteraction(Player player) {
		this.playersInteracting.remove(player.getUUID());

		MinecraftServer server = this.level().getServer();

		if (server != null) {
			Story story = QuestMod.getSavedStoryData(server);
			Quest quest = story.getCurrentQuest();

			if (quest == null) {
				return;
			}

			QuestInteraction interaction = quest.getQuestInteraction(server.registryAccess());

			if (interaction == null) {
				return;
			}

			QuestInteraction.Entry entry = interaction.resolve(new QuestContext((ServerLevel) this.level(), story, player, this));

			if (entry != null && entry.action() != null) {
				if (entry.action() == QuestInteraction.Action.START_CREATURE_OF_THE_LIGHT_FIGHT) {
					this.setIsInBossMode(true);

					// TODO: THROW AN ORB OUT

					this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
				}
			}
		}
	}

	@Override
	public boolean isInteracting() {
		return !this.playersInteracting.isEmpty();
	}

	@Override
	public boolean isInteractable() {
		return !this.isInBossMode();
	}

	class RandomMoveGoal extends Goal {
		private int TICKS_TO_MOVE_TO_TARGET = 20;

		private @Nullable BlockPos targetMovePos = null;
		private int remainingTicksToMoveToTarget = 0;

		public RandomMoveGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (CreatureOfTheLight.this.isInBossMode()) {
				return false;
			}

			Entity player = CreatureOfTheLight.this.level().getNearestPlayer(CreatureOfTheLight.this, 16);

			if (player == null && !CreatureOfTheLight.this.isInBossMode()) {
				this.targetMovePos = this.getNextTargetPos();

				this.TICKS_TO_MOVE_TO_TARGET = 80;
			} else if (!player.isSpectator()) {
				boolean flip = CreatureOfTheLight.this.random.nextBoolean();

				this.targetMovePos = player.blockPosition().offset(
						CreatureOfTheLight.this.random.nextInt(12) * (flip ? -1 : 1),
						1,
						CreatureOfTheLight.this.random.nextInt(12) * (flip ? -1 : 1)
				);

				this.TICKS_TO_MOVE_TO_TARGET = 20;
			}

			this.remainingTicksToMoveToTarget = this.TICKS_TO_MOVE_TO_TARGET;

			return this.targetMovePos != null;
		}

		@Override
		public boolean canContinueToUse() {
			if (this.targetMovePos == null || this.remainingTicksToMoveToTarget <= 0) {
				return false;
			}

			return !CreatureOfTheLight.this.isInBossMode() && CreatureOfTheLight.this.distanceToSqr(
					this.targetMovePos.getX() + 0.5,
					this.targetMovePos.getY() + 0.5,
					this.targetMovePos.getZ() + 0.5
			) > 2.25;
		}

		@Override
		public void tick() {
			this.remainingTicksToMoveToTarget--;

			if (!CreatureOfTheLight.this.getMoveControl().hasWanted() && this.targetMovePos != null) {
				CreatureOfTheLight.this.getMoveControl().setWantedPosition(
						this.targetMovePos.getX(),
						this.targetMovePos.getY(),
						this.targetMovePos.getZ(),
						1.5
				);
			}
		}

		@Override
		public void start() {
			this.remainingTicksToMoveToTarget = this.TICKS_TO_MOVE_TO_TARGET;

			this.targetMovePos = this.getNextTargetPos();

			if (this.targetMovePos == null) {
				return;
			}

			CreatureOfTheLight.this.getMoveControl().setWantedPosition(
					this.targetMovePos.getX() + 0.5,
					this.targetMovePos.getY() + 0.5,
					this.targetMovePos.getZ() + 0.5,
					3
			);
		}

		@Override
		public void stop() {
			this.targetMovePos = null;
			this.remainingTicksToMoveToTarget = 0;
		}

		public @Nullable BlockPos getNextTargetPos() {
			BlockPos origin = CreatureOfTheLight.this.blockPosition();
			BlockPos stepPos = origin;

			int steps = 0;

			while (CreatureOfTheLight.this.level().isEmptyBlock(stepPos) && steps <= 100) {
				stepPos = stepPos.below();

				steps++;
			}

			int y = steps > 5 ? 2 : 6;

			BlockPos target = origin.offset(
					CreatureOfTheLight.this.random.nextInt(8) - 3,
					CreatureOfTheLight.this.random.nextInt(y) - 1,
					CreatureOfTheLight.this.random.nextInt(8) - 3
			);

			return CreatureOfTheLight.this.level().isEmptyBlock(target) ? target : null;
		}
	}
}
