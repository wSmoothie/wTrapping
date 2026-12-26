package com.wtrapping.client.mixin;

import com.wtrapping.client.NickHider;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public abstract class NickHiderTabNameMixin {
	@Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
	private void wtrapping$accountTabName(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
		//? if >=1.21.9 {
		boolean local = NickHider.isLocal(info.getProfile().id());
		//?} else {
		/*boolean local = NickHider.isLocal(info.getProfile().getId());
		*///?}
		if (local) {
			Component real = NickHider.name();
			Component original = cir.getReturnValue();
			// Keep ordinary tab formatting when the real account name is already visible.
			if (!original.getString().contains(real.getString())) {
				cir.setReturnValue(net.minecraft.world.scores.PlayerTeam.formatNameForTeam(info.getTeam(), real)
					.withStyle(original.getStyle()));
			}
		}
	}
}
