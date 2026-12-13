package com.quickcommands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Config {
    public static final List<Entry> ENTRIES = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("quickcommands.json");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Entry[] data = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Entry[].class);
            if (data != null) ENTRIES.addAll(Arrays.asList(data));
        } catch (Exception e) {
            System.err.println("[QuickCommands] Не вдалося прочитати налаштування: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(ENTRIES), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[QuickCommands] Не вдалося зберегти налаштування: " + e);
        }
    }
}
