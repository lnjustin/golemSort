package lnjustin.golemsort;

import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ai.brain.task.MoveItemsTask;
import net.minecraft.entity.decoration.GlowItemFrameEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.CopperGolemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import net.minecraft.entity.ai.pathing.Path;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class ChestFrameMatcher {
	private static final int INVALID_SCORE = -1;
	private static final int FALLBACK_SCORE = 100;
	private static final int CATEGORY_MIXED_SCORE = 250;
	private static final int CATEGORY_SPARSE_BASE_SCORE = 350;
	private static final int CATEGORY_EXISTING_ITEM_SCORE = 400;
	private static final int FOCUSED_CATEGORY_MIXED_SCORE = 410;
	private static final int FOCUSED_CATEGORY_SPARSE_BASE_SCORE = 430;
	private static final int FOCUSED_CATEGORY_EXISTING_ITEM_SCORE = 440;
	private static final int MANUAL_OVERRIDE_EXISTING_ITEM_SCORE = 445;
	private static final int LOCATION_CATEGORY_MIXED_SCORE = 150;
	private static final int LOCATION_CATEGORY_SPARSE_BASE_SCORE = 190;
	private static final int LOCATION_CATEGORY_EXISTING_ITEM_SCORE = 225;
	private static final int EXACT_MATCH_SCORE = 450;
	private static final int EXACT_EXISTING_STACK_SCORE = 500;
	private static final double FRAME_SEARCH_EXPANSION = 3.0;
	private static final int CHAIN_SEARCH_DEPTH = 6;

	private ChestFrameMatcher() {
	}

	public static boolean canUseStorage(PathAwareEntity entity, World world, MoveItemsTask.Storage storage, Box searchBox) {
		return canUseStorage(entity, world, storage, searchBox, Set.of(), Set.of());
	}

	public static boolean canUseStorage(
		PathAwareEntity entity,
		World world,
		MoveItemsTask.Storage storage,
		Box searchBox,
		Set<GlobalPos> visitedPositions,
		Set<GlobalPos> unreachablePositions
	) {
		if (!(entity instanceof CopperGolemEntity)) {
			return true;
		}

		ItemStack carriedStack = entity.getMainHandStack();
		if (carriedStack.isEmpty()) {
			return true;
		}

		if (!SmartCopperGolemTasks.isOutputChest(storage.state())) {
			return true;
		}

		if (ChestBlock.isChestBlocked(world, storage.pos())) {
			GolemDebugChat.send(entity, world, storage.pos(), "skip blocked chest carried=" + GolemDebugChat.itemName(carriedStack));
			return false;
		}

		StorageScore storageScore = scoreStorage(world, storage, carriedStack, entity, true);
		if (!storageScore.canUse()) {
			GolemDebugChat.send(entity, world, storage.pos(), "reject carried=" + GolemDebugChat.itemName(carriedStack) + ": " + storageScore.reason());
			return false;
		}

		BestFramedStorage bestFramedStorage = bestFramedStorage(entity, world, searchBox, carriedStack, visitedPositions, unreachablePositions, true);
		BestFramedStorage bestDirectIgnoringVisited = bestFramedStorage(entity, world, searchBox, carriedStack, Set.of(), Set.of(), false);
		if (storageScore.framed()) {
			boolean accepted = storageScore.score() >= bestFramedStorage.score();
			GolemDebugChat.send(entity, world, storage.pos(), (accepted ? "accept" : "reject") + " carried=" + GolemDebugChat.itemName(carriedStack) + ": framed score=" + storageScore.score() + ", best=" + bestFramedStorage.describe() + ", reason=" + storageScore.reason());
			return accepted;
		}

		boolean accepted = !bestDirectIgnoringVisited.hasDirectFramedStorage();
		boolean reachableDirectFramed = hasReachableDirectFramedStorage(entity, world, searchBox, carriedStack);
		boolean directExactFramed = hasDirectFramedStorageAtOrAboveScore(entity, world, searchBox, carriedStack, EXACT_MATCH_SCORE);
		accepted = !directExactFramed && !reachableDirectFramed;
		GolemDebugChat.send(
			entity,
			world,
			storage.pos(),
			(accepted ? "accept fallback" : "reject fallback") + " carried=" + GolemDebugChat.itemName(carriedStack)
				+ ": bestAvailable=" + bestFramedStorage.describe()
				+ ", bestIgnoringVisited=" + bestDirectIgnoringVisited.describe()
				+ ", reachableDirectFramed=" + reachableDirectFramed
				+ ", directExactFramed=" + directExactFramed
		);
		return accepted;
	}

	public static boolean canInsert(Inventory inventory, ItemStack stack) {
		return findCompatibleStackSlot(inventory, stack, true) >= 0 || findEmptySlot(inventory, stack, 0) >= 0;
	}

	public static ItemStack insertStack(PathAwareEntity entity, Inventory inventory) {
		ItemStack carriedStack = entity.getMainHandStack();
		if (carriedStack.isEmpty()) {
			return ItemStack.EMPTY;
		}

		int compatibleSlot = findCompatibleStackSlot(inventory, carriedStack, true);
		if (compatibleSlot >= 0) {
			ItemStack existingStack = inventory.getStack(compatibleSlot);
			int insertedCount = Math.min(existingStack.getMaxCount() - existingStack.getCount(), carriedStack.getCount());
			existingStack.increment(insertedCount);
			carriedStack.decrement(insertedCount);
			inventory.setStack(compatibleSlot, existingStack);
			debugInsert(entity, inventory, carriedStack.isEmpty() ? "inserted stack into slot " + compatibleSlot : "partially inserted stack into slot " + compatibleSlot + ", remaining=" + carriedStack.getCount());
			return carriedStack.isEmpty() ? ItemStack.EMPTY : carriedStack;
		}

		int anchorSlot = CopperGolemFrameSorting.getConfig().categoryChestSlotSortingEnabled()
			? findSameItemSlot(inventory, carriedStack)
			: -1;
		int emptySlot = findEmptySlot(inventory, carriedStack, anchorSlot);
		if (emptySlot >= 0) {
			inventory.setStack(emptySlot, carriedStack);
			debugInsert(entity, inventory, "inserted stack into empty slot " + emptySlot);
			return ItemStack.EMPTY;
		}

		debugInsert(entity, inventory, "insert failed: no compatible stack with room and no valid empty slot");
		return carriedStack;
	}

	private static void debugInsert(PathAwareEntity entity, Inventory inventory, String message) {
		BlockPos pos = inventory instanceof BlockEntity blockEntity ? blockEntity.getPos() : entity.getBlockPos();
		GolemDebugChat.send(entity, entity.getEntityWorld(), pos, message);
	}

	private static BestFramedStorage bestFramedStorage(
		PathAwareEntity entity,
		World world,
		Box searchBox,
		ItemStack carriedStack,
		Set<GlobalPos> visitedPositions,
		Set<GlobalPos> unreachablePositions
	) {
		return bestFramedStorage(entity, world, searchBox, carriedStack, visitedPositions, unreachablePositions, 0, Set.of(), false);
	}

	private static BestFramedStorage bestFramedStorage(
		PathAwareEntity entity,
		World world,
		Box searchBox,
		ItemStack carriedStack,
		Set<GlobalPos> visitedPositions,
		Set<GlobalPos> unreachablePositions,
		boolean debugSummary
	) {
		return bestFramedStorage(entity, world, searchBox, carriedStack, visitedPositions, unreachablePositions, 0, Set.of(), debugSummary);
	}

	private static BestFramedStorage bestFramedStorage(
		PathAwareEntity entity,
		World world,
		Box searchBox,
		ItemStack carriedStack,
		Set<GlobalPos> visitedPositions,
		Set<GlobalPos> unreachablePositions,
		int chainDepth,
		Set<BlockPos> visitedTransferStorages,
		boolean debugSummary
	) {
		BestFramedStorage bestStorage = BestFramedStorage.none();
		Set<BlockPos> scoredStorages = new HashSet<>();
		int scannedStorages = 0;
		int skippedVisited = 0;
		int skippedBlocked = 0;

		for (BlockPos pos : BlockPos.iterate(searchBox)) {
			MoveItemsTask.Storage storage = MoveItemsTask.Storage.forContainer(pos, world);
			if (storage == null || !SmartCopperGolemTasks.isOutputChest(storage.state())) {
				continue;
			}
			if (hasVisitedOrUnreachablePosition(world, storage, visitedPositions, unreachablePositions)) {
				skippedVisited++;
			}
			if (ChestBlock.isChestBlocked(world, storage.pos())) {
				skippedBlocked++;
				continue;
			}

			Set<BlockPos> chestPositions = getChestPositions(world, storage.pos(), storage.state());
			BlockPos canonicalPos = canonicalPosition(chestPositions);
			if (!scoredStorages.add(canonicalPos)) {
				continue;
			}
			scannedStorages++;

			StorageScore score = scoreStorage(world, storage, carriedStack, entity, chainDepth, visitedTransferStorages, false);
			if (score.framed()) {
				bestStorage = bestStorage.with(score, storage.pos());
			}
		}

		if (debugSummary) {
			GolemDebugChat.send(
				entity,
				world,
				entity.getBlockPos(),
				"framed scan carried=" + GolemDebugChat.itemName(carriedStack)
					+ ": scanned=" + scannedStorages
					+ ", skippedVisitedOrUnreachable=" + skippedVisited
					+ ", skippedBlocked=" + skippedBlocked
					+ ", best=" + bestStorage.describe()
			);
		}

		return bestStorage;
	}

	private static StorageScore scoreStorage(World world, MoveItemsTask.Storage storage, ItemStack carriedStack, PathAwareEntity debugEntity) {
		return scoreStorage(world, storage, carriedStack, debugEntity, false);
	}

	private static StorageScore scoreStorage(World world, MoveItemsTask.Storage storage, ItemStack carriedStack, PathAwareEntity debugEntity, boolean verbose) {
		return scoreStorage(world, storage, carriedStack, debugEntity, 0, Set.of(), verbose);
	}

	private static StorageScore scoreStorage(
		World world,
		MoveItemsTask.Storage storage,
		ItemStack carriedStack,
		PathAwareEntity debugEntity,
		int chainDepth,
		Set<BlockPos> visitedTransferStorages,
		boolean verbose
	) {
		if (!canInsert(storage.inventory(), carriedStack)) {
			return StorageScore.invalid(false, "no compatible stack with room and no valid empty slot");
		}

		Set<BlockPos> chestPositions = getChestPositions(world, storage.pos(), storage.state());
		List<ItemFrameEntity> attachedFrames = getAttachedFrames(world, chestPositions);
		boolean hasSortingFrame = false;
		int sortingFrameCount = 0;
		int matchingFrameCount = 0;
		int bestScore = INVALID_SCORE;
		String bestReason = "no matching sorting frame";
		String matchedButUnusableReason = null;
		String firstSortingFrame = null;

		for (ItemFrameEntity frame : attachedFrames) {
			ItemStack frameStack = frame.getHeldItemStack();
			boolean exactFrame = isExactFrame(frame);
			boolean categoryFrame = isCategoryFrame(frame);

			if (frameStack.isEmpty()) {
				continue;
			}

			if (exactFrame || categoryFrame) {
				hasSortingFrame = true;
				sortingFrameCount++;
				if (firstSortingFrame == null) {
					firstSortingFrame = GolemDebugChat.itemName(frameStack) + " type=" + frameType(frame);
				}
			}

			if (exactFrame) {
				if (ItemStack.areItemsEqual(frameStack, carriedStack) || potionFamilyExactFrameMatches(frameStack, carriedStack)) {
					matchingFrameCount++;
					int score = hasCompatibleStack(storage.inventory(), carriedStack, true) ? EXACT_EXISTING_STACK_SCORE : EXACT_MATCH_SCORE;
					if (score > bestScore) {
						bestScore = score;
						String exactReason = potionFamilyExactFrameMatches(frameStack, carriedStack) && !ItemStack.areItemsEqual(frameStack, carriedStack)
							? "potion family exact frame"
							: "exact frame";
						bestReason = (score == EXACT_EXISTING_STACK_SCORE ? exactReason + " with compatible existing stack" : exactReason) + " frame=" + GolemDebugChat.itemName(frameStack);
					}
				}
			}

			if (categoryFrame) {
				ItemCategoryMatcher.MatchType matchType = ItemCategoryMatcher.matchType(frameStack, carriedStack);
				boolean manualCategoryOverride = hasExactItem(storage.inventory(), carriedStack);
				if (matchType != ItemCategoryMatcher.MatchType.NONE) {
					matchingFrameCount++;
					StorageScore categoryScore = scoreCategoryStorage(storage.inventory(), frameStack, carriedStack, matchType);
					if (categoryScore.score() > bestScore) {
						bestScore = categoryScore.score();
						bestReason = categoryScore.reason() + " frame=" + GolemDebugChat.itemName(frameStack) + " match=" + matchType;
					} else if (!categoryScore.canUse() && matchedButUnusableReason == null) {
						matchedButUnusableReason = categoryScore.reason() + " frame=" + GolemDebugChat.itemName(frameStack) + " match=" + matchType;
					}
				} else if (manualCategoryOverride) {
					matchingFrameCount++;
					if (MANUAL_OVERRIDE_EXISTING_ITEM_SCORE > bestScore) {
						bestScore = MANUAL_OVERRIDE_EXISTING_ITEM_SCORE;
						bestReason = "manual category override from existing exact stack in chest frame=" + GolemDebugChat.itemName(frameStack);
					}
				}
			}
		}

		if (verbose) {
			GolemDebugChat.send(debugEntity, world, storage.pos(), "score carried=" + GolemDebugChat.itemName(carriedStack) + ": frames=" + attachedFrames.size() + ", sorting=" + sortingFrameCount + ", matches=" + matchingFrameCount + ", best=" + bestScore + ", reason=" + bestReason);
		}

		if (bestScore != INVALID_SCORE) {
			return new StorageScore(bestScore, true, bestReason);
		}

		if (matchedButUnusableReason != null) {
			return StorageScore.invalid(true, "matched sorting frame but unusable: " + matchedButUnusableReason);
		}

		if (hasSortingFrame) {
			return StorageScore.invalid(true, "sorting frames=" + sortingFrameCount + " but none matched carried item; first frame=" + firstSortingFrame);
		}

		StorageScore transferScore = scoreTransferStorage(world, storage, carriedStack, debugEntity, chainDepth, visitedTransferStorages);
		return transferScore.canUse() ? transferScore : new StorageScore(FALLBACK_SCORE, false, "unframed fallback");
	}

	private static StorageScore scoreTransferStorage(
		World world,
		MoveItemsTask.Storage storage,
		ItemStack carriedStack,
		PathAwareEntity debugEntity,
		int chainDepth,
		Set<BlockPos> visitedTransferStorages
	) {
		if (chainDepth >= CHAIN_SEARCH_DEPTH) {
			return StorageScore.invalid(true, "handoff chain depth limit reached");
		}

		Set<BlockPos> transferPositions = getChestPositions(world, storage.pos(), storage.state());
		BlockPos canonicalPos = canonicalPosition(transferPositions);
		if (visitedTransferStorages.contains(canonicalPos)) {
			return StorageScore.invalid(true, "handoff chain already visited this transfer chest");
		}

		Set<BlockPos> nextVisitedTransferStorages = new HashSet<>(visitedTransferStorages);
		nextVisitedTransferStorages.add(canonicalPos);
		int downstreamScore = bestNeighboringGolemFramedScore(world, storage, carriedStack, debugEntity, chainDepth + 1, nextVisitedTransferStorages);
		if (downstreamScore == INVALID_SCORE) {
			return StorageScore.invalid(true, "handoff chest has no neighboring golem with a matching framed chest");
		}

		return new StorageScore(downstreamScore - 1, true, true, "handoff chest to chained framed storage score=" + downstreamScore);
	}

	private static int bestNeighboringGolemFramedScore(
		World world,
		MoveItemsTask.Storage transferStorage,
		ItemStack carriedStack,
		PathAwareEntity currentEntity,
		int chainDepth,
		Set<BlockPos> visitedTransferStorages
	) {
		SmartCopperGolemConfig config = CopperGolemFrameSorting.getConfig();
		Box golemSearchBox = new Box(transferStorage.pos()).expand(config.horizontalInteractionRange(), config.verticalInteractionRange(), config.horizontalInteractionRange());
		int bestScore = INVALID_SCORE;

		for (CopperGolemEntity golem : world.getEntitiesByType(TypeFilter.instanceOf(CopperGolemEntity.class), golemSearchBox, golem -> golem != currentEntity)) {
			Box neighborSearchBox = getSearchBox(golem);
			if (!contains(neighborSearchBox, transferStorage.pos())) {
				continue;
			}

			int score = bestFramedStorage(golem, world, neighborSearchBox, carriedStack, Set.of(), Set.of(), chainDepth, visitedTransferStorages, false).score();
			if (score > bestScore) {
				bestScore = score;
			}
		}

		return bestScore;
	}

	private static StorageScore scoreCategoryStorage(Inventory inventory, ItemStack frameStack, ItemStack carriedStack, ItemCategoryMatcher.MatchType matchType) {
		boolean locationFallback = matchType == ItemCategoryMatcher.MatchType.LOCATION;
		boolean focusedCategory = matchType == ItemCategoryMatcher.MatchType.FOCUSED;
		String prefix = locationFallback ? "location fallback category" : "category frame";

		if (hasSameItem(inventory, carriedStack) || hasMatchingCategoryItem(inventory, frameStack)) {
			int score = locationFallback
				? LOCATION_CATEGORY_EXISTING_ITEM_SCORE
				: focusedCategory ? FOCUSED_CATEGORY_EXISTING_ITEM_SCORE : CATEGORY_EXISTING_ITEM_SCORE;
			return new StorageScore(score, true, prefix + " with matching item family already in chest");
		}

		int emptySlot = findEmptySlot(inventory, carriedStack, 0);
		if (emptySlot < 0) {
			return StorageScore.invalid(true, prefix + " matched but no valid empty slot");
		}

		int distinctItemTypes = countDistinctItemTypes(inventory);
		if (locationFallback) {
			if (distinctItemTypes <= 5) {
				return new StorageScore(LOCATION_CATEGORY_SPARSE_BASE_SCORE - (distinctItemTypes * 5), true, prefix + " with sparse chest, distinct item types=" + distinctItemTypes);
			}
			return new StorageScore(LOCATION_CATEGORY_MIXED_SCORE, true, prefix + " with mixed chest, distinct item types=" + distinctItemTypes);
		}

		if (focusedCategory) {
			if (distinctItemTypes <= 5) {
				return new StorageScore(FOCUSED_CATEGORY_SPARSE_BASE_SCORE - (distinctItemTypes * 5), true, "focused category frame with sparse chest, distinct item types=" + distinctItemTypes);
			}
			return new StorageScore(FOCUSED_CATEGORY_MIXED_SCORE, true, "focused category frame with mixed chest, distinct item types=" + distinctItemTypes);
		}

		if (distinctItemTypes <= 5) {
			return new StorageScore(CATEGORY_SPARSE_BASE_SCORE - (distinctItemTypes * 10), true, "category frame with sparse chest, distinct item types=" + distinctItemTypes);
		}
		return new StorageScore(CATEGORY_MIXED_SCORE, true, "category frame with mixed chest, distinct item types=" + distinctItemTypes);
	}

	private static boolean potionFamilyExactFrameMatches(ItemStack frameStack, ItemStack carriedStack) {
		return ItemCategoryMatcher.isPotionFamily(frameStack) && ItemCategoryMatcher.isPotionFamily(carriedStack);
	}

	private static Set<BlockPos> getChestPositions(World world, BlockPos pos, BlockState state) {
		Set<BlockPos> positions = new HashSet<>();
		positions.add(pos);

		if (state.getBlock() instanceof ChestBlock && state.contains(ChestBlock.CHEST_TYPE) && state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
			for (Direction direction : Direction.Type.HORIZONTAL) {
				BlockPos otherPos = pos.offset(direction);
				BlockState otherState = world.getBlockState(otherPos);
				if (!isMatchingChestHalf(state, otherState)) {
					continue;
				}

				BlockEntity otherBlockEntity = world.getBlockEntity(otherPos);
				if (otherBlockEntity != null && otherBlockEntity.getCachedState().getBlock() instanceof ChestBlock) {
					positions.add(otherPos);
				}
			}
		}

		return positions;
	}

	private static boolean isMatchingChestHalf(BlockState state, BlockState otherState) {
		if (!(state.getBlock() instanceof ChestBlock) || !(otherState.getBlock() instanceof ChestBlock)) {
			return false;
		}
		if (state.getBlock() != otherState.getBlock()) {
			return false;
		}
		if (!state.contains(ChestBlock.CHEST_TYPE) || !otherState.contains(ChestBlock.CHEST_TYPE) || !state.contains(ChestBlock.FACING) || !otherState.contains(ChestBlock.FACING)) {
			return false;
		}
		if (state.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE || otherState.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE) {
			return false;
		}
		return state.get(ChestBlock.FACING) == otherState.get(ChestBlock.FACING)
			&& state.get(ChestBlock.CHEST_TYPE) == otherState.get(ChestBlock.CHEST_TYPE).getOpposite();
	}

	private static List<ItemFrameEntity> getAttachedFrames(World world, Set<BlockPos> chestPositions) {
		List<ItemFrameEntity> frames = new ArrayList<>();
		Set<Integer> seenFrames = new HashSet<>();

		for (BlockPos chestPos : chestPositions) {
			Box frameSearchBox = new Box(chestPos).expand(FRAME_SEARCH_EXPANSION);
			for (ItemFrameEntity frame : world.getEntitiesByType(TypeFilter.instanceOf(ItemFrameEntity.class), frameSearchBox, frame -> chestPositions.contains(getSupportingBlockPos(frame)))) {
				if (seenFrames.add(frame.getId())) {
					frames.add(frame);
				}
			}
		}

		return frames;
	}

	private static BlockPos getSupportingBlockPos(ItemFrameEntity frame) {
		return frame.getAttachedBlockPos().offset(frame.getHorizontalFacing().getOpposite());
	}

	private static boolean hasVisitedOrUnreachablePosition(
		World world,
		MoveItemsTask.Storage storage,
		Set<GlobalPos> visitedPositions,
		Set<GlobalPos> unreachablePositions
	) {
		for (BlockPos position : getChestPositions(world, storage.pos(), storage.state())) {
			GlobalPos globalPos = GlobalPos.create(world.getRegistryKey(), position);
			if (visitedPositions.contains(globalPos) || unreachablePositions.contains(globalPos)) {
				return true;
			}
		}

		return false;
	}

	private static boolean isExactFrame(ItemFrameEntity frame) {
		SmartCopperGolemConfig config = CopperGolemFrameSorting.getConfig();
		return config.exactFrameMatchingEnabled() && matchesConfiguredFrameType(frame, config.exactFrameTypes());
	}

	private static boolean isCategoryFrame(ItemFrameEntity frame) {
		SmartCopperGolemConfig config = CopperGolemFrameSorting.getConfig();
		return config.categoryFrameMatchingEnabled() && matchesConfiguredFrameType(frame, config.categoryFrameTypes());
	}

	private static boolean matchesConfiguredFrameType(ItemFrameEntity frame, List<String> frameTypes) {
		boolean glowFrame = frame instanceof GlowItemFrameEntity;
		for (String frameType : frameTypes) {
			if ("any".equals(frameType)) {
				return true;
			}
			if ("glow_item_frame".equals(frameType) && glowFrame) {
				return true;
			}
			if ("item_frame".equals(frameType) && !glowFrame) {
				return true;
			}
		}
		return false;
	}

	private static String frameType(ItemFrameEntity frame) {
		return frame instanceof GlowItemFrameEntity ? "glow_item_frame" : "item_frame";
	}

	private static boolean hasSameItem(Inventory inventory, ItemStack stack) {
		return findSameItemSlot(inventory, stack) >= 0;
	}

	private static boolean hasExactItem(Inventory inventory, ItemStack stack) {
		return findCompatibleStackSlot(inventory, stack, false) >= 0;
	}

	private static boolean hasMatchingCategoryItem(Inventory inventory, ItemStack frameStack) {
		for (int slot = 0; slot < inventory.size(); slot++) {
			ItemStack stack = inventory.getStack(slot);
			if (!stack.isEmpty() && ItemCategoryMatcher.matches(frameStack, stack)) {
				return true;
			}
		}

		return false;
	}

	private static boolean hasCompatibleStack(Inventory inventory, ItemStack stack, boolean mustHaveRoom) {
		return findCompatibleStackSlot(inventory, stack, mustHaveRoom) >= 0;
	}

	private static int findCompatibleStackSlot(Inventory inventory, ItemStack stack, boolean mustHaveRoom) {
		for (int slot = 0; slot < inventory.size(); slot++) {
			ItemStack existingStack = inventory.getStack(slot);
			if (existingStack.isEmpty() || !inventory.isValid(slot, stack) || !ItemStack.areItemsAndComponentsEqual(existingStack, stack)) {
				continue;
			}
			if (!mustHaveRoom || existingStack.getCount() < existingStack.getMaxCount()) {
				return slot;
			}
		}

		return -1;
	}

	private static int findSameItemSlot(Inventory inventory, ItemStack stack) {
		for (int slot = 0; slot < inventory.size(); slot++) {
			ItemStack existingStack = inventory.getStack(slot);
			if (!existingStack.isEmpty() && ItemStack.areItemsEqual(existingStack, stack)) {
				return slot;
			}
		}

		return -1;
	}

	private static int findEmptySlot(Inventory inventory, ItemStack stack, int anchorSlot) {
		int bestSlot = -1;
		int bestDistance = Integer.MAX_VALUE;

		for (int slot = 0; slot < inventory.size(); slot++) {
			if (!inventory.getStack(slot).isEmpty() || !inventory.isValid(slot, stack)) {
				continue;
			}

			int distance = anchorSlot >= 0 ? slotDistance(slot, anchorSlot) : slot;
			if (distance < bestDistance) {
				bestSlot = slot;
				bestDistance = distance;
			}
		}

		return bestSlot;
	}

	private static int countDistinctItemTypes(Inventory inventory) {
		Set<net.minecraft.item.Item> items = new HashSet<>();
		for (int slot = 0; slot < inventory.size(); slot++) {
			ItemStack stack = inventory.getStack(slot);
			if (!stack.isEmpty()) {
				items.add(stack.getItem());
			}
		}
		return items.size();
	}

	private static int slotDistance(int slot, int anchorSlot) {
		int x = slot % 9;
		int y = slot / 9;
		int anchorX = anchorSlot % 9;
		int anchorY = anchorSlot / 9;
		return Math.abs(x - anchorX) + Math.abs(y - anchorY);
	}

	private static boolean contains(Box box, BlockPos pos) {
		return box.contains(pos.getX(), pos.getY(), pos.getZ());
	}

	private static boolean hasReachableDirectFramedStorage(
		PathAwareEntity entity,
		World world,
		Box searchBox,
		ItemStack carriedStack
	) {
		Set<BlockPos> scoredStorages = new HashSet<>();

		for (BlockPos pos : BlockPos.iterate(searchBox)) {
			MoveItemsTask.Storage storage = MoveItemsTask.Storage.forContainer(pos, world);
			if (storage == null || !SmartCopperGolemTasks.isOutputChest(storage.state())) {
				continue;
			}
			if (ChestBlock.isChestBlocked(world, storage.pos())) {
				continue;
			}
			if (isStorageQueuedByOthers(entity, storage.inventory())) {
				continue;
			}

			Set<BlockPos> chestPositions = getChestPositions(world, storage.pos(), storage.state());
			BlockPos canonicalPos = canonicalPosition(chestPositions);
			if (!scoredStorages.add(canonicalPos)) {
				continue;
			}

			StorageScore score = scoreStorage(world, storage, carriedStack, entity, 0, Set.of(), false);
			if (!score.framed() || score.handoff()) {
				continue;
			}
			if (canNavigateToAnyChestHalf(entity, chestPositions)) {
				return true;
			}
		}

		return false;
	}

	private static boolean hasDirectFramedStorageAtOrAboveScore(
		PathAwareEntity entity,
		World world,
		Box searchBox,
		ItemStack carriedStack,
		int minScore
	) {
		Set<BlockPos> scoredStorages = new HashSet<>();

		for (BlockPos pos : BlockPos.iterate(searchBox)) {
			MoveItemsTask.Storage storage = MoveItemsTask.Storage.forContainer(pos, world);
			if (storage == null || !SmartCopperGolemTasks.isOutputChest(storage.state())) {
				continue;
			}
			if (ChestBlock.isChestBlocked(world, storage.pos())) {
				continue;
			}

			Set<BlockPos> chestPositions = getChestPositions(world, storage.pos(), storage.state());
			BlockPos canonicalPos = canonicalPosition(chestPositions);
			if (!scoredStorages.add(canonicalPos)) {
				continue;
			}

			StorageScore score = scoreStorage(world, storage, carriedStack, entity, 0, Set.of(), false);
			if (!score.framed() || score.handoff()) {
				continue;
			}
			if (score.score() >= minScore) {
				return true;
			}
		}

		return false;
	}

	private static boolean isStorageQueuedByOthers(PathAwareEntity entity, Inventory inventory) {
		List<?> viewers = inventory.getViewingUsers();
		return !viewers.isEmpty() && !(viewers.size() == 1 && viewers.contains(entity));
	}

	private static boolean canNavigateToAnyChestHalf(PathAwareEntity entity, Set<BlockPos> chestPositions) {
		for (BlockPos chestPos : chestPositions) {
			Path path = entity.getNavigation().findPathTo(chestPos, 0);
			if (path != null && path.reachesTarget()) {
				return true;
			}
		}
		return false;
	}

	private static Box getSearchBox(PathAwareEntity entity) {
		SmartCopperGolemConfig config = CopperGolemFrameSorting.getConfig();
		return new Box(entity.getBlockPos()).expand(config.horizontalInteractionRange(), config.verticalInteractionRange(), config.horizontalInteractionRange());
	}

	private static BlockPos canonicalPosition(Set<BlockPos> positions) {
		BlockPos canonical = null;
		for (BlockPos position : positions) {
			if (canonical == null || position.asLong() < canonical.asLong()) {
				canonical = position;
			}
		}
		return canonical;
	}

	private record BestFramedStorage(int score, BlockPos pos, String reason, int directScore, BlockPos directPos, String directReason) {
		static BestFramedStorage none() {
			return new BestFramedStorage(INVALID_SCORE, null, "none", INVALID_SCORE, null, "none");
		}

		BestFramedStorage with(StorageScore storageScore, BlockPos storagePos) {
			int nextScore = score;
			BlockPos nextPos = pos;
			String nextReason = reason;
			if (storageScore.score() > score) {
				nextScore = storageScore.score();
				nextPos = storagePos;
				nextReason = storageScore.reason();
			}

			int nextDirectScore = directScore;
			BlockPos nextDirectPos = directPos;
			String nextDirectReason = directReason;
			if (!storageScore.handoff() && storageScore.score() > directScore) {
				nextDirectScore = storageScore.score();
				nextDirectPos = storagePos;
				nextDirectReason = storageScore.reason();
			}

			return new BestFramedStorage(nextScore, nextPos, nextReason, nextDirectScore, nextDirectPos, nextDirectReason);
		}

		boolean hasDirectFramedStorage() {
			return directScore != INVALID_SCORE;
		}

		String describe() {
			if (score == INVALID_SCORE) {
				return "none";
			}
			String best = (score == directScore && pos.equals(directPos) ? "direct " : "handoff ") + score + " at " + pos.toShortString() + " (" + reason + ")";
			if (directScore == INVALID_SCORE || (score == directScore && pos.equals(directPos))) {
				return best;
			}
			return best + "; direct " + directScore + " at " + directPos.toShortString() + " (" + directReason + ")";
		}
	}

	private record StorageScore(int score, boolean framed, boolean handoff, String reason) {
		StorageScore(int score, boolean framed, String reason) {
			this(score, framed, false, reason);
		}

		static StorageScore invalid(boolean framed, String reason) {
			return new StorageScore(INVALID_SCORE, framed, false, reason);
		}

		boolean canUse() {
			return score != INVALID_SCORE;
		}
	}
}
