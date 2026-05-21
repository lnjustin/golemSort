package lnjustin.golemsort;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class SmartCopperGolemConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final String FILE_NAME = "smart-copper-golems.json";

	public Transport transport = new Transport();
	public Pathfinding pathfinding = new Pathfinding();
	public Sorting sorting = new Sorting();
	public Debug debug = new Debug();

	public static SmartCopperGolemConfig createDefault() {
		return new SmartCopperGolemConfig();
	}

	public static SmartCopperGolemConfig load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
		SmartCopperGolemConfig config = createDefault();
		boolean shouldWrite = false;

		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				SmartCopperGolemConfig loaded = GSON.fromJson(reader, SmartCopperGolemConfig.class);
				if (loaded != null) {
					config = loaded;
				}
			} catch (IOException | JsonParseException exception) {
				CopperGolemFrameSorting.LOGGER.warn("Could not read {}, using defaults", path, exception);
			}
		} else {
			shouldWrite = true;
		}

		config.sanitize();

		if (shouldWrite) {
			config.write(path);
		}

		return config;
	}

	public int targetInteractionTime() {
		return transport.targetInteractionTime;
	}

	public int transportedItemMaxStackSize() {
		return transport.transportedItemMaxStackSize;
	}

	public int horizontalInteractionRange() {
		return pathfinding.horizontalInteractionRange;
	}

	public int verticalInteractionRange() {
		return pathfinding.verticalInteractionRange;
	}

	public boolean exactFrameMatchingEnabled() {
		return sorting.exactFrameMatchingEnabled;
	}

	public boolean categoryFrameMatchingEnabled() {
		return sorting.categoryFrameMatchingEnabled;
	}

	public List<String> exactFrameTypes() {
		return sorting.exactFrameTypes;
	}

	public List<String> categoryFrameTypes() {
		return sorting.categoryFrameTypes;
	}

	public boolean categoryChestSlotSortingEnabled() {
		return sorting.categoryChestSlotSortingEnabled;
	}

	public boolean debugChatMessages() {
		return debug.chatMessages;
	}

	public int debugChatMessageRange() {
		return debug.chatMessageRange;
	}

	public boolean debugFileMessages() {
		return debug.fileMessages;
	}

	private void sanitize() {
		if (transport == null) {
			transport = new Transport();
		}
		if (pathfinding == null) {
			pathfinding = new Pathfinding();
		}
		if (sorting == null) {
			sorting = new Sorting();
		}
		if (debug == null) {
			debug = new Debug();
		}

		transport.targetInteractionTime = clamp(transport.targetInteractionTime, 1, 20 * 60);
		transport.transportedItemMaxStackSize = clamp(transport.transportedItemMaxStackSize, 1, 64);
		pathfinding.horizontalInteractionRange = clamp(pathfinding.horizontalInteractionRange, 1, 128);
		pathfinding.verticalInteractionRange = clamp(pathfinding.verticalInteractionRange, 1, 64);
		sorting.exactFrameTypes = sanitizeFrameTypes(sorting.exactFrameTypes, List.of("item_frame"));
		sorting.categoryFrameTypes = sanitizeFrameTypes(sorting.categoryFrameTypes, List.of("glow_item_frame"));
		debug.chatMessageRange = clamp(debug.chatMessageRange, 1, 128);
	}

	private void write(Path path) {
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException exception) {
			CopperGolemFrameSorting.LOGGER.warn("Could not write default config {}", path, exception);
		}
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	private static List<String> sanitizeFrameTypes(List<String> frameTypes, List<String> fallback) {
		Set<String> allowed = Set.of("item_frame", "glow_item_frame", "any");
		if (frameTypes == null) {
			return new ArrayList<>(fallback);
		}

		List<String> sanitized = new ArrayList<>();
		for (String frameType : frameTypes) {
			if (frameType != null && allowed.contains(frameType) && !sanitized.contains(frameType)) {
				sanitized.add(frameType);
			}
		}
		return sanitized;
	}

	public static final class Transport {
		public int targetInteractionTime = 60;
		public int transportedItemMaxStackSize = 16;
	}

	public static final class Pathfinding {
		public int horizontalInteractionRange = 4;
		public int verticalInteractionRange = 3;
	}

	public static final class Sorting {
		public boolean exactFrameMatchingEnabled = true;
		public boolean categoryFrameMatchingEnabled = true;
		public List<String> exactFrameTypes = new ArrayList<>(List.of("item_frame"));
		public List<String> categoryFrameTypes = new ArrayList<>(List.of("glow_item_frame"));
		public boolean categoryChestSlotSortingEnabled = true;
	}

	public static final class Debug {
		public boolean chatMessages = false;
		public int chatMessageRange = 24;
		public boolean fileMessages = false;
	}
}
