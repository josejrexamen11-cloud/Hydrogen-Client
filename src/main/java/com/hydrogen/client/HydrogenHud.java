package com.hydrogen.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class HydrogenHud {
    private HydrogenHud() {}

    public static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;
        List<String> lines = new ArrayList<>();
        if (HydrogenClient.MODULES.getOrDefault("FPS", false)) lines.add("FPS: " + mc.getFps());
        if (HydrogenClient.MODULES.getOrDefault("Ping", false) && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) lines.add("PING: " + info.getLatency() + "ms");
        }
        if (HydrogenClient.MODULES.getOrDefault("Coordinates", false)) lines.add(String.format("XYZ: %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ()));
        if (HydrogenClient.MODULES.getOrDefault("Keystrokes", false)) lines.add("W  A  S  D  " + (mc.options.keyJump.isDown() ? "SPACE" : ""));
        if (HydrogenClient.MODULES.getOrDefault("Armor HUD", false)) lines.add("ARMOR: " + player.getArmorValue());
        if (HydrogenClient.MODULES.getOrDefault("Potion HUD", false)) lines.add("EFFECTS: " + player.getActiveEffects().size());
        if (lines.isEmpty()) return;
        int x = HydrogenClient.hudX, y = HydrogenClient.hudY;
        graphics.fill(x - 4, y - 4, x + 150, y + lines.size() * 12 + 3, 0x990B1018);
        graphics.fill(x - 4, y - 4, x - 2, y + lines.size() * 12 + 3, 0xFF36C5F0);
        for (int i = 0; i < lines.size(); i++) graphics.drawString(mc.font, lines.get(i), x + 2, y + i * 12, 0xFFFFFFFF, true);
    }
}
