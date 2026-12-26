package com.wtrapping.client;

import com.wwaypoints.client.BackupKeybindings;
import com.wwaypoints.client.ModPaths;
import com.wwaypoints.client.addon.ExtrasHandoff;
import com.wwaypoints.client.screen.UiToast;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Brings over the Extras settings and keys wWaypoints saved when those features moved here. */
final class ExtrasImport {
	private static boolean finished;

	private ExtrasImport() {
	}

	static void tick(Minecraft client) {
		if (finished || client == null || client.options == null || client.options.keyMappings == null
			|| Arrays.stream(client.options.keyMappings).noneMatch(key -> key == TrappingKeys.toggleSneak())) return;
		finished = true;
		ExtrasHandoff.Data extras = ExtrasHandoff.read();
		if (extras == null || extras.imported && !extras.sneakKeyReplaced) return;
		try {
			Map<String, String> keys = keys(extras, TrappingKeys.toggleSneak(), TrappingKeys.signPopup(),
				client.options.keyShift);
			if (!keys.isEmpty()) {
				BackupKeybindings.applyBindings(client, keys, ModPaths.gameDir().resolve(
					"wwaypoints-backups/options-before-wtrapping-import-" + UUID.randomUUID() + ".txt"));
			}
			boolean returning = extras.imported;
			if (!returning) {
				TrappingConfig.get().apply(extras);
				TrappingConfig.save();
			}
			extras.imported = true;
			extras.moveNoticeShown = true;
			// wWaypoints can lend the key again if wTrapping is removed or switched off later.
			extras.sneakKeyRestored = false;
			extras.sneakKeyReplaced = false;
			ExtrasHandoff.write(extras);
			// wTrapping was removed or switched off for a while. Only its keys had to come back.
			if (returning) return;
			UiToast.post("wtrapping:import", "wTrapping", "Your Extras settings and keybinds were moved here from wWaypoints.",
				UiToast.Level.GOOD, UiToast.Icon.INFO, System.currentTimeMillis());
		} catch (IOException | RuntimeException failure) {
			WTrapping.LOGGER.error("Could not import Extras from wWaypoints; the saved copy is unchanged", failure);
		}
	}

	/**
	 * Keys the player already bound in wTrapping win. If wWaypoints lent the Toggle Sneak key to normal sneaking until
	 * wTrapping loaded, normal sneaking gives it back, so one key does not do both.
	 */
	static Map<String, String> keys(ExtrasHandoff.Data extras, KeyMapping toggleSneak, KeyMapping signPopup, KeyMapping sneak) {
		Map<String, String> keys = new LinkedHashMap<>();
		String toggleKey = toggleSneak.saveString();
		if (toggleSneak.isUnbound() && !ExtrasHandoff.unbound(extras.toggleSneakKey)) {
			toggleKey = extras.toggleSneakKey;
			keys.put(toggleSneak.getName(), toggleKey);
		}
		// Older Forge keeps wTrapping's binding while it is off, so Toggle Sneak can already be back on the lent key.
		if (extras.sneakKeyReplaced && toggleKey.equals(extras.toggleSneakKey) && toggleKey.equals(sneak.saveString())) {
			keys.put(sneak.getName(), "key.keyboard.unknown");
		}
		if (signPopup.isUnbound() && !ExtrasHandoff.unbound(extras.signPopupKey)) {
			keys.put(signPopup.getName(), extras.signPopupKey);
		}
		return keys;
	}
}
