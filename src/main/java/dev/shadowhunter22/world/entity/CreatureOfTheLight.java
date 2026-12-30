//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;
import java.util.UUID;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.QuestInteraction;
import dev.shadowhunter22.quest.Story;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

public class CreatureOfTheLight extends Monster implements InteractableEntity {
	private final List<Entity> threats = new ArrayList<>();

	private static final EntityDataAccessor<Boolean> IS_IN_BOSS_MODE = SynchedEntityData.defineId(CreatureOfTheLight.class, EntityDataSerializers.BOOLEAN);

	private boolean dashActive = false;
	private int dashCooldown = 0;

	private final SequencedSet<UUID> playersInteracting = new LinkedHashSet<>();

	public CreatureOfTheLight(EntityType<? extends Monster> type, Level level) {
		super(type, level);

		this.moveControl = new FlyingMoveControl<>(this, 20, true);

		this.setItemInHand(InteractionHand.MAIN_HAND, Items.NETHERITE_SWORD.getDefaultInstance());
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();

		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new DashAttackGoal(this, false));
		this.goalSelector.addGoal(2, new RandomMoveGoal());
	}

	@Override
	public boolean isPersistenceRequired() {
		return true;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);

		builder.define(IS_IN_BOSS_MODE, false);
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

		this.findThreats();

		Entity threat = CreatureOfTheLight.this.threats.getFirst();

		if (this.isInBossMode() && CreatureOfTheLight.this.getBoundingBox().inflate(1.3).intersects(threat.getBoundingBox())) {
			CreatureOfTheLight.this.doHurtTarget((ServerLevel) this.level(), threat);
		}

		this.fallDistance = 0;

		if (this.dashCooldown > 0) {
			this.dashCooldown--;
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

	private void findThreats() {
		this.threats.clear();
		this.threats.add(this.level().getNearestPlayer(this, 1000));
	}

	@Nullable
	private Entity getLookTarget() {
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

	private boolean canRandomMove() {
		return !this.dashActive && (!this.isInBossMode() || this.dashCooldown > 0 || !this.hasLineOfSight());
	}

	private boolean hasLineOfSight() {
		return !this.threats.isEmpty() && this.threats.getFirst().asLivingEntity().hasLineOfSight(this);
	}

	public boolean isInBossMode() {
		return this.entityData.get(IS_IN_BOSS_MODE);
	}

	public void setIsInBossMode(boolean value) {
		this.entityData.set(IS_IN_BOSS_MODE, value);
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
				}
			}
		}
	}

	@Override
	public boolean isInteracting() {
		return !this.playersInteracting.isEmpty();
	}

	@Override
	public boolean shouldRenderKey() {
		return !this.isInBossMode();
	}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState onState, BlockPos pos) {
		if (onGround) {
			this.setDeltaMovement(this.getDeltaMovement().x, 0.25f, this.getDeltaMovement().z);
		}
	}

	@Override
	public void travel(Vec3 input) {
		if (!this.isInteracting()) {
			this.travelFlying(input, this.getSpeed());
		}
	}

	// move this entire thing that is backed by states lol
	// this is the most horrendous code I have written,
	// especially with all of the NPEs that could happen.

	private class DashAttackGoal extends TargetGoal {
		private static final int DEFAULT_ATTACK_COOLDOWN = 120;
		private static final int DEFAULT_CHARGING_TIME = 10;

		int charging = 0;

		private Vec3 lastThreatPos = Vec3.ZERO;
		private Vec3 trackedThreatVelocity = Vec3.ZERO;

		DashAttackGoal(Mob mob, boolean mustSee) {
			super(mob, mustSee);

			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return CreatureOfTheLight.this.isInBossMode() && !CreatureOfTheLight.this.threats.isEmpty() && CreatureOfTheLight.this.hasLineOfSight(CreatureOfTheLight.this.threats.getFirst()) && CreatureOfTheLight.this.dashCooldown == 0;
		}

		@Override
		public boolean canContinueToUse() {
			if (!CreatureOfTheLight.this.isInBossMode() || CreatureOfTheLight.this.threats.isEmpty()) {
				return false;
			}

			if (!CreatureOfTheLight.this.hasLineOfSight(CreatureOfTheLight.this.threats.getFirst())) {
				return false;
			}

			return CreatureOfTheLight.this.dashCooldown == 0 || CreatureOfTheLight.this.dashCooldown > 80;
		}

		@Override
		public void start() {
			CreatureOfTheLight.this.dashActive = true;

			this.charging = 0;

			if (CreatureOfTheLight.this.threats.getFirst() != null) {
				this.lastThreatPos = CreatureOfTheLight.this.threats.getFirst().getEyePosition();
			}
		}

		@Override
		public void stop() {
			CreatureOfTheLight.this.dashActive = false;

			this.charging = 0;
			this.lastThreatPos = Vec3.ZERO;
			this.trackedThreatVelocity = Vec3.ZERO;
		}

		@Override
		public void tick() {
			if (CreatureOfTheLight.this.dashCooldown > 45) {
				Entity threat = CreatureOfTheLight.this.threats.getFirst();

				Vec3 velocity = CreatureOfTheLight.this.getDeltaMovement();
				double speed = velocity.length();

				if (speed > 0.05) {
					Vec3 threatPos = threat.getEyePosition().subtract(CreatureOfTheLight.this.getEyePosition()).normalize();
					Vec3 steeredMovement = velocity.normalize().scale(0.85).add(threatPos.scale(0.15)).normalize().scale(speed);

					CreatureOfTheLight.this.setDeltaMovement(steeredMovement);
				}
			}

			if (CreatureOfTheLight.this.dashCooldown == 0) {
				this.charging++;

				Entity threat = CreatureOfTheLight.this.threats.getFirst();
				this.mob.getLookControl().setLookAt(threat.getX(), threat.getEyeY(), threat.getZ());

				Vec3 instantVel = threat.position().subtract(this.lastThreatPos);

				this.trackedThreatVelocity = this.trackedThreatVelocity.scale(0.6).add(instantVel.scale(0.4));
				this.lastThreatPos = threat.position();

				if (this.charging > DEFAULT_CHARGING_TIME) {
					this.charging = 0;

					this.dash();
				}
			}
		}

		private void dash() {
			Entity threat = CreatureOfTheLight.this.threats.getFirst();

			int ticks = 10;

			Vec3 threatPos = this.predictThreatNextPos(threat, ticks);
			Vec3 selfPos = CreatureOfTheLight.this.position();

			Vec3 vector = new Vec3(threatPos.x - selfPos.x, threatPos.y - selfPos.y, threatPos.z - selfPos.z);

			double distance = vector.length();
			double drag = 0.91;

			vector = vector.normalize().scale(this.calculateDashSpeed(distance, ticks, drag));

			CreatureOfTheLight.this.setDeltaMovement(vector);

			CreatureOfTheLight.this.dashCooldown = DEFAULT_ATTACK_COOLDOWN;
		}

		private Vec3 predictThreatNextPos(Entity threat, int ticks) {
			Vec3 pos = threat.getEyePosition();
			Vec3 velocity = this.trackedThreatVelocity;

			boolean onGround = threat.onGround();

			if (onGround) {
				velocity = new Vec3(velocity.x, 0.0, velocity.z);
			}

			double drag = 0.91;

			for (int i = 0; i < ticks; i++) {
				Vec3 nextPos = pos.add(velocity);

				if (!onGround) {
					velocity = new Vec3(velocity.x * drag, (velocity.y - 0.08) * 0.98, velocity.z * drag);
				}

				pos = nextPos;
			}

			return pos;
		}

		private double calculateDashSpeed(double distance, int ticks, double drag) {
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
	}

	private class RandomMoveGoal extends Goal {
		private int TICKS_TO_MOVE_TO_TARGET = 20;

		private final CreatureOfTheLight self = CreatureOfTheLight.this;

		private @Nullable BlockPos targetMovePos = null;
		private int remainingTicksToMoveToTarget = 0;

		public RandomMoveGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (!CreatureOfTheLight.this.canRandomMove()) {
				return false;
			}

			Entity player = this.self.level().getNearestPlayer(this.self, 16);

			if (player == null && !CreatureOfTheLight.this.isInBossMode()) {
				this.targetMovePos = this.getNextTargetPos();

				this.TICKS_TO_MOVE_TO_TARGET = 80;
			} else if (!player.isSpectator()) {
				boolean flip = this.self.random.nextBoolean();

				this.targetMovePos = player.blockPosition().offset(
						this.self.random.nextInt(12) * (flip ? -1 : 1),
						2,
						this.self.random.nextInt(12) * (flip ? -1 : 1)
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

			return CreatureOfTheLight.this.canRandomMove() && CreatureOfTheLight.this.distanceToSqr(
					this.targetMovePos.getX() + 0.5,
					this.targetMovePos.getY() + 0.5,
					this.targetMovePos.getZ() + 0.5
			) > 2.25;
		}

		@Override
		public void tick() {
			this.remainingTicksToMoveToTarget--;

			if (!CreatureOfTheLight.this.getMoveControl().hasWanted()) {
				CreatureOfTheLight.this.moveControl.setWantedPosition(
						this.targetMovePos.getX(),
						this.targetMovePos.getY(),
						this.targetMovePos.getZ(),
						1.5
				);
			}

			if (CreatureOfTheLight.this.isInBossMode()) {
				if (!CreatureOfTheLight.this.threats.isEmpty()) {
					CreatureOfTheLight.this.lookControl.setLookAt(
							CreatureOfTheLight.this.threats.getFirst()
					);
				}
			}
		}

		@Override
		public void start() {
			this.remainingTicksToMoveToTarget = this.TICKS_TO_MOVE_TO_TARGET;

			if (this.targetMovePos == null) {
				return;
			}

			this.self.getMoveControl().setWantedPosition(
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
			BlockPos origin = this.self.blockPosition();
			BlockPos stepPos = origin;

			int steps = 0;

			while (this.self.level().isEmptyBlock(stepPos) && steps <= 100) {
				stepPos = stepPos.below();

				steps++;
			}

			int y = steps > 5 ? 2 : 6;

			BlockPos target = origin.offset(
					this.self.random.nextInt(8) - 3,
					this.self.random.nextInt(y) - 1,
					this.self.random.nextInt(8) - 3
			);

			return this.self.level().isEmptyBlock(target) ? target : null;
		}
	}
}
