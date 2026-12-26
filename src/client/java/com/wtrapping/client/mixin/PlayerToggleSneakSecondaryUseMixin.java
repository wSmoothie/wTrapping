package com.wtrapping.client.mixin;

import com.wtrapping.client.ToggleSneakService;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerToggleSneakSecondaryUseMixin {
	@Inject(method = "isSecondaryUseActive", at = @At("HEAD"), cancellable = true)
	private void wtrapping$unsneakForImprovedToggleSneakInteractions(CallbackInfoReturnable<Boolean> cir) {
		if (!ToggleSneakService.betterInteractions() || !ToggleSneakService.isEnabled()) {
			return;
		}
		if (!ToggleSneakService.interactionSuppressed()) {
			return;
		}
		cir.setReturnValue(false);
	}
}
