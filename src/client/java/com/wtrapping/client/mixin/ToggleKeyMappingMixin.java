package com.wtrapping.client.mixin;

import com.wtrapping.client.ToggleSneakService;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {
	@Shadow @Final private BooleanSupplier needsToggle;
	@Shadow private boolean releasedByScreenWhenDown;
	@Shadow @Final private boolean shouldRestore;

	@Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
	private void wtrapping$ignoreNormalSneakWhileToggleSneakEnabled(boolean down, CallbackInfo ci) {
		if (!com.wtrapping.client.TrappingPolicy.allowsSneakChanges()) return;
		if (!ToggleSneakService.isEnabled()) {
			return;
		}
		String name = ((KeyMapping) (Object) this).getName();
		if (!"key.sneak".equals(name)) {
			return;
		}
		ci.cancel();
	}

	@Inject(method = "release", at = @At("HEAD"), cancellable = true)
	private void wtrapping$dontUntoggleSneakWhileInGuis(CallbackInfo ci) {
		if (!ToggleSneakService.staySneakedInContainers()) {
			return;
		}
		String name = ((KeyMapping) (Object) this).getName();
		if (!"key.sneak".equals(name)) {
			return;
		}
		if (!needsToggle.getAsBoolean()) {
			return;
		}
		if (!((KeyMapping) (Object) this).isDown()) {
			return;
		}

		// Vanilla calls KeyMapping.releaseAll() when opening screens, which would temporarily un-sneak even in toggle mode.
		// Keep sneak toggled on while the screen is open; we intentionally do NOT mark releasedByScreenWhenDown, because
		// setScreen(null) will call restoreToggleStatesOnScreenClosed(), which would otherwise toggle sneak OFF.
		ci.cancel();
	}

	@Inject(method = "shouldRestoreStateOnScreenClosed", at = @At("HEAD"), cancellable = true)
	private void wtrapping$restoreSneakRegardlessOfKeyType(CallbackInfoReturnable<Boolean> cir) {
		String name = ((KeyMapping) (Object) this).getName();
		if (!"key.sneak".equals(name) || !ToggleSneakService.staySneakedInContainers()) {
			return;
		}

		// If the key never got released/reset (e.g., we kept it down through a GUI), don't "restore" by toggling it off.
		if (((KeyMapping) (Object) this).isDown()) {
			releasedByScreenWhenDown = false;
			cir.setReturnValue(false);
			return;
		}

		boolean restore = shouldRestore && needsToggle.getAsBoolean() && releasedByScreenWhenDown;
		releasedByScreenWhenDown = false;
		cir.setReturnValue(restore);
	}
}
