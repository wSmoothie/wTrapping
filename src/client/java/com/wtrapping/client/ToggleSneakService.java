package com.wtrapping.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.wwaypoints.client.KeyInputService;
import com.wwaypoints.client.compat.ClientScreenCompat;
import com.wwaypoints.client.compat.FlashbackInputCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public final class ToggleSneakService {
	private static final ThreadLocal<Integer> INTERACTION_SUPPRESS_DEPTH = ThreadLocal.withInitial(() -> 0);
	private static volatile boolean enabled;
	private static boolean normalKeyWasDown;
	private static boolean cancelArmed;

	private ToggleSneakService() {
	}

	/** True while a Toggle Sneak key is bound. Otherwise Minecraft's own sneak setting is left alone. */
	public static boolean controlsVanillaSneak() {
		return TrappingKeys.toggleSneakBound() && TrappingPolicy.allowsMod();
	}

	public static boolean isEnabled() {
		return enabled && TrappingPolicy.allowsMod();
	}

	public static boolean staySneakedInContainers() {
		return controlsVanillaSneak() && TrappingPolicy.allowsSneakChanges() && TrappingConfig.get().staySneakedInContainers;
	}

	public static boolean betterInteractions() {
		return TrappingPolicy.allowsSneakChanges() && TrappingConfig.get().betterSneakInteractions;
	}

	public static boolean keybindOverrides() {
		return TrappingPolicy.allowsSneakChanges() && TrappingConfig.get().sneakKeybindOverrides;
	}

	public static void toggle(Minecraft client) {
		if (!TrappingPolicy.allowsMod()) {
			forceDisable(client);
			return;
		}
		if (!canToggle(client != null && ClientScreenCompat.screen(client) != null)) return;
		boolean next = !enabled;
		if (next && client != null && client.options != null && client.options.keyShift != null) {
			client.options.keyShift.setDown(false);
		}
		enabled = next;
		// Only a new normal-sneak tap may cancel this toggle, not the activating press
		// when both actions share a key or normal sneak is already held.
		cancelArmed = false;
		normalKeyWasDown = isPhysicalSneakKeyDown(client);
	}

	public static boolean canToggle(boolean screenOpen) {
		return TrappingPolicy.allowsMod() && (!screenOpen || TrappingPolicy.allowsSneakChanges());
	}

	public static void tick(Minecraft client) {
		if (!TrappingPolicy.allowsMod() || enabled && !TrappingKeys.toggleSneakBound()) {
			forceDisable(client);
			return;
		}
		tickKeybindOverrides(client);
	}

	static void tickKeybindOverrides(Minecraft client) {
		boolean physicalSneakDown = isPhysicalSneakKeyDown(client);
		if (FlashbackInputCompat.keyboardCaptured() || client != null && ClientScreenCompat.screen(client) != null
			|| !keybindOverrides() || !enabled) {
			cancelArmed = false;
			normalKeyWasDown = physicalSneakDown;
			return;
		}
		if (!normalKeyWasDown && physicalSneakDown) {
			cancelArmed = true;
		}
		if (normalKeyWasDown && !physicalSneakDown && cancelArmed) {
			enabled = false;
			cancelArmed = false;
			if (client != null && client.options != null && client.options.keyShift != null) {
				client.options.keyShift.setDown(false);
			}
		}
		normalKeyWasDown = physicalSneakDown;
	}

	/** Text above the hotbar, or null when the indicator is hidden. */
	static Component indicator() {
		TrappingConfig.IndicatorMode mode = TrappingConfig.get().toggleSneakIndicator;
		if (!isEnabled() || mode == TrappingConfig.IndicatorMode.OFF) return null;
		if (mode == TrappingConfig.IndicatorMode.WHEN_CRAWLING && !isVisuallyCrawling(Minecraft.getInstance().player)) return null;
		return Component.literal("Toggle Sneak Enabled").withStyle(ChatFormatting.GRAY);
	}

	public static boolean interactionSuppressed() {
		Integer depth = INTERACTION_SUPPRESS_DEPTH.get();
		return depth != null && depth > 0;
	}

	public static boolean vanillaInteractionOverrideActive(Minecraft client) {
		return enabled
			&& betterInteractions()
			&& !TrappingConfig.get().sneakKeybindOverrides
			&& client != null
			&& ClientScreenCompat.screen(client) == null
			&& isPhysicalSneakKeyDown(client);
	}

	public static void pushInteractionSuppression() {
		INTERACTION_SUPPRESS_DEPTH.set(INTERACTION_SUPPRESS_DEPTH.get() + 1);
	}

	public static void popInteractionSuppression() {
		int depth = INTERACTION_SUPPRESS_DEPTH.get();
		INTERACTION_SUPPRESS_DEPTH.set(Math.max(0, depth - 1));
	}

	public static void forceDisable(Minecraft client) {
		boolean wasEnabled = enabled;
		enabled = false;
		cancelArmed = false;
		normalKeyWasDown = false;
		INTERACTION_SUPPRESS_DEPTH.remove();
		// Repeated whole-mod enforcement must not clear the player's vanilla sneak key.
		if (wasEnabled && client != null && client.options != null && client.options.keyShift != null) {
			client.options.keyShift.setDown(false);
		}
	}

	private static boolean isPhysicalSneakKeyDown(Minecraft client) {
		if (client == null || client.options == null || client.options.keyShift == null || client.getWindow() == null) {
			return false;
		}
		try {
			InputConstants.Key key = KeyInputService.keyFromName(client.options.keyShift.saveString());
			if (key == null) {
				return false;
			}
			if (key.getType() == InputConstants.Type.MOUSE) {
				int button = key.getValue();
				return button >= 0 && GLFW.glfwGetMouseButton(client.getWindow().handle(), button) == GLFW.GLFW_PRESS;
			}
			//? if <26.3 {
			if (key.getType() == InputConstants.Type.SCANCODE) {
				return false;
			}
			//?}
			return key.getValue() > 0 && InputConstants.isKeyDown(client.getWindow(), key.getValue());
		} catch (Throwable ignored) {
			return false;
		}
	}

	private static boolean isVisuallyCrawling(Player player) {
		try {
			return player != null && player.getPose() == Pose.SWIMMING && player.onGround() && !player.isInWater();
		} catch (Throwable ignored) {
			return false;
		}
	}
}
