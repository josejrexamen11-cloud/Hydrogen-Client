package com.hydrogen.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import java.util.List;

public final class HydrogenHud {
    private HydrogenHud() {}
    public static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || HydrogenClient.hudEditing) return;
        draw(graphics, mc, collect(mc, player), HydrogenClient.hudX, HydrogenClient.hudY, HydrogenClient.hudScale);
    }
    static List<String> collect(Minecraft mc, Player player) {
        List<String> lines = new ArrayList<>();
        if (HydrogenClient.enabled("FPS")) lines.add("FPS  " + mc.getFps());
        if (HydrogenClient.enabled("Ping") && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) lines.add("PING  " + info.getLatency() + " ms");
        }
        if (HydrogenClient.enabled("Coordinates")) lines.add(String.format("XYZ  %.1f  %.1f  %.1f", player.getX(), player.getY(), player.getZ()));
        if (HydrogenClient.enabled("Keystrokes")) {
            lines.add("W  " + (mc.options.keyUp.isDown() ? "■" : "□"));
            lines.add((mc.options.keyLeft.isDown() ? "■" : "□") + "  " + (mc.options.keyDown.isDown() ? "■" : "□") + "  " + (mc.options.keyRight.isDown() ? "■" : "□"));
            lines.add("JUMP  " + (mc.options.keyJump.isDown() ? "■" : "□"));
        }
        if (HydrogenClient.enabled("Armor HUD")) lines.add("ARMOR  " + player.getArmorValue() + "/20");
        if (HydrogenClient.enabled("Potion HUD")) lines.add("EFFECTS  " + player.getActiveEffects().size());
        if (HydrogenClient.enabled("Totem Counter")) lines.add("TOTEMS  " + player.getInventory().countItem(net.minecraft.world.item.Items.TOTEM_OF_UNDYING));
        if (HydrogenClient.enabled("CPS")) lines.add("CPS  " + HydrogenClient.getCps());
        return lines;
    }
    static void draw(GuiGraphics graphics, Minecraft mc, List<String> lines, int x, int y, int scale) {
        if (lines.isEmpty()) return;
        float factor = Math.max(0.6f, Math.min(1.6f, scale / 100.0f));
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) x, (float) y);
        graphics.pose().scale(factor, factor);
        int width = 0;
        for (String line : lines) width = Math.max(width, mc.font.width(line));
        graphics.fill(-5, -5, width + 8, lines.size() * 12 + 4, 0xD90A1019);
        graphics.fill(-5, -5, -2, lines.size() * 12 + 4, 0xFF36C5F0);
        for (int i = 0; i < lines.size(); i++) graphics.drawString(mc.font, lines.get(i), 2, i * 12, 0xFFF2F7FA, true);
        graphics.pose().popMatrix();
    }
}
