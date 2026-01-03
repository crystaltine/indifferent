package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudLines;
import net.minecraft.client.gui.hud.debug.LookingAtFluidDebugHudEntry;
import net.minecraft.entity.Entity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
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

import java.util.ArrayList;
import java.util.Objects;

@Mixin(LookingAtFluidDebugHudEntry.class)
public class LookingAtFluidDebugHudEntryMixin {

    @Final @Shadow private static final Identifier SECTION_ID = Identifier.ofVanilla("looking_at_fluid");

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk, CallbackInfo ci) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();

        World world2 = SharedConstants.SHOW_SERVER_DEBUG_VALUES ? world : MinecraftClient.getInstance().world;
        Entity entity = MinecraftClient.getInstance().getCameraEntity();
        if (entity == null || world2 == null) {
            return;
        }
        HitResult hitResult = entity.raycast(20.0, 0.0f, true);
        ArrayList<String> list = new ArrayList<>();
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
            list.add(Formatting.UNDERLINE + "Targeted Fluid: " + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ());
            list.add("XXXXX");
            Objects.requireNonNull(list);
        }

        lines.addLinesToSection(SECTION_ID, list);

        /*
        // original source:

        public void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk) {
            Entity entity = MinecraftClient.getInstance().getCameraEntity();
            World world2 = SharedConstants.SHOW_SERVER_DEBUG_VALUES ? world : MinecraftClient.getInstance().world;
            if (entity != null && world2 != null) {
                HitResult hitResult = entity.raycast(20.0, 0.0F, true);
                List<String> list = new ArrayList();
                if (hitResult.getType() == Type.BLOCK) {
                    BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
                    FluidState fluidState = ((World)world2).getFluidState(blockPos);
                    String var10001 = String.valueOf(Formatting.UNDERLINE);
                    list.add(var10001 + "Targeted Fluid: " + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ());
                    list.add(String.valueOf(Registries.FLUID.getId(fluidState.getFluid())));
                    Iterator var11 = fluidState.getEntries().entrySet().iterator();

                    while(var11.hasNext()) {
                        Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var11.next();
                        list.add(this.getFluidPropertyLine(entry));
                    }

                    Stream var10000 = fluidState.streamTags().map((tag) -> {
                        return "#" + String.valueOf(tag.id());
                    });
                    Objects.requireNonNull(list);
                    var10000.forEach(list::add);
                }

                lines.addLinesToSection(SECTION_ID, list);
            }
        }
        */
    }
}