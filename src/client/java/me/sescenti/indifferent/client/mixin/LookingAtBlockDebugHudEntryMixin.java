package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.client.gui.hud.debug.DebugHudLines;
import net.minecraft.client.gui.hud.debug.LookingAtBlockDebugHudEntry;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
@Mixin(LookingAtBlockDebugHudEntry.class)
public class LookingAtBlockDebugHudEntryMixin {

    @Final @Shadow private static final Identifier SECTION_ID = Identifier.ofVanilla("looking_at_block");

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk, CallbackInfo ci) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();

        World world2 = SharedConstants.SHOW_SERVER_DEBUG_VALUES ? world : MinecraftClient.getInstance().world;
        Entity entity = MinecraftClient.getInstance().getCameraEntity();
        if (entity == null || world2 == null) {
            return;
        }
        HitResult hitResult = entity.raycast(20.0, 0.0f, false);
        ArrayList<String> list = new ArrayList<>();
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
            list.add(Formatting.UNDERLINE + "Targeted Block: " + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ());
            list.add("XXXXX");
        }
        lines.addLinesToSection(SECTION_ID, list);

        /*
        // original source:

        @Override
        public void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk) {
            World world2;
            Entity entity = MinecraftClient.getInstance().getCameraEntity();
            Object object = world2 = SharedConstants.SHOW_SERVER_DEBUG_VALUES ? world : MinecraftClient.getInstance().world;
            if (entity == null || world2 == null) {
                return;
            }
            HitResult hitResult = entity.raycast(20.0, 0.0f, false);
            ArrayList<String> list = new ArrayList<String>();
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
                BlockState blockState = world2.getBlockState(blockPos);
                list.add(String.valueOf(Formatting.UNDERLINE) + "Targeted Block: " + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ());
                list.add(String.valueOf(Registries.BLOCK.getId((Object)blockState.getBlock())));
                for (Map.Entry<Property<?>, Comparable<?>> entry : blockState.getEntries().entrySet()) {
                    list.add(this.getBlockPropertyLine(entry));
                }
                blockState.streamTags().map(tag -> "#" + String.valueOf(tag.id())).forEach(list::add);
            }
            lines.addLinesToSection(SECTION_ID, list);
        }
        */
    }
}