package com.wtrapping.client.mixin;

import com.wtrapping.client.NickHider;
import com.wwaypoints.client.skin.PlayerSkinPreview;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
//? if >=1.21.9 {
import net.minecraft.world.entity.player.PlayerSkin;
//?} else if >=1.20.2 {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public abstract class NickHiderPlayerInfoMixin {
	//? if >=1.20.2 {
	@Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
	private void wtrapping$accountSkin(CallbackInfoReturnable<PlayerSkin> cir) {
		PlayerInfo real = NickHider.replacement((PlayerInfo) (Object) this);
		if (real != null) {
			var account = Minecraft.getInstance().getUser();
			cir.setReturnValue(PlayerSkinPreview.withBody(real.getSkin(), account.getName(), account.getProfileId(), real.getProfile()));
		}
	}
	//?} else {
	/*@Inject(method = "getSkinLocation", at = @At("HEAD"), cancellable = true)
	private void wtrapping$accountSkin(CallbackInfoReturnable<net.minecraft.resources.Identifier> cir) {
		PlayerInfo real = NickHider.replacement((PlayerInfo) (Object) this);
		if (real != null) {
			var account = Minecraft.getInstance().getUser();
			cir.setReturnValue(PlayerSkinPreview.withBody(real.getSkinLocation(), account.getName(), account.getProfileId(), real.getProfile()));
		}
	}

	@Inject(method = "getCapeLocation", at = @At("HEAD"), cancellable = true)
	private void wtrapping$accountCape(CallbackInfoReturnable<net.minecraft.resources.Identifier> cir) {
		PlayerInfo real = NickHider.replacement((PlayerInfo) (Object) this);
		if (real != null) cir.setReturnValue(real.getCapeLocation());
	}

	@Inject(method = "getElytraLocation", at = @At("HEAD"), cancellable = true)
	private void wtrapping$accountElytra(CallbackInfoReturnable<net.minecraft.resources.Identifier> cir) {
		PlayerInfo real = NickHider.replacement((PlayerInfo) (Object) this);
		if (real != null) cir.setReturnValue(real.getElytraLocation());
	}

	@Inject(method = "getModelName", at = @At("HEAD"), cancellable = true)
	private void wtrapping$accountModel(CallbackInfoReturnable<String> cir) {
		PlayerInfo real = NickHider.replacement((PlayerInfo) (Object) this);
		if (real != null) cir.setReturnValue(PlayerSkinPreview.modelName(real.getProfile(), real.getModelName()));
	}
	*///?}
}
