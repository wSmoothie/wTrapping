package com.wtrapping.client;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

/** Presentation only: never replace network profiles, UUIDs, chat signatures or scoreboard state. */
public final class NickHider {
	private static UUID accountId;
	private static CompletableFuture<GameProfile> profile;
	private static PlayerInfo accountInfo;

	private NickHider() { }

	public static boolean enabled() {
		return TrappingConfig.get().nickHider && TrappingPolicy.allowsMod();
	}

	public static boolean isLocal(UUID id) {
		Minecraft minecraft = Minecraft.getInstance();
		return enabled() && matchesLocal(id, minecraft.getUser().getProfileId(),
			minecraft.player == null ? null : minecraft.player.getUUID());
	}

	static boolean matchesLocal(UUID id, UUID account, UUID entity) {
		return id != null && (id.equals(account) || id.equals(entity));
	}

	public static Component name() {
		return Component.literal(Minecraft.getInstance().getUser().getName());
	}

	public static PlayerInfo replacement(PlayerInfo listed) {
		// The private texture-only entry must pass through vanilla, avoiding recursive interception.
		if (listed == accountInfo || !enabled()) return null;
		//? if >=1.21.9 {
		UUID id = listed.getProfile().id();
		//?} else {
		/*UUID id = listed.getProfile().getId();
		*///?}
		return isLocal(id) ? accountInfo() : null;
	}

	private static PlayerInfo accountInfo() {
		Minecraft minecraft = Minecraft.getInstance();
		UUID id = minecraft.getUser().getProfileId();
		if (id == null) return null;
		if (!id.equals(accountId)) {
			accountId = id;
			accountInfo = null;
			// Profile resolution may join the login future. Keep it off the render thread.
			profile = CompletableFuture.supplyAsync(() -> {
				//? if >=1.20.2 {
				return minecraft.getGameProfile();
				//?} else {
				/*GameProfile authenticated = new GameProfile(id, minecraft.getUser().getName());
				authenticated.getProperties().putAll(minecraft.getProfileProperties());
				return authenticated;
				*///?}
			}).exceptionally(error -> {
				WTrapping.LOGGER.warn("Unable to resolve Nick Hider account profile", error);
				return null;
			});
		}
		GameProfile authenticated = profile.getNow(null);
		if (accountInfo == null && authenticated != null) {
			// Vanilla owns asynchronous texture loading, signed texture checks, model and cape selection.
			accountInfo = new PlayerInfo(authenticated, false);
		}
		return accountInfo;
	}
}
