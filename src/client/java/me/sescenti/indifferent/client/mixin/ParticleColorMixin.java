package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import net.minecraft.util.math.ColorHelper;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BillboardParticle.class)
public abstract class ParticleColorMixin {
    @Shadow protected float red;
    @Shadow protected float green;
    @Shadow protected float blue;
    @Shadow protected float alpha;

    @Inject(method = "setColor", at = @At("TAIL"))
    private void setColor(float r, float g, float b, CallbackInfo ci) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        this.red = ((IndifferentConfig.CONFIG.blankColor >> 16) & 0xFF) / 255.0f;
        this.green = ((IndifferentConfig.CONFIG.blankColor >> 8) & 0xFF) / 255.0f;
        this.blue = (IndifferentConfig.CONFIG.blankColor & 0xFF) / 255.0f;
    }

    @Shadow public abstract float getSize(float tickProgress);
    @Shadow protected abstract float getMinU();
    @Shadow protected abstract float getMaxU();
    @Shadow protected abstract float getMinV();
    @Shadow protected abstract float getMaxV();
    @Shadow protected abstract BillboardParticle.RenderType getRenderType();

    @Inject(method = "renderVertex", at = @At("HEAD"), cancellable = true)
    protected void renderVertex(BillboardParticleSubmittable submittable, Quaternionf rotation, float x, float y, float z, float tickProgress, CallbackInfo ci) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();

        int color = ColorHelper.fromAbgr(
                ((int)(this.alpha * 255.0F) << 24) | IndifferentConfig.CONFIG.blankColor
        );
        submittable.render(this.getRenderType(), x, y, z, rotation.x, rotation.y, rotation.z, rotation.w, this.getSize(tickProgress), this.getMinU(), this.getMaxU(), this.getMinV(), this.getMaxV(), color, 1);
    }
}