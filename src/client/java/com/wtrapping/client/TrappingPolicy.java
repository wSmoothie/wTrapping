package com.wtrapping.client;

import com.wwaypoints.client.ServerFeaturePolicy;
import com.wwaypoints.client.screen.UiToast;
import com.wwaypoints.protocol.WaypointsFeature;

/** Applies the server restrictions wWaypoints receives. Saved settings never change. */
public final class TrappingPolicy {
	private TrappingPolicy() {
	}

	/** False when the server disables wTrapping, or wWaypoints as a whole. */
	public static boolean allowsMod() {
		return ServerFeaturePolicy.allows(WaypointsFeature.WTRAPPING);
	}

	public static boolean allowsSneakChanges() {
		return allowsMod() && ServerFeaturePolicy.allows(WaypointsFeature.SNEAK_MODIFICATIONS);
	}

	public static boolean allowsSignChanges() {
		return allowsMod() && ServerFeaturePolicy.allows(WaypointsFeature.SIGN_MODIFICATIONS);
	}

	static void showBlocked(String feature) {
		// The mod can also be off through the player's own OneClient switch, which needs no server notice.
		if (ServerFeaturePolicy.disabledMask() == 0) return;
		UiToast.post("restrictions", "wUtilities", "Disabled on this server:\n\n- " + feature,
			UiToast.Level.WARN, UiToast.Icon.RESTRICTION, System.currentTimeMillis());
	}
}
