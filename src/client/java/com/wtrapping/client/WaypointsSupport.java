package com.wtrapping.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Asks wWaypoints whether it works with this wTrapping. wWaypoints owns that decision, so wTrapping never names a
 * wWaypoints version. Versions that still have Extras lack the class asked here, and wTrapping then stays off.
 * This runs before Minecraft's classes load, so it must not use them.
 */
public final class WaypointsSupport {
	private static final boolean ACTIVE = ask();

	private WaypointsSupport() {
	}

	public static boolean active() {
		return ACTIVE;
	}

	private static boolean ask() {
		try (InputStream version = WaypointsSupport.class.getResourceAsStream("/assets/wtrapping/version.txt")) {
			return version != null && (boolean) Class.forName("com.wwaypoints.client.addon.WTrappingVersions")
				.getMethod("supports", String.class)
				.invoke(null, new String(version.readAllBytes(), StandardCharsets.UTF_8).trim());
		} catch (IOException | ReflectiveOperationException | LinkageError unsupported) {
			return false;
		}
	}
}
