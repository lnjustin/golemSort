package lnjustin.golemsort;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.LookAtMobWithIntervalTask;
import net.minecraft.entity.ai.brain.task.MoveItemsTask;
import net.minecraft.entity.ai.brain.task.RandomTask;
import net.minecraft.entity.ai.brain.task.StrollTask;
import net.minecraft.entity.ai.brain.task.WaitTask;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.CopperGolemEntity;
import net.minecraft.entity.passive.CopperGolemState;
import net.minecraft.inventory.Inventory;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.intprovider.UniformIntProvider;

import java.util.Map;

public final class SmartCopperGolemTasks {
	private static final float WALKING_SPEED = 1.0F;
	private static final float PLAYER_LOOK_RANGE = 6.0F;
	private static final int PLAYER_LOOK_MIN_TICKS = 40;
	private static final int PLAYER_LOOK_MAX_TICKS = 80;
	private static final int IDLE_WAIT_MIN_TICKS = 30;
	private static final int IDLE_WAIT_MAX_TICKS = 60;
	private static final int SOUND_TICK = 9;

	private SmartCopperGolemTasks() {
	}

	public static void addIdleActivities(Brain<CopperGolemEntity> brain) {
		SmartCopperGolemConfig config = CopperGolemFrameSorting.getConfig();
		brain.setTaskList(
			Activity.IDLE,
			ImmutableList.of(
				Pair.of(0, createMoveItemsTask(config)),
				Pair.of(1, LookAtMobWithIntervalTask.follow(EntityType.PLAYER, PLAYER_LOOK_RANGE, UniformIntProvider.create(PLAYER_LOOK_MIN_TICKS, PLAYER_LOOK_MAX_TICKS))),
				Pair.of(2, createRandomIdleTask())
			)
		);
	}

	public static boolean isOutputChest(BlockState state) {
		return state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST);
	}

	private static MoveItemsTask createMoveItemsTask(SmartCopperGolemConfig config) {
		return new MoveItemsTask(
			WALKING_SPEED,
			SmartCopperGolemTasks::isCopperChest,
			SmartCopperGolemTasks::isOutputChest,
			config.horizontalInteractionRange(),
			config.verticalInteractionRange(),
			createInteractionCallbacks(),
			SmartCopperGolemTasks::resetToIdle,
			SmartCopperGolemTasks::isStorageQueued
		);
	}

	private static RandomTask<CopperGolemEntity> createRandomIdleTask() {
		return new RandomTask<>(
			ImmutableMap.of(
				MemoryModuleType.WALK_TARGET, MemoryModuleState.VALUE_ABSENT,
				MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, MemoryModuleState.VALUE_PRESENT
			),
			ImmutableList.of(
				Pair.of(StrollTask.create(WALKING_SPEED, 2, 2), 1),
				Pair.of(new WaitTask(IDLE_WAIT_MIN_TICKS, IDLE_WAIT_MAX_TICKS), 1)
			)
		);
	}

	private static Map<MoveItemsTask.InteractionState, MoveItemsTask.InteractionCallback> createInteractionCallbacks() {
		return Map.of(
			MoveItemsTask.InteractionState.PICKUP_ITEM, createInteractionCallback(CopperGolemState.GETTING_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_NO_ITEM_GET),
			MoveItemsTask.InteractionState.PICKUP_NO_ITEM, createInteractionCallback(CopperGolemState.GETTING_NO_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_NO_ITEM_NO_GET),
			MoveItemsTask.InteractionState.PLACE_ITEM, createInteractionCallback(CopperGolemState.DROPPING_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_ITEM_DROP),
			MoveItemsTask.InteractionState.PLACE_NO_ITEM, createInteractionCallback(CopperGolemState.DROPPING_NO_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_ITEM_NO_DROP)
		);
	}

	private static MoveItemsTask.InteractionCallback createInteractionCallback(CopperGolemState state, SoundEvent sound) {
		return (entity, storage, interactionTicks) -> {
			if (!(entity instanceof CopperGolemEntity golem)) {
				return;
			}

			Inventory inventory = storage.inventory();
			int targetInteractionTime = CopperGolemFrameSorting.getConfig().targetInteractionTime();
			if (interactionTicks == 1) {
				inventory.onOpen(golem);
				golem.setTargetContainerPos(storage.pos());
				golem.setState(state);
			}

			if (interactionTicks == Math.min(SOUND_TICK, targetInteractionTime)) {
				golem.playSoundIfNotSilent(sound);
			}

			if (interactionTicks == targetInteractionTime) {
				if (inventory.getViewingUsers().contains(golem)) {
					inventory.onClose(golem);
				}
				golem.resetTargetContainerPos();
			}
		};
	}

	private static void resetToIdle(PathAwareEntity entity) {
		if (entity instanceof CopperGolemEntity golem) {
			golem.resetTargetContainerPos();
			golem.setState(CopperGolemState.IDLE);
		}
	}

	public static boolean isCopperChest(BlockState state) {
		return state.isIn(BlockTags.COPPER_CHESTS);
	}

	private static boolean isStorageQueued(MoveItemsTask.Storage storage) {
		return storage.blockEntity() instanceof ChestBlockEntity chest && !chest.getViewingUsers().isEmpty();
	}
}
