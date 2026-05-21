package lnjustin.golemsort;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CopperGolemFrameSorting implements ModInitializer {
	public static final String MOD_ID = "copper-golem-frame-sorting";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static SmartCopperGolemConfig config = SmartCopperGolemConfig.createDefault();

	@Override
	public void onInitialize() {
		config = SmartCopperGolemConfig.load();
		LOGGER.info("Loaded Smart Copper Golems server automation");
	}

	public static SmartCopperGolemConfig getConfig() {
		return config;
	}
}
