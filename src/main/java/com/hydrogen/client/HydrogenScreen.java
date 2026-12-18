package com.hydrogen.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public final class HydrogenScreen extends Screen {
    private enum Page { MODULES, HUD }
    private Page page = Page.MODULES;
    private boolean draggingHud;
    private int dragOffsetX, dragOffsetY;
    private final List<String> moduleNames = new ArrayList<>();

    public HydrogenScreen() { super(Component.literal("Hydrogen Client")); }
    @Override protected void init() {
        moduleNames.clear();
        moduleNames.addAll(HydrogenClient.MODULES.keySet());
        HydrogenClient.hudEditing = page == Page.HUD;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderTransparentBackground(g);
        int pw = Math.min(520, width - 24), ph = Math.min(330, height - 24);
        int left = (width - pw) / 2, top = (height - ph) / 2;
        g.fill(left, top, left + pw, top + ph, 0xF20A0E14);
        g.fill(left, top, left + pw, top + 3, 0xFF36C5F0);
        g.fill(left, top + 3, left + 112, top + ph, 0xFF101923);
        g.drawString(font, "HYDROGEN", left + 14, top + 16, 0xFF40C9F4, false);
        g.drawString(font, "CLIENT / 1.21.11", left + 14, top + 29, 0xFF8DA4B5, false);
        tab(g, left + 10, top + 55, "MODULES", page == Page.MODULES);
        tab(g, left + 10, top + 82, "EDIT HUD", page == Page.HUD);
        g.drawString(font, page == Page.MODULES ? "PVP MODULES" : "HUD EDITOR", left + 130, top + 18, 0xFFFFFFFF, false);
        g.drawString(font, "RIGHT SHIFT  •  CLOSE", left + 130, top + 31, 0xFF78909F, false);
        if (page == Page.MODULES) drawModules(g, left, top, pw);
        else drawHudEditor(g, left, top, pw);
        g.drawString(font, "HYDROGEN CLIENT  |  FABRIC", left + 130, top + ph - 16, 0xFF597181, false);
    }

    private void tab(GuiGraphics g, int x, int y, String label, boolean selected) {
        g.fill(x, y - 4, x + 92, y + 17, selected ? 0xFF193849 : 0xFF101923);
        if (selected) g.fill(x, y - 4, x + 2, y + 17, 0xFF36C5F0);
        g.drawString(font, label, x + 9, y + 3, selected ? 0xFF52D4FF : 0xFFB2C1CC, false);
    }

    private void drawModules(GuiGraphics g, int left, int top, int pw) {
        int sx = left + 130, sy = top + 54, cw = (pw - 154) / 2;
        for (int i = 0; i < moduleNames.size(); i++) {
            String name = moduleNames.get(i);
            int x = sx + (i % 2) * (cw + 8), y = sy + (i / 2) * 31;
            boolean on = HydrogenClient.enabled(name);
            g.fill(x, y, x + cw, y + 25, on ? 0xFF173747 : 0xFF151D26);
            g.fill(x, y, x + 2, y + 25, on ? 0xFF36C5F0 : 0xFF34414B);
            g.drawString(font, name, x + 9, y + 8, 0xFFEAF2F7, false);
            g.drawString(font, on ? "ON" : "OFF", x + cw - 28, y + 8, on ? 0xFF51D5FF : 0xFF7B8994, false);
        }
    }

    private void drawHudEditor(GuiGraphics g, int left, int top, int pw) {
        g.drawString(font, "Drag the HUD preview to reposition it.", left + 130, top + 52, 0xFFB4C3CE, false);
        int px = left + 145, py = top + 105;
        g.fill(px - 12, py - 16, left + pw - 16, top + 245, 0xFF111B25);
        g.drawString(font, "GAME PREVIEW", px, py - 10, 0xFF668292, false);
        List<String> sample = List.of("FPS  144", "PING  32 ms", "XYZ  120  64  -230", "W  ■", "□  ■  □");
        HydrogenHud.draw(g, Minecraft.getInstance(), sample, px + HydrogenClient.hudX / 3, py + HydrogenClient.hudY / 3, HydrogenClient.hudScale);
        button(g, left + 132, top + 265, "SIZE  -");
        button(g, left + 218, top + 265, "SIZE  +");
        g.drawString(font, HydrogenClient.hudScale + "%", left + 312, top + 273, 0xFF52D4FF, false);
        g.drawString(font, "X " + HydrogenClient.hudX + "  Y " + HydrogenClient.hudY, left + 365, top + 273, 0xFFB4C3CE, false);
    }
    private void button(GuiGraphics g, int x, int y, String text) {
        g.fill(x, y, x + 78, y + 22, 0xFF1B2834);
        g.drawCenteredString(font, text, x + 39, y + 7, 0xFFEAF2F7);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        int pw = Math.min(520, width - 24), ph = Math.min(330, height - 24);
        int left = (width - pw) / 2, top = (height - ph) / 2;
        if (button == 0 && mx >= left + 10 && mx <= left + 102) {
            if (my >= top + 51 && my <= top + 76) { page = Page.MODULES; HydrogenClient.hudEditing = false; return true; }
            if (my >= top + 78 && my <= top + 103) { page = Page.HUD; HydrogenClient.hudEditing = true; return true; }
        }
        if (button == 0 && page == Page.MODULES) {
            int sx = left + 130, sy = top + 54, cw = (pw - 154) / 2;
            for (int i = 0; i < moduleNames.size(); i++) {
                int x = sx + (i % 2) * (cw + 8), y = sy + (i / 2) * 31;
                if (mx >= x && mx <= x + cw && my >= y && my <= y + 25) { HydrogenClient.toggle(moduleNames.get(i)); return true; }
            }
        }
        if (button == 0 && page == Page.HUD) {
            int px = left + 145, py = top + 105;
            if (mx >= px - 12 && mx <= left + pw - 16 && my >= py - 16 && my <= top + 245) {
                draggingHud = true; dragOffsetX = (int) mx - HydrogenClient.hudX / 3; dragOffsetY = (int) my - HydrogenClient.hudY / 3; return true;
            }
            if (my >= top + 265 && my <= top + 290) {
                if (mx >= left + 132 && mx <= left + 210) HydrogenClient.hudScale = Math.max(60, HydrogenClient.hudScale - 10);
                if (mx >= left + 218 && mx <= left + 296) HydrogenClient.hudScale = Math.min(160, HydrogenClient.hudScale + 10);
                HydrogenConfig.save(); return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        double mx = event.x(), my = event.y();
        if (draggingHud && page == Page.HUD) {
            HydrogenClient.hudX = Math.max(0, ((int) mx - dragOffsetX) * 3);
            HydrogenClient.hudY = Math.max(0, ((int) my - dragOffsetY) * 3);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingHud) { draggingHud = false; HydrogenConfig.save(); return true; }
        return super.mouseReleased(event);
    }
    @Override public void onClose() { HydrogenClient.hudEditing = false; HydrogenConfig.save(); super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
