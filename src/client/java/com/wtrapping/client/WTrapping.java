package com.wtrapping.client;

import com.wwaypoints.client.addon.AddonHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared startup for every loader. wWaypoints supplies the tick, HUD, key, notification and settings hooks. */
public final class WTrapping {
	public static final String ID = "wtrapping";
	public static final Logger LOGGER = LoggerFactory.getLogger(ID);
	private static boolean initialized;

	private WTrapping() {
	}

	public static synchronized void init() {
		if (initialized) return;
		initialized = true;
		if (!WaypointsSupport.active()) {
			LOGGER.warn("wTrapping is off because this wWaypoints version does not support it. Older versions still have Extras built in");
			return;
		}
		AddonHooks.register(AddonHooks.WTRAPPING);
		TrappingKeys.register();
		TrappingSettingsPage.register();
		AddonHooks.addHotbarNotice(ToggleSneakService::indicator);
		AddonHooks.onTick(client -> {
			ExtrasImport.tick(client);
			TrappingKeys.tick(client);
			ToggleSneakService.tick(client);
		});
	}
}
