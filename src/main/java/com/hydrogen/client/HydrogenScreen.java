package com.hydrogen.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class HydrogenScreen extends Screen {
    private boolean hudEditor = false;
    private final List<Button> moduleButtons = new ArrayList<>();

    public HydrogenScreen() { super(Component.literal("Hydrogen Client")); }

    @Override
    protected void init() {
        moduleButtons.clear();
        int left = this.width / 2 - 145;
        int top = this.height / 2 - 90;
        addRenderableWidget(Button.builder(Component.literal(hudEditor ? "← MODULES" : "EDIT HUD"), b -> { hudEditor = !hudEditor; clearWidgets(); init(); }).bounds(left, top, 140, 20).build());
        addRenderableWidget(Button.builder(Component.literal("CLOSE"), b -> onClose()).bounds(left + 150, top, 140, 20).build());
        if (!hudEditor) {
            int index = 0;
            for (String name : HydrogenClient.MODULES.keySet()) {
                final String module = name;
                boolean enabled = HydrogenClient.MODULES.get(name);
                Button button = Button.builder(Component.literal((enabled ? "[ON]  " : "[OFF] ") + name), b -> {
                    HydrogenClient.toggle(module); b.setMessage(Component.literal((HydrogenClient.MODULES.get(module) ? "[ON]  " : "[OFF] ") + module));
                }).bounds(left + (index % 2) * 150, top + 30 + (index / 2) * 23, 140, 20).build();
                moduleButtons.add(button); addRenderableWidget(button); index++;
            }
        } else {
            addRenderableWidget(Button.builder(Component.literal("Move HUD left"), b -> HydrogenClient.hudX = Math.max(0, HydrogenClient.hudX - 5)).bounds(left, top + 35, 140, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Move HUD right"), b -> HydrogenClient.hudX += 5).bounds(left + 150, top + 35, 140, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Move HUD up"), b -> HydrogenClient.hudY = Math.max(0, HydrogenClient.hudY - 5)).bounds(left, top + 60, 140, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Move HUD down"), b -> HydrogenClient.hudY += 5).bounds(left + 150, top + 60, 140, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderTransparentBackground(graphics);
        int left = this.width / 2 - 155;
        int top = this.height / 2 - 105;
        graphics.fill(left, top, left + 310, top + 220, 0xF20B1018);
        graphics.fill(left, top, left + 310, top + 3, 0xFF36C5F0);
        graphics.drawCenteredString(font, "HYDROGEN CLIENT", width / 2, top + 10, 0xFFFFFFFF);
        graphics.drawCenteredString(font, hudEditor ? "HUD EDITOR  •  Adjust position" : "PVP MODULES  •  Right Shift", width / 2, top + 23, 0xFF8BA8B8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
