package me.sescenti.indifferent.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class IndifferentConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("indifferent.json");

    public boolean isChallengeEnabled = true;
    public int blankColor = 0xC0C0C0;

    public static IndifferentConfig CONFIG;
    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                CONFIG = new Gson().fromJson(Files.readString(CONFIG_PATH), IndifferentConfig.class);
            } else {
                CONFIG = new IndifferentConfig();
            }
        } catch (Exception e) {
            CONFIG = new IndifferentConfig();
        }
    }

    public static void save() {
        try {
            Files.writeString(CONFIG_PATH, new GsonBuilder().setPrettyPrinting().create().toJson(CONFIG));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}