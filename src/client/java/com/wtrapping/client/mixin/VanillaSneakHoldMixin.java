package com.wtrapping.client.mixin;

import com.wtrapping.client.ToggleSneakService;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Overrides input behavior, never the saved vanilla option or other toggle mappings. */
@Mixin(ToggleKeyMapping.class)
public abstract class VanillaSneakHoldMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", target = "Ljava/util/function/BooleanSupplier;getAsBoolean()Z"))
    private boolean wtrapping$useHoldForSneak(BooleanSupplier original) {
        Minecraft client = Minecraft.getInstance();
        if (client != null && client.options != null && (Object)this == client.options.keyShift
            && ToggleSneakService.controlsVanillaSneak()) return false;
        return original.getAsBoolean();
    }
}
