package me.sescenti.indifferent.client;

import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import net.minecraft.text.Text;

public class IndifferentScreenBuilder {
    public static Screen buildScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.of("Indifferent Config"));

        ConfigCategory general = builder.getOrCreateCategory(Text.of("General"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        general.addEntry(
                entryBuilder.startBooleanToggle(Text.of("Enable Challenge"), IndifferentConfig.CONFIG.isChallengeEnabled)
                        .setSaveConsumer(newValue -> {
                            IndifferentConfig.CONFIG.isChallengeEnabled = newValue;
                        })
                        .build()
        );

//      // Currently disabled as textures don't support color changing right now
//        general.addEntry(
//                entryBuilder.startColorField(Text.of("Replaced Color"), AllblankConfig.CONFIG.blankColor)
//                        .setSaveConsumer(newValue -> {
//                            AllblankConfig.CONFIG.blankColor = newValue;
//                        })
//                        .build()
//        );

        builder.setSavingRunnable(() -> {
            IndifferentClient.applyChallengeTextures(IndifferentConfig.CONFIG.isChallengeEnabled);
            IndifferentConfig.save();
        });

        return builder.build();
    }
}