package com.example.thirstmod;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/** Экран меню бутыли / котла / бочки / соковыжималки. */
public class TankScreen extends ContainerScreen<TankContainer> {
    private static final ResourceLocation BG_PLAIN = new ResourceLocation(ThirstMod.MODID, "textures/gui/tank_plain.png");
    private static final ResourceLocation BG_STATION = new ResourceLocation(ThirstMod.MODID, "textures/gui/tank_station.png");
    private static final ResourceLocation BG_BARREL = new ResourceLocation(ThirstMod.MODID, "textures/gui/tank_barrel.png");

    private static final int GAUGE_W = 16, GAUGE_H = 52;

    public TankScreen(TankContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    private boolean barrel() {
        return menu.mode == 2;
    }

    private int gaugeX() {
        return barrel() ? 139 : 81;
    }

    private int gaugeY() {
        return barrel() ? 17 : 15;
    }

    private ResourceLocation bg() {
        if (barrel()) return BG_BARREL;
        return menu.mode == 0 ? BG_PLAIN : BG_STATION;
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= leftPos + x && mx < leftPos + x + w && my >= topPos + y && my < topPos + y + h;
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float pt) {
        renderBackground(ms);
        super.render(ms, mx, my, pt);
        renderTooltip(ms, mx, my);

        // подсказка пустого слота
        if (hoveredSlot != null && !hoveredSlot.hasItem()) {
            int idx = menu.slots.indexOf(hoveredSlot);
            if (idx >= 0 && idx < menu.getTileSlots()) {
                String key;
                if (idx == 0) key = barrel() ? "gui.thirstmod.water" : "gui.thirstmod.pour";
                else if (idx == 1) key = barrel() ? "gui.thirstmod.take" : "gui.thirstmod.fill";
                else if (idx == 2) key = "gui.thirstmod.ingredient";
                else key = "gui.thirstmod.sugar";
                renderTooltip(ms, new TranslationTextComponent(key), mx, my);
            }
        }

        if (in(mx, my, gaugeX(), gaugeY(), GAUGE_W, GAUGE_H)) {
            DrinkType d = menu.getDrink();
            ITextComponent t = d == null || menu.getUnits() <= 0
                    ? new TranslationTextComponent("message.thirstmod.tank_empty")
                    : new TranslationTextComponent("message.thirstmod.tank", new TranslationTextComponent(d.translationKey()),
                    menu.getUnits(), menu.getCapacity());
            renderTooltip(ms, t, mx, my);
        } else if (barrel() && in(mx, my, 58, 37, 60, 16)) {
            renderTooltip(ms, new TranslationTextComponent("gui.thirstmod.progress", menu.getProgress()), mx, my);
        } else if (menu.mode != 0 && !barrel() && in(mx, my, 57, 49, 22, 15)) {
            renderTooltip(ms, new TranslationTextComponent("gui.thirstmod.progress", menu.getProgress()), mx, my);
        } else if (menu.mode == 1 && in(mx, my, 125, 49, 14, 14)) {
            renderTooltip(ms, new TranslationTextComponent(menu.isHeated() ? "gui.thirstmod.heat_on" : "gui.thirstmod.heat_off"), mx, my);
        }
    }

    @Override
    protected void renderBg(MatrixStack ms, float pt, int mx, int my) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        minecraft.getTextureManager().bind(bg());
        blit(ms, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // жидкость в шкале
        DrinkType d = menu.getDrink();
        int units = menu.getUnits();
        int cap = Math.max(1, menu.getCapacity());
        int x1 = leftPos + gaugeX();
        int x2 = x1 + GAUGE_W;
        int y2 = topPos + gaugeY() + GAUGE_H;
        if (d != null && units > 0) {
            int y1 = y2 - GAUGE_H * Math.min(units, cap) / cap;
            fill(ms, x1, y1, x2, y2, 0xFF000000 | d.color);
            fill(ms, x1, y1, x2, y1 + 1, 0x90FFFFFF);
            fill(ms, x1 + 1, y1 + 1, x1 + 3, y2, 0x30FFFFFF);
        }
        for (int i = 1; i < cap; i++) {
            int ty = y2 - GAUGE_H * i / cap;
            fill(ms, x2 - 5, ty, x2, ty + 1, 0x80000000);
        }

        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        minecraft.getTextureManager().bind(bg());
        if (barrel()) {
            // две стрелки сходятся к слоту напитка и заполняются сверху вниз
            int h = (int) Math.ceil(16 * menu.getProgress() / 100.0D);
            if (h > 0) blit(ms, leftPos + 58, topPos + 37, 176, 0, 60, h);
        } else if (menu.mode != 0) {
            int w = 22 * menu.getProgress() / 100;
            if (w > 0) blit(ms, leftPos + 57, topPos + 49, 176, 0, w, 15);
        }
        if (menu.mode == 1) {
            blit(ms, leftPos + 125, topPos + 49, menu.isHeated() ? 176 : 192, 16, 14, 14);
        }
    }

    @Override
    protected void renderLabels(MatrixStack ms, int mx, int my) {
        font.draw(ms, title, 8.0F, 6.0F, 0x404040);
        font.draw(ms, new TranslationTextComponent("container.inventory"), 8.0F, 72.0F, 0x404040);
        if (!barrel()) {
            ITextComponent pour = new TranslationTextComponent("gui.thirstmod.pour");
            ITextComponent take = new TranslationTextComponent("gui.thirstmod.fill");
            font.draw(ms, pour, 44.0F - font.width(pour) / 2.0F, 39.0F, 0x404040);
            font.draw(ms, take, 132.0F - font.width(take) / 2.0F, 39.0F, 0x404040);
        }
    }
}
