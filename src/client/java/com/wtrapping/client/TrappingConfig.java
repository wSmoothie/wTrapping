package com.wtrapping.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wwaypoints.client.ModPaths;
import com.wwaypoints.client.addon.ExtrasHandoff;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Player settings, saved to {@code config/wtrapping.json}. Every feature is off until the player turns it on. */
public final class TrappingConfig {
	public enum IndicatorMode { OFF, WHEN_CRAWLING, ALWAYS }

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static TrappingConfig active;

	public boolean disableSignPopup;
	public boolean nickHider;
	public boolean showHiddenPotionEffects;
	/** These two only matter while Toggle Sneak is on. */
	public boolean staySneakedInContainers = true;
	public boolean betterSneakInteractions = true;
	public boolean sneakKeybindOverrides;
	public IndicatorMode toggleSneakIndicator = IndicatorMode.OFF;

	public static synchronized TrappingConfig get() {
		if (active == null) active = load(path());
		return active;
	}

	static synchronized void replace(TrappingConfig config) {
		active = config;
	}

	public static void save() {
		try {
			write(path(), get());
		} catch (IOException failure) {
			WTrapping.LOGGER.error("Could not save wTrapping settings", failure);
		}
	}

	static Path path() {
		return ModPaths.gameDir().resolve("config").resolve("wtrapping.json");
	}

	static TrappingConfig load(Path path) {
		if (!Files.isRegularFile(path)) return new TrappingConfig();
		try {
			TrappingConfig config = GSON.fromJson(Files.readString(path), TrappingConfig.class);
			if (config == null) config = new TrappingConfig();
			if (config.toggleSneakIndicator == null) config.toggleSneakIndicator = IndicatorMode.OFF;
			return config;
		} catch (IOException | RuntimeException failure) {
			WTrapping.LOGGER.error("Could not read wTrapping settings; using defaults", failure);
			try {
				// The next save would otherwise replace settings the player could still repair.
				Files.copy(path, path.resolveSibling("wtrapping.json.broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
			return new TrappingConfig();
		}
	}

	static void write(Path path, TrappingConfig config) throws IOException {
		Files.createDirectories(path.getParent());
		Path temporary = Files.createTempFile(path.getParent(), ".wtrapping-", ".tmp");
		try {
			Files.writeString(temporary, GSON.toJson(config));
			Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			Files.deleteIfExists(temporary);
		}
	}

	void apply(ExtrasHandoff.Data extras) {
		disableSignPopup = extras.disableSignPopup;
		nickHider = extras.nickHider;
		showHiddenPotionEffects = extras.showHiddenPotionEffects;
		staySneakedInContainers = extras.staySneakedInContainers;
		betterSneakInteractions = extras.betterSneakInteractions;
		sneakKeybindOverrides = extras.sneakKeybindOverrides;
		try {
			toggleSneakIndicator = IndicatorMode.valueOf(extras.toggleSneakIndicator);
		} catch (IllegalArgumentException | NullPointerException unknown) {
			toggleSneakIndicator = IndicatorMode.OFF;
		}
	}
}
