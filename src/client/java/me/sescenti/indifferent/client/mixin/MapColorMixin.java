package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.ColorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MapColor.class)
public class MapColorMixin {

    @Inject(method = "getRenderColor", at = @org.spongepowered.asm.mixin.injection.At("HEAD"), cancellable = true)
    public void getRenderColor(MapColor.Brightness brightness, CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        cir.cancel();

        cir.setReturnValue(ColorHelper.fullAlpha(IndifferentConfig.CONFIG.blankColor));
    }
}
