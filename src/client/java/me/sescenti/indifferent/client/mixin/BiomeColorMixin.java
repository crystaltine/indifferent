package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public class BiomeColorMixin {
    @Inject(method="getWaterColor", at=@At("HEAD"), cancellable = true)
    private void getWaterColorOverride(CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }
    @Inject(method="getFoliageColor", at=@At("HEAD"), cancellable = true)
    private void getFoliageColorOverride(CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }
    @Inject(method="getDryFoliageColor", at=@At("HEAD"), cancellable = true)
    private void getDryFoliageColorOverride(CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }
    @Inject(method="getGrassColor", at=@At("HEAD"), cancellable = true)
    private void getGrassColorOverride(CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }
    @Inject(method="getGrassColorAt", at=@At("HEAD"), cancellable = true)
    private void getGrassColorAtOverride(double x, double z, CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }
}