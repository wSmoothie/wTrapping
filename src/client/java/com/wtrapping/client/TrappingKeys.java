package com.wtrapping.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.wwaypoints.client.KeybindModifierGuard;
import com.wwaypoints.client.addon.AddonHooks;
import com.wwaypoints.client.screen.UiToast;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** wTrapping's two key bindings. Both start unbound. */
public final class TrappingKeys {
	//? if >=1.21.9 {
	private static final KeyMapping.Category CATEGORY =
		KeyMapping.Category.register(Identifier.fromNamespaceAndPath("wtrapping", "wtrapping"));
	//?} else
	//private static final String CATEGORY = "key.categories.wtrapping";

	private static KeyMapping toggleSneak;
	private static KeyMapping signPopup;

	private TrappingKeys() {
	}

	static void register() {
		toggleSneak = AddonHooks.registerKey(unbound("key.wtrapping.toggle_sneak"));
		signPopup = AddonHooks.registerKey(unbound("key.wtrapping.sign_gui_popup_toggle"));
		// Toggle Sneak must work while sprinting or holding other keys.
		AddonHooks.acceptModifiers(toggleSneak);
	}

	private static KeyMapping unbound(String name) {
		return new KeyMapping(name, InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), CATEGORY);
	}

	public static KeyMapping toggleSneak() {
		return toggleSneak;
	}

	public static KeyMapping signPopup() {
		return signPopup;
	}

	/** Until a key is bound, Minecraft's own sneak behavior and options stay untouched. */
	public static boolean toggleSneakBound() {
		return toggleSneak != null && !toggleSneak.isUnbound();
	}

	static void tick(Minecraft client) {
		boolean sneakPressed = false;
		while (KeybindModifierGuard.consumeClick(toggleSneak)) {
			sneakPressed = true;
			ToggleSneakService.toggle(client);
		}
		boolean signPressed = false;
		while (KeybindModifierGuard.consumeClick(signPopup)) {
			signPressed = true;
			if (TrappingPolicy.allowsSignChanges()) toggleSignPopup();
		}
		if (!TrappingPolicy.allowsMod()) {
			if (sneakPressed || signPressed) TrappingPolicy.showBlocked("wTrapping");
		} else if (signPressed && !TrappingPolicy.allowsSignChanges()) {
			TrappingPolicy.showBlocked("Sign-popup suppression");
		}
	}

	private static void toggleSignPopup() {
		TrappingConfig config = TrappingConfig.get();
		config.disableSignPopup = !config.disableSignPopup;
		TrappingConfig.save();
		UiToast.post("wtrapping:sign-popup", "wTrapping",
			"Disable Sign GUI popup: " + (config.disableSignPopup ? "ON" : "OFF"),
			UiToast.Level.GOOD, UiToast.Icon.INFO, System.currentTimeMillis());
	}
}
