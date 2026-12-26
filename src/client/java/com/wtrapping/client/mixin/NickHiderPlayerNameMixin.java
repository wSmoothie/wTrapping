package com.wtrapping.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.wtrapping.client.NickHider;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class NickHiderPlayerNameMixin {
	@ModifyExpressionValue(method = "getDisplayName", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/entity/player/Player;getName()Lnet/minecraft/network/chat/Component;"))
	private Component wtrapping$accountName(Component original) {
		// Replace only the rendered name; vanilla still applies team formatting and decorations.
		return (Object) this == Minecraft.getInstance().player && NickHider.enabled()
			? NickHider.name() : original;
	}
}
