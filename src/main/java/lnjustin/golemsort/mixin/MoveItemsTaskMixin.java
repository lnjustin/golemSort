package lnjustin.golemsort.mixin;

import lnjustin.golemsort.ChestFrameMatcher;
import lnjustin.golemsort.CopperGolemFrameSorting;
import lnjustin.golemsort.GolemDebugChat;
import lnjustin.golemsort.SmartCopperGolemTasks;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ai.brain.task.MoveItemsTask;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(MoveItemsTask.class)
public class MoveItemsTaskMixin {
	@Shadow
	private MoveItemsTask.Storage targetStorage;

	@Inject(method = "getStorageFor", at = @At("RETURN"), cancellable = true)
	private void golemsort$filterOutputStorage(
		PathAwareEntity entity,
		World world,
		BlockEntity blockEntity,
		Set<GlobalPos> visitedPositions,
		Set<GlobalPos> unreachablePositions,
		Box searchBox,
		CallbackInfoReturnable<MoveItemsTask.Storage> cir
	) {
		MoveItemsTask.Storage storage = cir.getReturnValue();
		if (storage != null && !ChestFrameMatcher.canUseStorage(entity, world, storage, searchBox, visitedPositions, unreachablePositions)) {
			cir.setReturnValue(null);
		}
	}

	@ModifyConstant(method = "tickInteracting", constant = @Constant(intValue = 60))
	private int golemsort$targetInteractionTime(int original) {
		return CopperGolemFrameSorting.getConfig().targetInteractionTime();
	}

	@ModifyConstant(method = "extractStack", constant = @Constant(intValue = 16))
	private static int golemsort$transportedItemMaxStackSize(int original) {
		return CopperGolemFrameSorting.getConfig().transportedItemMaxStackSize();
	}

	@Redirect(
		method = "selectInteractionState",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/brain/task/MoveItemsTask;canInsert(Lnet/minecraft/entity/mob/PathAwareEntity;Lnet/minecraft/inventory/Inventory;)Z")
	)
	private boolean golemsort$canInsertIntoSparseCategoryChest(PathAwareEntity entity, Inventory inventory) {
		return ChestFrameMatcher.canInsert(inventory, entity.getMainHandStack());
	}

	@Redirect(
		method = "placeStack",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/brain/task/MoveItemsTask;insertStack(Lnet/minecraft/entity/mob/PathAwareEntity;Lnet/minecraft/inventory/Inventory;)Lnet/minecraft/item/ItemStack;")
	)
	private ItemStack golemsort$insertNearExistingStacks(PathAwareEntity entity, Inventory inventory) {
		return ChestFrameMatcher.insertStack(entity, inventory);
	}

	@Inject(method = "canNavigateTo", at = @At("RETURN"), cancellable = true)
	private void golemsort$debugCanNavigateTo(World world, MoveItemsTask.Storage storage, PathAwareEntity entity, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue() || !SmartCopperGolemTasks.isOutputChest(storage.state())) {
			return;
		}

		MoveItemsTask.Storage alternateStorage = findAlternateDoubleChestHalf(world, storage);
		if (alternateStorage != null && entity.getNavigation().findPathTo(alternateStorage.pos(), 0) != null) {
			targetStorage = alternateStorage;
			cir.setReturnValue(true);
			GolemDebugChat.send(entity, world, alternateStorage.pos(), "retargeted to alternate double chest half after navigation failure");
			return;
		}

		GolemDebugChat.send(entity, world, storage.pos(), "navigation check failed for selected output chest");
	}

	@Inject(method = "markVisited", at = @At("HEAD"), cancellable = true)
	private void golemsort$skipVisitedMemoryForOutputChest(PathAwareEntity entity, World world, BlockPos pos, CallbackInfo ci) {
		if (SmartCopperGolemTasks.isOutputChest(world.getBlockState(pos))) {
			GolemDebugChat.send(entity, world, pos, "skip markVisited for output chest");
			ci.cancel();
		}
	}

	@Inject(method = "markUnreachable", at = @At("HEAD"), cancellable = true)
	private void golemsort$skipUnreachableMemoryForOutputChest(PathAwareEntity entity, World world, BlockPos pos, CallbackInfo ci) {
		if (SmartCopperGolemTasks.isOutputChest(world.getBlockState(pos))) {
			GolemDebugChat.send(entity, world, pos, "skip markUnreachable for output chest");
			ci.cancel();
		}
	}

	private static MoveItemsTask.Storage findAlternateDoubleChestHalf(World world, MoveItemsTask.Storage storage) {
		BlockState state = storage.state();
		if (!(state.getBlock() instanceof ChestBlock) || !state.contains(ChestBlock.CHEST_TYPE) || state.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE) {
			return null;
		}

		for (Direction direction : Direction.Type.HORIZONTAL) {
			BlockPos adjacentPos = storage.pos().offset(direction);
			BlockState adjacentState = world.getBlockState(adjacentPos);
			if (!isMatchingChestHalf(state, adjacentState)) {
				continue;
			}
			MoveItemsTask.Storage adjacentStorage = MoveItemsTask.Storage.forContainer(adjacentPos, world);
			if (adjacentStorage != null && SmartCopperGolemTasks.isOutputChest(adjacentStorage.state())) {
				return adjacentStorage;
			}
		}

		return null;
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
}
