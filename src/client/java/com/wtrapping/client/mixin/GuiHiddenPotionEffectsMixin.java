package com.wtrapping.client.mixin;

import com.wtrapping.client.TrappingConfig;
import com.wtrapping.client.TrappingPolicy;
//? if <26.2
import net.minecraft.client.gui.Gui;
//? if >=26.2
//import net.minecraft.client.gui.Hud;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

//? if <26.2
@Mixin(Gui.class)
//? if >=26.2
//@Mixin(Hud.class)
public class GuiHiddenPotionEffectsMixin {
	@Redirect(
		//? if <26.1
		method = "renderEffects",
		//? if >=26.1
		//method = "extractEffects",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;showIcon()Z")
	)
	private boolean wtrapping$showHiddenEffectsOnHud(MobEffectInstance instance) {
		return instance.showIcon() || TrappingConfig.get().showHiddenPotionEffects && TrappingPolicy.allowsMod();
	}
}
