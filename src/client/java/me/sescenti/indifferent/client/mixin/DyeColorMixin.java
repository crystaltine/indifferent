package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.block.MapColor;
import net.minecraft.util.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DyeColor.class)
public class DyeColorMixin {
    @Inject(method="getEntityColor", at=@At("TAIL"), cancellable = true)
    private void getEntityColorOverride(CallbackInfoReturnable<Integer> cir) {
        if (IndifferentConfig.CONFIG == null || !IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue((0xFF << 24) | IndifferentConfig.CONFIG.blankColor);
    }

    @Inject(method="getFireworkColor", at=@At("TAIL"), cancellable = true)
    private void getFireworkColorOverride(CallbackInfoReturnable<Integer> cir) {
        if (IndifferentConfig.CONFIG == null || !IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }

    @Inject(method="getSignColor", at=@At("TAIL"), cancellable = true)
    private void getSignColorOverride(CallbackInfoReturnable<Integer> cir) {
        if (IndifferentConfig.CONFIG == null || !IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }

    @Inject(method="getMapColor", at=@At("TAIL"), cancellable = true)
    private void getMapColorOverride(CallbackInfoReturnable<MapColor> cir) {
        if (IndifferentConfig.CONFIG == null || !IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(MapColor.GRAY);
    }
}