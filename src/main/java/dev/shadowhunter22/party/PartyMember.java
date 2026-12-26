//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.party;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PartyMember(String name, UUID id, Optional<Identifier> folkloreItem, Role role) {
	public static final Codec<PartyMember> CODEC = RecordCodecBuilder.create(instance ->
	    instance.group(
			Codec.STRING.fieldOf("name").forGetter(PartyMember::name),
			UUIDUtil.CODEC.fieldOf("id").forGetter(PartyMember::id),
			Identifier.CODEC.optionalFieldOf("folklore_item").forGetter(PartyMember::folkloreItem),
			Role.CODEC.fieldOf("role").forGetter(PartyMember::role)
		).apply(instance, PartyMember::new)
	);

	public enum Role implements StringRepresentable {
		UNASSIGNED("unassigned"),
		SURVIVOR("survivor"),
		TRAITOR("traitor");

		public static final Codec<Role> CODEC = StringRepresentable.fromEnum(Role::values);

		private final String role;

		Role(String role) {
			this.role = role;
		}

		@Override
		public String getSerializedName() {
			return this.role;
		}
	}
}
