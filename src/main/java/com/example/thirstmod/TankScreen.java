package com.example.thirstmod;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Меню котла, бочки и соковыжималки: сверху сахар, вода и ингредиент,
 * две стрелки сходятся к слоту, откуда набирают готовый напиток; справа шкала жидкости.
 */
public class TankScreen extends AbstractContainerScreen<TankMenu> {
    private static final ResourceLocation BG = new ResourceLocation(ThirstMod.MODID, "textures/gui/tank_barrel.png");

    private static final int GAUGE_X = 139, GAUGE_Y = 17, GAUGE_W = 16, GAUGE_H = 52;

    public TankScreen(TankMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= leftPos + x && mx < leftPos + x + w && my >= topPos + y && my < topPos + y + h;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);

        // подсказка пустого слота
        if (hoveredSlot != null && !hoveredSlot.hasItem()) {
            int idx = menu.slots.indexOf(hoveredSlot);
            if (idx >= 0 && idx < menu.getTileSlots()) {
                String key;
                if (idx == 0) key = "gui.thirstmod.water";
                else if (idx == 1) key = "gui.thirstmod.take";
                else if (idx == 2) key = "gui.thirstmod.ingredient";
                else key = menu.mode == 2 ? "gui.thirstmod.sugar" : "gui.thirstmod.sugar_optional";
                g.renderTooltip(font, Component.translatable(key), mx, my);
            }
        }

        if (in(mx, my, GAUGE_X, GAUGE_Y, GAUGE_W, GAUGE_H)) {
            DrinkType d = menu.getDrink();
            Component t = d == null || menu.getUnits() <= 0
                    ? Component.translatable("message.thirstmod.tank_empty")
                    : Component.translatable("message.thirstmod.tank", Component.translatable(d.translationKey()),
                    menu.getUnits(), menu.getCapacity());
            g.renderTooltip(font, t, mx, my);
        } else if (in(mx, my, 58, 37, 60, 16)) {
            g.renderTooltip(font, Component.translatable("gui.thirstmod.progress", menu.getProgress()), mx, my);
        } else if (menu.mode == 1 && in(mx, my, 104, 56, 14, 14)) {
            g.renderTooltip(font, Component.translatable(menu.isHeated() ? "gui.thirstmod.heat_on" : "gui.thirstmod.heat_off"), mx, my);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        g.blit(BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // жидкость в шкале
        DrinkType d = menu.getDrink();
        int units = menu.getUnits();
        int cap = Math.max(1, menu.getCapacity());
        int x1 = leftPos + GAUGE_X;
        int x2 = x1 + GAUGE_W;
        int y2 = topPos + GAUGE_Y + GAUGE_H;
        if (d != null && units > 0) {
            int y1 = y2 - GAUGE_H * Math.min(units, cap) / cap;
            g.fill(x1, y1, x2, y2, 0xFF000000 | d.color);
            g.fill(x1, y1, x2, y1 + 1, 0x90FFFFFF);
            g.fill(x1 + 1, y1 + 1, x1 + 3, y2, 0x30FFFFFF);
        }
        for (int i = 1; i < cap; i++) {
            int ty = y2 - GAUGE_H * i / cap;
            g.fill(x2 - 5, ty, x2, ty + 1, 0x80000000);
        }

        // две стрелки заполняются сверху вниз
        int h = (int) Math.ceil(16 * menu.getProgress() / 100.0D);
        if (h > 0) g.blit(BG, leftPos + 58, topPos + 37, 176, 0, 60, h);
        // индикатор огня у котла
        if (menu.mode == 1) {
            g.blit(BG, leftPos + 104, topPos + 56, menu.isHeated() ? 176 : 192, 16, 14, 14);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 8, 6, 0x404040, false);
        g.drawString(font, Component.translatable("container.inventory"), 8, 72, 0x404040, false);
    }
}
