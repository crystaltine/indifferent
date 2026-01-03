package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Inject(method="getDarkness", at=@At("HEAD"), cancellable=true)
    private void getDarknessOverride(LivingEntity entity, float factor, float delta, CallbackInfoReturnable<Float> cir) {

        //System.out.println("[indifferent/LightmapTextureManagerMixin] getDarknessOverride called!");

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        cir.cancel();
        cir.setReturnValue(0.0f);
    }

    /*
    @Inject(method="update", at=@At("HEAD"), cancellable=true)
    public void updateOverride(float tickProgress, CallbackInfo ci) {

        // System.out.println("[indifferent/LightmapTextureManagerMixin] updateOverride called!");

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();
    }
     */

    @Inject(method="getBrightness(FI)F", at=@At("HEAD"), cancellable=true)
    private static void getBrightnessOverride(float ambientLight, int lightLevel, CallbackInfoReturnable<Float> cir) {

        //System.out.println("[indifferent/LightmapTextureManagerMixin] getBrightnessOverride called!");

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        cir.cancel();
        cir.setReturnValue(1.0f);
    }
}