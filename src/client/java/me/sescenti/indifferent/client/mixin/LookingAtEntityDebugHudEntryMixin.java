package me.sescenti.indifferent.client.mixin;

import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudLines;
import net.minecraft.client.gui.hud.debug.LookingAtEntityDebugHudEntry;
import net.minecraft.entity.Entity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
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
import java.util.List;

@Mixin(LookingAtEntityDebugHudEntry.class)
public class LookingAtEntityDebugHudEntryMixin {

    @Final @Shadow private static final Identifier SECTION_ID = Identifier.ofVanilla("looking_at_entity");

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk, CallbackInfo ci) {

        if (!IndifferentConfig.CONFIG.isChallengeEnabled) return;

        ci.cancel();

        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = minecraftClient.targetedEntity;
        List<String> list = new ArrayList<>();
        if (entity != null) {
            list.add(Formatting.UNDERLINE + "Targeted Entity");
            list.add("XXXXX");
        }

        lines.addLinesToSection(SECTION_ID, list);

        /*
        // original source:

        public void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            Entity entity = minecraftClient.targetedEntity;
            List<String> list = new ArrayList();
            if (entity != null) {
                list.add(String.valueOf(Formatting.UNDERLINE) + "Targeted Entity");
                list.add(String.valueOf(Registries.ENTITY_TYPE.getId(entity.getType())));
            }

            lines.addLinesToSection(SECTION_ID, list);
        }
        */
    }
}