//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public abstract class PhaseBossEntity extends PathfinderMob {
	private static final EntityDataAccessor<Boolean> IS_IN_BOSS_MODE = SynchedEntityData.defineId(PhaseBossEntity.class, EntityDataSerializers.BOOLEAN);

	protected final ServerBossEvent bossEvent = new ServerBossEvent(
			Mth.createInsecureUUID(this.random), this.getBossEventTitle(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10
	);

	protected final List<Entity> threats = new ArrayList<>();

	private Phase phase = Phase.IDLING;
	private int phaseTicks = 0;

	public PhaseBossEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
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
	public void tick() {
		super.tick();

		if (this.level().isClientSide()) {
			return;
		}

		if (this.isInBossMode()) {
			this.findThreats();

			++this.phaseTicks;

			this.tickPhase();
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);

		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
	}

	public void findThreats() {

	}

	public List<Entity> getThreats() {
		return this.threats;
	}

	public Phase getPhase() {
		return this.phase;
	}

	public void setPhase(Phase value) {
		if (this.phase == value) {
			return;
		}

		this.phase = value;
		this.phaseTicks = 0;
	}

	protected abstract void tickPhase();

	protected abstract Component getBossEventTitle();

	public boolean isInBossMode() {
		return this.entityData.get(IS_IN_BOSS_MODE);
	}

	public void setIsInBossMode(boolean value) {
		this.entityData.set(IS_IN_BOSS_MODE, value);
	}

	protected int getPhaseTicks() {
		return this.phaseTicks;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);

		this.bossEvent.setProgress(0f);
		this.bossEvent.removeAllPlayers();
	}

	@Override
	public void remove(RemovalReason reason) {
		super.remove(reason);

		this.setIsInBossMode(false);
		this.bossEvent.setVisible(false);
	}

	public enum Phase {
		IDLING,
		STUNNED,
		CHASING,
		SPECIAL_MOVE,
		RETREATING,
		RECOVERING
	}
}
