//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity.type;

import dev.shadowhunter22.world.entity.CreatureOfTheLight;
import dev.shadowhunter22.world.entity.Orb;
import dev.shadowhunter22.world.entity.QuestGuideVillager;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.allay.Allay;

public class ModEntityTypes {
	public static final EntityType<Orb> ORB = register(
			ModEntityTypeIds.ORB,
			EntityType.Builder.of(Orb::new, MobCategory.MISC)
					.noLootTable()
					.sized(0.5f, 0.5f),
			Orb.createAttributes()
	);

	public static final EntityType<CreatureOfTheLight> CREATURE_OF_THE_LIGHT = register(
			ModEntityTypeIds.CREATURE_OF_THE_LIGHT,
			EntityType.Builder.of(CreatureOfTheLight::new, MobCategory.CREATURE)
					.sized(0.35F, 0.6F)
					.eyeHeight(0.36F),
			Allay.createAttributes()
					.add(Attributes.ATTACK_DAMAGE, 4.0)
	);

	public static final EntityType<QuestGuideVillager> QUEST_GUIDE_VILLAGER = register(
			ModEntityTypeIds.QUEST_GUIDE_VILLAGER,
			EntityType.Builder.of(QuestGuideVillager::new, MobCategory.MISC)
					.sized(0.6F, 1.95F)
					.eyeHeight(1.62F)
					.clientTrackingRange(10),
			LivingEntity.createLivingAttributes()
					.add(Attributes.FOLLOW_RANGE, 32)
	);

	private static <T extends LivingEntity> EntityType<T> register(ResourceKey<EntityType<?>> key, EntityType.Builder<T> builder) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static <T extends LivingEntity> EntityType<T> register(final ResourceKey<EntityType<?>> id, final EntityType.Builder<T> builder, AttributeSupplier.Builder attributes) {
		EntityType<T> entityType = register(id, builder);
		FabricDefaultAttributeRegistry.register(entityType, attributes);

		return entityType;
	}

	public static void initialize() {}
}
