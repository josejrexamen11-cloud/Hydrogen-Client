package com.hydrogen.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

public final class HydrogenClient implements ClientModInitializer {
    public static final String MOD_ID = "hydrogen";
    public static final Map<String, Boolean> MODULES = new LinkedHashMap<>();
    public static boolean editingHud = false;
    public static int hudX = 8, hudY = 8;
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        for (String name : new String[]{"FPS", "CPS", "Ping", "Keystrokes", "Armor HUD", "Potion HUD", "Coordinates", "ToggleSprint", "ToggleSneak", "Zoom", "Fullbright"}) MODULES.put(name, false);
        MODULES.put("FPS", true);
        MODULES.put("Coordinates", true);
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.hydrogen.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen instanceof HydrogenScreen) client.setScreen(null);
                else client.setScreen(new HydrogenScreen());
            }
            if (client.player != null) {
                client.options.keySprint.setDown(MODULES.getOrDefault("ToggleSprint", false) || client.options.keySprint.isDown());
                if (MODULES.getOrDefault("Fullbright", false)) client.options.gamma().set(16.0);
            }
        });
        HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR, Identifier.fromNamespaceAndPath(MOD_ID, "client_hud"), HydrogenHud::render);
    }

    public static void toggle(String name) { MODULES.computeIfPresent(name, (key, value) -> !value); }
}
