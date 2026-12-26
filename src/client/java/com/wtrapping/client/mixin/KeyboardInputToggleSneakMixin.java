package com.wtrapping.client.mixin;

import com.wtrapping.client.ToggleSneakService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.player.KeyboardInput;
//? if !(forge && <1.21.11) {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//?} else
//import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputToggleSneakMixin {
	@Shadow @Final private Options options;

	// Read the toggle at the same point as vanilla's sneak key. In particular,
	// LocalPlayer must calculate crouching from the previous input before this tick.
	//? if forge && <1.21.11
	//@Redirect(
	//? if !(forge && <1.21.11)
	@WrapOperation(
		method = "tick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z")
	)
	private boolean wtrapping$readSneakInput(KeyMapping key
		//? if !(forge && <1.21.11)
		, Operation<Boolean> original
	) {
		//? if forge && <1.21.11
		//boolean down = key.isDown();
		//? if !(forge && <1.21.11)
		boolean down = original.call(key);
		if (down || key != options.keyShift || !ToggleSneakService.isEnabled()
			|| ToggleSneakService.interactionSuppressed()) {
			return down;
		}
		if (!ToggleSneakService.staySneakedInContainers()) {
			Minecraft mc = Minecraft.getInstance();
			if (mc != null && com.wwaypoints.client.compat.ClientScreenCompat.screen(mc) != null) {
				return down;
			}
		}
		return true;
	}
}
