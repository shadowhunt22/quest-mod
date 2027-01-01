//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.predicate.QuestCondition;

import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jspecify.annotations.Nullable;

public record QuestInteraction(List<Entry> entries, Identifier entityId) {
	public static final Codec<QuestInteraction> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					Entry.CODEC.listOf().fieldOf("interactions").forGetter(QuestInteraction::entries),
					Identifier.CODEC.fieldOf("entity").forGetter(QuestInteraction::entityId)
			).apply(instance, QuestInteraction::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, QuestInteraction> STREAM_CODEC = StreamCodec.composite(
			Entry.ENTRY_LIST_STREAM_CODEC,
			QuestInteraction::entries,
			Identifier.STREAM_CODEC,
			QuestInteraction::entityId,
			QuestInteraction::new
	);

	public @Nullable Entry resolve(QuestContext context) {
		Entry matchedEntry = null;

		for (Entry entry : this.entries) {
			if (entry.condition == null) {
				return entry;
			}

			if (entry.condition.test(context)) {
				matchedEntry = entry;

				break;
			}
		}

		return matchedEntry;
	}

	public record Entry(@Nullable QuestCondition condition, List<String> dialogue, boolean obfuscated, @Nullable Action action) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					QuestCondition.CODEC.optionalFieldOf("condition").forGetter(entry -> Optional.ofNullable(entry.condition)),
					Codec.STRING.listOf().fieldOf("dialogue").forGetter(Entry::dialogue),
					Codec.BOOL.optionalFieldOf("obfuscated", false).forGetter(Entry::obfuscated),
					Action.CODEC.optionalFieldOf("action").forGetter(entry -> Optional.ofNullable(entry.action))
			).apply(
					instance,
					(condition, dialogue, obfuscated, action) -> new Entry(condition.orElse(null), dialogue, obfuscated, action.orElse(null))
			)
		);

		public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.of(
				Entry::encode,
				Entry::decode
		);

		public static final StreamCodec<RegistryFriendlyByteBuf, List<Entry>> ENTRY_LIST_STREAM_CODEC = StreamCodec.of(
				(output, entries) -> {
					output.writeInt(entries.size());

					for (Entry entry : entries) {
						Entry.STREAM_CODEC.encode(output, entry);
					}
				},
				(input) -> {
					int size = input.readInt();

					List<Entry> entries = new ArrayList<>(size);

					for (int i = 0; i < size; i++) {
						entries.add(Entry.STREAM_CODEC.decode(input));
					}

					return entries;
				}
		);

		private static void encode(final RegistryFriendlyByteBuf output, final Entry entry) {
			if (entry.condition != null) {
				output.writeBoolean(true);

				DynamicOps<Tag> ops = output.registries().createSerializationContext(NbtOps.INSTANCE);

				Tag tag = QuestCondition.CODEC.encodeStart(ops, entry.condition)
						.getOrThrow(error -> new EncoderException("Failed to encode QuestCondition: " + error));

				output.writeNbt(tag);
			} else {
				output.writeBoolean(false);
			}

			int listSize = entry.dialogue.size();
			output.writeInt(listSize);

			for (int i = 0; i < listSize; i++) {
				output.writeUtf(entry.dialogue.get(i));
			}

			output.writeBoolean(entry.obfuscated);

			if (entry.action != null) {
				output.writeBoolean(true);
				output.writeVarInt(entry.action.ordinal());
			} else {
				output.writeBoolean(false);
			}
		}

		private static Entry decode(final RegistryFriendlyByteBuf input) {
			boolean hasCondition = input.readBoolean();

			QuestCondition condition = null;

			if (hasCondition) {
				Tag tag = input.readNbt();

				DynamicOps<Tag> ops = input.registries().createSerializationContext(NbtOps.INSTANCE);

				condition = QuestCondition.CODEC.decode(ops, tag)
						.getOrThrow(error -> new DecoderException("Failed to decode QuestCondition: " + error))
						.getFirst();
			}

			List<String> dialogue = new ArrayList<>();
			int listSize = input.readInt();

			for (int i = 0; i < listSize; i++) {
				dialogue.add(input.readUtf());
			}

			boolean obfuscated = input.readBoolean();

			boolean hasAction = input.readBoolean();
			Action action = null;

			if (hasAction) {
				int index = input.readVarInt();
				action = Action.values()[index];
			}

			return new Entry(condition, dialogue, obfuscated, action);
		}
	}

	public enum Action implements StringRepresentable {
		START_CREATURE_OF_THE_LIGHT_FIGHT("start_creature_of_the_light_fight");

		public static final Codec<Action> CODEC = StringRepresentable.fromEnum(Action::values);

		private final String name;
		private final Identifier id;

		Action(String name) {
			this.name = name;
			this.id = QuestMod.id(name);
		}

		public Identifier getId() {
			return this.id;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}
}
