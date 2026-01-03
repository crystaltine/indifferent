package me.sescenti.indifferent.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StemBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

public class IndifferentClient implements ClientModInitializer {

    public static boolean isPackRegistered = false;

    @Override
    public void onInitializeClient() {
        IndifferentConfig.load();

        if (IndifferentConfig.CONFIG.isChallengeEnabled && !isPackRegistered) {
            ResourceLoader.registerBuiltinPack(
                    Identifier.of("indifferent", "indifferent-main"),
                    FabricLoader.getInstance().getModContainer("indifferent").orElseThrow(),
                    IndifferentConfig.CONFIG.isChallengeEnabled? PackActivationType.DEFAULT_ENABLED : PackActivationType.NORMAL
            );
            isPackRegistered = true;
        }

        // theres an issue if the mod is disabled on startup, sometimes the resource pack is enabled. checking for this:
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            if (!isPackRegistered) {
                ResourceLoader.registerBuiltinPack(
                        Identifier.of("indifferent", "indifferent-main"),
                        FabricLoader.getInstance().getModContainer("indifferent").orElseThrow(),
                        PackActivationType.NORMAL
                );
                isPackRegistered = true;
            }
        });

        registerBlockColors();

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!type.isAdvanced() || !IndifferentConfig.CONFIG.isChallengeEnabled) {
                return;
            }
            for (int i = 0; i < lines.size(); i++) {
                Text line = lines.get(i);
                if (line.getString().startsWith(Registries.ITEM.getId(stack.getItem()).toString())) {
                    lines.set(i, Text.literal("XXXXX").formatted(Formatting.GRAY));
                }
            }
        });
    }

    public static void applyChallengeTextures(boolean enabled) {
        ResourcePackManager rpm = MinecraftClient.getInstance().getResourcePackManager();

        if (enabled) {
            rpm.enable("indifferent:indifferent-main");
        } else {
            rpm.disable("indifferent:indifferent-main");
        }
        MinecraftClient.getInstance().reloadResources();
    }

    // for sodium compatibility
    static final Block[] colorMapBlocks = {
            Blocks.SPRUCE_LEAVES,
            Blocks.BIRCH_LEAVES,
            Blocks.LILY_PAD,
            Blocks.PUMPKIN_STEM,
            Blocks.MELON_STEM,
            Blocks.ATTACHED_MELON_STEM,
            Blocks.ATTACHED_PUMPKIN_STEM
    };
    private static void registerBlockColors() {

        for (Block block : colorMapBlocks) {
            ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> {
                if (!IndifferentConfig.CONFIG.isChallengeEnabled) {
                    if (block == Blocks.BIRCH_LEAVES) {
                        return -8345771;
                    } else if (block == Blocks.SPRUCE_LEAVES) {
                        return -10380959;
                    } else if (block == Blocks.LILY_PAD) {
                        return world != null && pos != null ? -14647248 : -9321636;
                    } else if (block == Blocks.PUMPKIN_STEM || block == Blocks.MELON_STEM) {
                        int i = state.get(StemBlock.AGE);
                        return ColorHelper.getArgb(i * 32, 255 - i * 8, i * 4);
                    } else if (block == Blocks.ATTACHED_MELON_STEM || block == Blocks.ATTACHED_PUMPKIN_STEM) {
                        return -2046180;
                    }
                }
                return IndifferentConfig.CONFIG.blankColor;
            }, block);
        }
    }
}
