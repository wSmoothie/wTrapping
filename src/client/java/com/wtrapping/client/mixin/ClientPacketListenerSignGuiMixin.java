package com.wtrapping.client.mixin;

import com.wtrapping.client.TrappingConfig;
import com.wtrapping.client.TrappingPolicy;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerSignGuiMixin {
	@Inject(method = "handleOpenSignEditor", at = @At("HEAD"), cancellable = true)
	private void wtrapping$disableSignEditorPopup(ClientboundOpenSignEditorPacket packet, CallbackInfo ci) {
		if (TrappingConfig.get().disableSignPopup && TrappingPolicy.allowsSignChanges()) {
			ci.cancel();
		}
	}
}
