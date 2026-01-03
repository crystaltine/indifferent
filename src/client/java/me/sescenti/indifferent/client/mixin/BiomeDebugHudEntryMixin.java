package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.BiomeDebugHudEntry;
import net.minecraft.client.gui.hud.debug.DebugHudLines;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BiomeDebugHudEntry.class)
public class BiomeDebugHudEntryMixin {

    @Final @Shadow private static Identifier SECTION_ID = Identifier.ofVanilla("biome");

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk, CallbackInfo ci) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();

        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = minecraftClient.getCameraEntity();
        if (entity != null && minecraftClient.world != null) {
            BlockPos blockPos = entity.getBlockPos();
            if (minecraftClient.world.isInHeightLimit(blockPos.getY())) {
                if (SharedConstants.SHOW_SERVER_DEBUG_VALUES && world instanceof ServerWorld) {
                    Identifier var8 = SECTION_ID;
                    lines.addLinesToSection(var8, List.of("Biome: XXXXX", "Server Biome: XXXXX"));
                } else {
                    lines.addLine("Biome: XXXXX");
                }
            }
        }

        /*
        // original source:

        public void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            Entity entity = minecraftClient.getCameraEntity();
            if (entity != null && minecraftClient.world != null) {
                BlockPos blockPos = entity.getBlockPos();
                if (minecraftClient.world.isInHeightLimit(blockPos.getY())) {
                    if (SharedConstants.SHOW_SERVER_DEBUG_VALUES && world instanceof ServerWorld) {
                        Identifier var8 = SECTION_ID;
                        String var10002 = "Biome: " + getBiomeAsString(minecraftClient.world.getBiome(blockPos));
                        RegistryEntry var10003 = world.getBiome(blockPos);
                        lines.addLinesToSection(var8, List.of(var10002, "Server Biome: " + getBiomeAsString(var10003)));
                    } else {
                        RegistryEntry var10001 = minecraftClient.world.getBiome(blockPos);
                        lines.addLine("Biome: " + getBiomeAsString(var10001));
                    }
                }
            }
        }
        */
    }
}