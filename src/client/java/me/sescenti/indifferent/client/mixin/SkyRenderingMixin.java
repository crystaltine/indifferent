package me.sescenti.indifferent.client.mixin;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.client.render.*;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.attribute.EnvironmentAttributeInterpolator;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SkyRendering.class)
public class SkyRenderingMixin {


    @Inject(method="updateRenderState", at=@At("HEAD"), cancellable = true)
    public void updateRenderStateOverride(ClientWorld world, float tickProgress, Camera camera, SkyRenderState state, CallbackInfo ci) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();

        state.skybox = world.getDimension().skybox();
        if (state.skybox == DimensionType.Skybox.NONE) {
            return;
        }
        if (state.skybox == DimensionType.Skybox.END) {
            EndLightFlashManager endLightFlashManager = world.getEndLightFlashManager();
            if (endLightFlashManager == null) {
                return;
            }
            state.endFlashIntensity = endLightFlashManager.getSkyFactor(tickProgress);
            state.endFlashPitch = endLightFlashManager.getPitch();
            state.endFlashYaw = endLightFlashManager.getYaw();
            return;
        }
        EnvironmentAttributeInterpolator environmentAttributeInterpolator = camera.getEnvironmentAttributeInterpolator();
        state.sunAngle = environmentAttributeInterpolator.get(EnvironmentAttributes.SUN_ANGLE_VISUAL, tickProgress) * ((float)Math.PI / 180);
        state.moonAngle = environmentAttributeInterpolator.get(EnvironmentAttributes.MOON_ANGLE_VISUAL, tickProgress) * ((float)Math.PI / 180);
        state.starAngle = environmentAttributeInterpolator.get(EnvironmentAttributes.STAR_ANGLE_VISUAL, tickProgress) * ((float)Math.PI / 180);
        state.rainGradient = 1.0f - world.getRainGradient(tickProgress);
        state.starBrightness = (environmentAttributeInterpolator.get(EnvironmentAttributes.STAR_BRIGHTNESS_VISUAL, tickProgress)).floatValue();
        state.sunriseAndSunsetColor = IndifferentConfig.CONFIG.blankColor;
        state.moonPhase = environmentAttributeInterpolator.get(EnvironmentAttributes.MOON_PHASE_VISUAL, tickProgress);
        state.skyColor = IndifferentConfig.CONFIG.blankColor;
        state.shouldRenderSkyDark = false;
    }

    @Inject(method="renderSkyDark", at=@At("HEAD"), cancellable = true)
    public void renderSkyDarkOverride(CallbackInfo ci) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        ci.cancel();
    }

    @Inject(method="renderTopSky", at=@At("HEAD"), cancellable = true)
    public void renderTopSkyOverride(int i, CallbackInfo ci) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        ci.cancel();
    }


    @Inject(method="createSky", at=@At("HEAD"), cancellable = true)
    private void createSkyOverride(VertexConsumer vertexConsumer, float height, CallbackInfo ci) {

        // System.out.println("[indifferent/SkyRenderingMixin] create sky called!!");

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();


        vertexConsumer.vertex(0.0f, height, 0.0f);

        vertexConsumer.vertex(10.0f, 0, 0.0f);
        vertexConsumer.vertex(0.0f, 0, 10.0f);
        vertexConsumer.vertex(-10.0f, 0, 0.0f);
        vertexConsumer.vertex(0.0f, 0, -10.0f);
        vertexConsumer.vertex(10.0f, 0, 0.0f);


        /*
        for (int i = -180; i <= 180; i += 45) {
            vertexConsumer.vertex(MathHelper.cos((i * (Math.PI / 180))), height, MathHelper.sin((i * (Math.PI / 180))));
        }

         */
    }

    @Inject(method="createSunRise", at=@At("HEAD"), cancellable = true)
    private void createSunRiseOverride(CallbackInfoReturnable<GpuBuffer> cir) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        cir.cancel();

        int i = 18;
        int j = VertexFormats.POSITION_COLOR.getVertexSize();
        try (BufferAllocator bufferAllocator = BufferAllocator.fixedSized(18 * j);){
            BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
            int k = ColorHelper.getWhite(1.0f);
            int l = ColorHelper.getWhite(1.0f);
            bufferBuilder.vertex(0.0f, 100.0f, 0.0f).color(k);
            for (int m = 0; m <= 16; ++m) {
                float f = (float)m * ((float)Math.PI * 2) / 16.0f;
                float g = MathHelper.sin(f);
                float h = MathHelper.cos(f);
                bufferBuilder.vertex(g * 120.0f, h * 120.0f, -h * 40.0f).color(l);
            }
            BuiltBuffer builtBuffer = bufferBuilder.end();
            try {
                GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Sunrise/Sunset fan", GpuBuffer.USAGE_VERTEX, builtBuffer.getBuffer());
                builtBuffer.close();
                cir.setReturnValue(gpuBuffer);
            } catch (Throwable throwable) {
                if (builtBuffer != null) {
                    try {
                        builtBuffer.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }
                throw throwable;
            }
        }
    }
}