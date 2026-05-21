package lnjustin.golemsort;

import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public final class GolemDebugChat {
	private static final String PREFIX = "[GolemSort]";
	private static final int DUPLICATE_SUPPRESSION_TICKS = 40;
	private static final Map<DebugMessageKey, Long> RECENT_MESSAGES = new HashMap<>();

	private GolemDebugChat() {
	}

	public static void send(PathAwareEntity entity, World world, BlockPos pos, String message) {
		SmartCopperGolemConfig config = CopperGolemFrameSorting.getConfig();
		if (!(world instanceof ServerWorld serverWorld)) {
			return;
		}
		boolean chatEnabled = config.debugChatMessages();
		boolean fileEnabled = config.debugFileMessages() || chatEnabled;
		if (!chatEnabled && !fileEnabled) {
			return;
		}

		long time = serverWorld.getTime();
		DebugMessageKey key = new DebugMessageKey(entity.getId(), pos.asLong(), message);
		Long lastSentTime = RECENT_MESSAGES.get(key);
		if (lastSentTime != null && time - lastSentTime < DUPLICATE_SUPPRESSION_TICKS) {
			return;
		}
		RECENT_MESSAGES.put(key, time);
		if (RECENT_MESSAGES.size() > 512) {
			RECENT_MESSAGES.entrySet().removeIf(entry -> time - entry.getValue() > DUPLICATE_SUPPRESSION_TICKS * 4L);
		}

		String rawMessage = PREFIX + "#" + entity.getId() + " " + pos.toShortString() + ": " + message;
		if (fileEnabled) {
			GolemDebugFileLog.append(rawMessage);
		}
		if (!chatEnabled) {
			return;
		}

		int range = config.debugChatMessageRange();
		double maxDistance = range * range;
		Text text = Text.literal(rawMessage);
		for (ServerPlayerEntity player : serverWorld.getPlayers(player -> player.getBlockPos().getSquaredDistance(entity.getBlockPos()) <= maxDistance)) {
			player.sendMessage(text, false);
		}
	}

	public static String itemName(net.minecraft.item.ItemStack stack) {
		if (stack.isEmpty()) {
			return "empty";
		}
		String itemId = Registries.ITEM.getId(stack.getItem()).toString();
		PotionContentsComponent potionContents = stack.get(DataComponentTypes.POTION_CONTENTS);
		if (potionContents == null) {
			return itemId;
		}
		return itemId + "[" + potionContents.potion()
			.flatMap(potion -> potion.getKey().map(key -> key.getValue().toString()))
			.orElse("custom")
			+ "]";
	}

	private record DebugMessageKey(int entityId, long pos, String message) {
	}
}
