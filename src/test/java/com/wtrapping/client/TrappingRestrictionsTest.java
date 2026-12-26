package com.wtrapping.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.wwaypoints.client.ServerFeaturePolicy;
import com.wwaypoints.client.addon.ExtrasHandoff;
import com.wwaypoints.client.screen.UiToast;
import com.wwaypoints.protocol.WaypointsPolicyPayload;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class TrappingRestrictionsTest {
	//? if >=1.21.9 {
	private static final KeyMapping.Category CATEGORY =
		KeyMapping.Category.register(Identifier.fromNamespaceAndPath("wtrapping", "test"));
	//?} else
	//private static final String CATEGORY = "key.categories.wtrapping.test";
	private final TrappingConfig config = new TrappingConfig();

	@BeforeEach void setUp() throws Exception {
		config.sneakKeybindOverrides = true;
		TrappingConfig.replace(config);
		bindToggle(key("test.toggle", "key.keyboard.c"));
	}

	@AfterEach void reset() throws Exception {
		ToggleSneakService.forceDisable(null);
		ServerFeaturePolicy.reset();
		UiToast.clear();
		TrappingConfig.replace(null);
		bindToggle(null);
	}

	@Test void wWaypointsAcceptsThisVersion() {
		assertTrue(WaypointsSupport.active());
	}

	@Test void sneakRestrictionKeepsBasicToggleSneakAndSavedChoices() {
		ToggleSneakService.toggle(null);
		restrict(0x02);
		assertTrue(ToggleSneakService.isEnabled());
		assertTrue(ToggleSneakService.canToggle(false));
		assertFalse(ToggleSneakService.canToggle(true));
		assertFalse(ToggleSneakService.staySneakedInContainers() || ToggleSneakService.betterInteractions()
			|| ToggleSneakService.keybindOverrides());
		assertTrue(TrappingPolicy.allowsSignChanges());
		ServerFeaturePolicy.reset();
		assertTrue(ToggleSneakService.staySneakedInContainers() && ToggleSneakService.betterInteractions()
			&& ToggleSneakService.keybindOverrides());
		assertTrue(config.staySneakedInContainers && config.betterSneakInteractions && config.sneakKeybindOverrides);
	}

	@Test void signRestrictionLeavesSneakAlone() {
		restrict(0x04);
		assertFalse(TrappingPolicy.allowsSignChanges());
		assertTrue(TrappingPolicy.allowsSneakChanges());
	}

	@Test void disablingEitherModTurnsEverythingOff() {
		// 0x01 is the existing "disable wWaypoints" setting; 0x08 and 0x0E disable only wTrapping.
		for (int mask : new int[] {0x01, 0x08, 0x0E}) {
			ToggleSneakService.toggle(null);
			assertTrue(ToggleSneakService.isEnabled());
			restrict(mask);
			assertFalse(ToggleSneakService.isEnabled());
			ToggleSneakService.tick(null);
			ServerFeaturePolicy.reset();
			assertFalse(ToggleSneakService.isEnabled(), "Leaving the server must not resume an old toggle");
		}
	}

	@Test void vanillaSneakIsUntouchedUntilAKeyIsBound() throws Exception {
		assertTrue(ToggleSneakService.controlsVanillaSneak());
		ToggleSneakService.toggle(null);
		bindToggle(key("test.unbound", "key.keyboard.unknown"));
		assertFalse(ToggleSneakService.controlsVanillaSneak() || ToggleSneakService.staySneakedInContainers());
		ToggleSneakService.tick(null);
		assertFalse(ToggleSneakService.isEnabled(), "Clearing the key must not leave the player stuck sneaking");
	}

	@Test void blockedNoticeUsesTheWaypointsNotifications() {
		TrappingPolicy.showBlocked("wTrapping");
		assertNull(UiToast.current(System.currentTimeMillis()));
		restrict(0x0E);
		UiToast.clear();
		TrappingPolicy.showBlocked("wTrapping");
		assertEquals("Disabled on this server:\n\n- wTrapping", UiToast.current(System.currentTimeMillis()).text());
	}

	@Test void importFillsOnlyUnboundKeys() {
		ExtrasHandoff.Data extras = new ExtrasHandoff.Data();
		extras.toggleSneakKey = "key.keyboard.v:SHIFT";
		extras.signPopupKey = "key.mouse.4";
		KeyMapping bound = key("test.bound", "key.keyboard.b"), empty = key("test.empty", "key.keyboard.unknown");
		assertEquals(Map.of("key.wtrapping.test.empty", "key.keyboard.v:SHIFT"), ExtrasImport.keys(extras, empty, bound, bound));
		extras.sneakKeyReplaced = true;
		assertEquals(1, ExtrasImport.keys(extras, empty, bound, bound).size(), "A sneak key the player chose stays");
		String lent = extras.toggleSneakKey;
		extras.toggleSneakKey = bound.saveString();
		assertEquals(Map.of("key.wtrapping.test.empty", bound.saveString(), bound.getName(), "key.keyboard.unknown"),
			ExtrasImport.keys(extras, empty, bound, bound));
		KeyMapping kept = key("test.kept", "key.keyboard.b");
		extras.signPopupKey = "key.keyboard.unknown";
		assertEquals(Map.of(bound.getName(), "key.keyboard.unknown"), ExtrasImport.keys(extras, kept, bound, bound),
			"One key must not do both when Toggle Sneak kept its binding");
		extras.signPopupKey = "key.mouse.4";
		extras.toggleSneakKey = lent;
		assertEquals(Map.of("key.wtrapping.test.empty", "key.mouse.4"), ExtrasImport.keys(extras, bound, empty, bound));
		extras.toggleSneakKey = "key.keyboard.unknown:NONE";
		assertTrue(ExtrasImport.keys(extras, empty, bound, bound).isEmpty());
	}

	private static void restrict(int mask) {
		assertTrue(ServerFeaturePolicy.apply(new WaypointsPolicyPayload(mask)));
	}

	private static KeyMapping key(String name, String key) {
		InputConstants.Key bound = InputConstants.getKey(key);
		return new KeyMapping("key.wtrapping." + name, bound.getType(), bound.getValue(), CATEGORY);
	}

	private static void bindToggle(KeyMapping mapping) throws Exception {
		var field = TrappingKeys.class.getDeclaredField("toggleSneak");
		field.setAccessible(true);
		field.set(null, mapping);
	}
}
