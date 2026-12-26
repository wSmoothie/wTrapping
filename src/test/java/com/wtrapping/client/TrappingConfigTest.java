package com.wtrapping.client;

import com.wwaypoints.client.addon.ExtrasHandoff;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

final class TrappingConfigTest {
	@Test void everyFeatureStartsOff() {
		TrappingConfig config = new TrappingConfig();
		assertFalse(config.disableSignPopup || config.nickHider || config.showHiddenPotionEffects || config.sneakKeybindOverrides);
		assertEquals(TrappingConfig.IndicatorMode.OFF, config.toggleSneakIndicator);
		// Toggle Sneak itself needs a key, which starts unbound; these only shape how it behaves.
		assertTrue(config.staySneakedInContainers && config.betterSneakInteractions);
	}

	@Test void settingsSurviveSavingAndUnknownFieldsAreIgnored(@TempDir Path directory) throws Exception {
		Path path = directory.resolve("config/wtrapping.json");
		TrappingConfig config = new TrappingConfig();
		config.nickHider = true;
		config.betterSneakInteractions = false;
		config.toggleSneakIndicator = TrappingConfig.IndicatorMode.ALWAYS;
		TrappingConfig.write(path, config);
		TrappingConfig loaded = TrappingConfig.load(path);
		assertTrue(loaded.nickHider);
		assertFalse(loaded.betterSneakInteractions);
		assertEquals(TrappingConfig.IndicatorMode.ALWAYS, loaded.toggleSneakIndicator);
		Files.writeString(path, "{\"future\":1,\"toggleSneakIndicator\":\"SOMETHING_NEW\"}");
		assertEquals(TrappingConfig.IndicatorMode.OFF, TrappingConfig.load(path).toggleSneakIndicator);
	}

	@Test void unreadableSettingsKeepACopy(@TempDir Path directory) throws Exception {
		Path path = directory.resolve("wtrapping.json");
		Files.writeString(path, "{\"nickHider\":tru");
		assertFalse(TrappingConfig.load(path).nickHider);
		assertEquals("{\"nickHider\":tru", Files.readString(directory.resolve("wtrapping.json.broken")));
	}

	@Test void importedExtrasKeepEveryChoice() {
		ExtrasHandoff.Data extras = new ExtrasHandoff.Data();
		extras.disableSignPopup = extras.nickHider = extras.showHiddenPotionEffects = extras.sneakKeybindOverrides = true;
		extras.staySneakedInContainers = extras.betterSneakInteractions = false;
		extras.toggleSneakIndicator = "WHEN_CRAWLING";
		TrappingConfig config = new TrappingConfig();
		config.apply(extras);
		assertTrue(config.disableSignPopup && config.nickHider && config.showHiddenPotionEffects && config.sneakKeybindOverrides);
		assertFalse(config.staySneakedInContainers || config.betterSneakInteractions);
		assertEquals(TrappingConfig.IndicatorMode.WHEN_CRAWLING, config.toggleSneakIndicator);
		extras.toggleSneakIndicator = null;
		config.apply(extras);
		assertEquals(TrappingConfig.IndicatorMode.OFF, config.toggleSneakIndicator);
	}
}
