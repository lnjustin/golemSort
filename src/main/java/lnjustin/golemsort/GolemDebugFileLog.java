package lnjustin.golemsort;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class GolemDebugFileLog {
	private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSS").withZone(ZoneOffset.UTC);
	private static final Path LOG_PATH = FabricLoader.getInstance().getGameDir().resolve("logs").resolve("golem-sort-debug.log");

	private GolemDebugFileLog() {
	}

	public static synchronized void append(String message) {
		try {
			Files.createDirectories(LOG_PATH.getParent());
			String line = TIMESTAMP_FORMAT.format(Instant.now()) + "Z " + message + System.lineSeparator();
			Files.writeString(LOG_PATH, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException exception) {
			CopperGolemFrameSorting.LOGGER.warn("Could not write debug log {}", LOG_PATH, exception);
		}
	}

	public static String path() {
		return LOG_PATH.toString();
	}
}
