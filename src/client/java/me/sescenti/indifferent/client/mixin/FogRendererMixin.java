package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.ColorHelper;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(method="getFogColor", at=@At("HEAD"), cancellable=true)
    private void getFogColor(Camera camera, float tickProgress, ClientWorld world, int viewDistance, float skyDarkness, CallbackInfoReturnable<Vector4f> cir) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        cir.cancel();
        cir.setReturnValue(
                new Vector4f(
                        ColorHelper.toRgbaVector(
                                ColorHelper.fullAlpha(IndifferentConfig.CONFIG.blankColor)
                        )
                )
        );
    }
}
