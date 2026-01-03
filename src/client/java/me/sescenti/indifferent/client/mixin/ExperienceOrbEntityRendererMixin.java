package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.ExperienceOrbEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrbEntityRenderer.class)
public class ExperienceOrbEntityRendererMixin {

    @Inject(method="vertex", at=@At("HEAD"), cancellable = true)
    private static void vertex(VertexConsumer vertexConsumer, MatrixStack.Entry matrix, float x, float y, int red, int green, int blue, float u, float v, int light, CallbackInfo ci) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();
        vertexConsumer.vertex(matrix, x, y, 0.0f).color(0xC0, 0xC0, 0xC0, 128).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrix, 0.0f, 1.0f, 0.0f);
    }
}
