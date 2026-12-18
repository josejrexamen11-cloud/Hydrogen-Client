package com.hydrogen.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class HydrogenConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hydrogen-client.json");
    private HydrogenConfig() {}
    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("hudX")) HydrogenClient.hudX = root.get("hudX").getAsInt();
            if (root.has("hudY")) HydrogenClient.hudY = root.get("hudY").getAsInt();
            if (root.has("hudScale")) HydrogenClient.hudScale = root.get("hudScale").getAsInt();
            if (root.has("modules")) {
                JsonObject modules = root.getAsJsonObject("modules");
                for (Map.Entry<String, Boolean> entry : HydrogenClient.MODULES.entrySet())
                    if (modules.has(entry.getKey())) entry.setValue(modules.get(entry.getKey()).getAsBoolean());
            }
        } catch (Exception ignored) {}
    }
    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("hudX", HydrogenClient.hudX);
        root.addProperty("hudY", HydrogenClient.hudY);
        root.addProperty("hudScale", HydrogenClient.hudScale);
        JsonObject modules = new JsonObject();
        HydrogenClient.MODULES.forEach(modules::addProperty);
        root.add("modules", modules);
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root, writer);
            }
        } catch (Exception ignored) {}
    }
}
