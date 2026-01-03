package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.block.BlockState;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockColors.class)
public class BlockColorMixin {
    @Inject(method="getColor", at=@At("HEAD"), cancellable = true)
    private void getColorOverride(BlockState state, BlockRenderView world, BlockPos pos, int tintIndex, CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.cancel();
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }

    @Inject(method="getParticleColor", at=@At("HEAD"), cancellable = true)
    private void getParticleColorOverride(BlockState state, World world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;
        cir.cancel();
        cir.setReturnValue(IndifferentConfig.CONFIG.blankColor);
    }
}