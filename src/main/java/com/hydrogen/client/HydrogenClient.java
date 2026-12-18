package com.hydrogen.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

public final class HydrogenClient implements ClientModInitializer {
    public static final String MOD_ID = "hydrogen";
    public static final Map<String, Boolean> MODULES = new LinkedHashMap<>();
    public static int hudX = 10, hudY = 10, hudScale = 100;
    public static boolean hudEditing = false;
    private static KeyMapping menuKey, zoomKey;
    private static double savedGamma = 1.0;
    private static boolean gammaCaptured;
    private static int clickCount, cps;
    private static long cpsWindow;
    private static boolean leftMouseWasDown;
    public static void recordClick() { clickCount++; }
    public static int getCps() { return cps; }

    @Override
    public void onInitializeClient() {
        MODULES.put("FPS", true);
        MODULES.put("CPS", true);
        MODULES.put("Ping", true);
        MODULES.put("Keystrokes", true);
        MODULES.put("Armor HUD", true);
        MODULES.put("Potion HUD", true);
        MODULES.put("Coordinates", true);
        MODULES.put("ToggleSprint", false);
        MODULES.put("ToggleSneak", false);
        MODULES.put("Zoom", false);
        MODULES.put("Fullbright", false);
        MODULES.put("Totem Counter", true);

        HydrogenConfig.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hydrogen.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hydrogen.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen instanceof HydrogenScreen) {
                    hudEditing = false;
                    client.setScreen(null);
                } else {
                    hudEditing = false;
                    client.setScreen(new HydrogenScreen());
                }
            }
            long windowHandle = client.getWindow().handle();
            boolean leftMouseDown = GLFW.glfwGetMouseButton(windowHandle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (leftMouseDown && !leftMouseWasDown) recordClick();
            leftMouseWasDown = leftMouseDown;

            long now = System.currentTimeMillis();
            if (now - cpsWindow >= 1000) {
                cps = clickCount;
                clickCount = 0;
                cpsWindow = now;
            }
            Player player = client.player;
            if (player != null) {
                if (enabled("ToggleSprint") && player.isSprinting() == false && player.getFoodData().getFoodLevel() > 6) player.setSprinting(true);
                if (enabled("ToggleSneak")) player.setShiftKeyDown(true);
                if (enabled("Fullbright")) {
                    if (!gammaCaptured) {
                        savedGamma = client.options.gamma().get();
                        gammaCaptured = true;
                    }
                    client.options.gamma().set(16.0);
                } else if (gammaCaptured) {
                    client.options.gamma().set(savedGamma);
                    gammaCaptured = false;
                }
            } else if (gammaCaptured) {
                client.options.gamma().set(savedGamma);
                gammaCaptured = false;
            }

            boolean zoom = zoomKey.isDown() && enabled("Zoom");
            if (zoom) client.options.fov().set(30);
            else if (client.options.fov().get() == 30) client.options.fov().set(70);
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "client_hud"), HydrogenHud::render);
    }

    public static boolean enabled(String name) { return MODULES.getOrDefault(name, false); }
    public static void toggle(String name) {
        MODULES.computeIfPresent(name, (key, value) -> !value);
        HydrogenConfig.save();
    }
}
