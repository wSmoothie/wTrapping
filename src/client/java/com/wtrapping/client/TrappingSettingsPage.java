package com.wtrapping.client;

import com.wtrapping.client.TrappingConfig.IndicatorMode;
import com.wwaypoints.client.compat.CompatId;
import com.wwaypoints.client.screen.SettingsExtensions;
import com.wwaypoints.client.screen.UiDropdown;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/** wTrapping's page in the wWaypoints settings screen. */
public final class TrappingSettingsPage {
	private static final Identifier ID = CompatId.of(WTrapping.ID, "settings");
	private static final TrappingConfig DEFAULTS = new TrappingConfig();

	private TrappingSettingsPage() {
	}

	static void register() {
		SettingsExtensions.register(ID, "wTrapping", CompatId.of(WTrapping.ID, "textures/gui/icons/settings.png"),
			TrappingSettingsPage::build);
		SettingsExtensions.makeSearchable(ID);
	}

	public static Screen screen(Screen parent) {
		return SettingsExtensions.createScreen(parent, ID);
	}

	private static void build(SettingsExtensions.PageContext page) {
		TrappingConfig config = TrappingConfig.get();
		page.header("wTrapping");
		page.warning("Use at your own risk", "Some servers may ban you for using these features.");
		page.spacer(10);

		page.header("Toggle Sneak");
		page.keybind("Hold Sneak Keybind", "Changes the key you hold to sneak. Press Esc while rebinding to clear it.",
			page.minecraft().options.keyShift, () -> true);
		page.keybind("Toggle Sneak Keybind", "Changes the key used to toggle sneak on or off. While it is bound, "
			+ "the normal sneak key always works as hold.", TrappingKeys.toggleSneak(), TrappingPolicy::allowsMod);
		page.serverToggle("Stay Sneaked in Containers",
			"Keeps Toggle Sneak active while inventory and container screens are open.",
			() -> config.staySneakedInContainers && TrappingPolicy.allowsSneakChanges(), () -> config.staySneakedInContainers,
			saved(value -> config.staySneakedInContainers = value), DEFAULTS.staySneakedInContainers,
			TrappingPolicy::allowsSneakChanges, null);
		page.serverToggle("Better Sneak Interactions",
			"Lets container clicks work with items in hand and waterlogs slabs while toggle-sneaking.",
			() -> config.betterSneakInteractions && TrappingPolicy.allowsSneakChanges(), () -> config.betterSneakInteractions,
			saved(value -> config.betterSneakInteractions = value), DEFAULTS.betterSneakInteractions,
			TrappingPolicy::allowsSneakChanges, null);
		page.serverToggle("Sneak Keybind Overrides",
			"While Toggle Sneak is enabled, tapping Sneak will cancel Toggle Sneak when you release it.",
			() -> config.sneakKeybindOverrides && TrappingPolicy.allowsSneakChanges(), () -> config.sneakKeybindOverrides,
			saved(value -> config.sneakKeybindOverrides = value), DEFAULTS.sneakKeybindOverrides,
			TrappingPolicy::allowsSneakChanges, null);
		page.widget("Toggle Sneak Indicator", "Show a persistent Toggle Sneak Enabled indicator above the hotbar.",
			new UiDropdown<>(0, 0, 10, 10, List.of(IndicatorMode.values()), config.toggleSneakIndicator,
				TrappingSettingsPage::label, saved(value -> config.toggleSneakIndicator = value))
				.withDefault(DEFAULTS.toggleSneakIndicator), TrappingPolicy::allowsMod);
		page.spacer(10);

		page.header("Other features");
		page.serverToggle("Disable Sign GUI popup",
			"When ON, placing signs will not open the sign editor. A server can turn this feature off.",
			() -> config.disableSignPopup && TrappingPolicy.allowsSignChanges(), () -> config.disableSignPopup,
			saved(value -> config.disableSignPopup = value), DEFAULTS.disableSignPopup,
			TrappingPolicy::allowsSignChanges, TrappingKeys.signPopup());
		page.toggle("Nick Hider", "Show your real Minecraft account name, skin and cape locally instead of a server nick. "
			+ "Other players still see the server's identity.", () -> config.nickHider,
			saved(value -> config.nickHider = value), TrappingPolicy::allowsMod, DEFAULTS.nickHider);
		page.toggle("Show hidden potion effects (HUD)", "When ON, effects with hideParticles=true still show on the HUD.",
			() -> config.showHiddenPotionEffects, saved(value -> config.showHiddenPotionEffects = value),
			TrappingPolicy::allowsMod, DEFAULTS.showHiddenPotionEffects);
	}

	private static <T> Consumer<T> saved(Consumer<T> change) {
		return value -> {
			change.accept(value);
			TrappingConfig.save();
		};
	}

	private static String label(IndicatorMode mode) {
		return switch (mode) {
			case OFF -> "Off";
			case WHEN_CRAWLING -> "When Crawling";
			case ALWAYS -> "Always";
		};
	}
}
