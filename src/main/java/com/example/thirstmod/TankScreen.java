package com.example.thirstmod;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Меню котла, бочки и соковыжималки: сверху сахар, вода и ингредиент,
 * две стрелки сходятся к слоту, откуда набирают готовый напиток; справа шкала жидкости.
 */
public class TankScreen extends ContainerScreen<TankContainer> {
    private static final ResourceLocation BG = new ResourceLocation(ThirstMod.MODID, "textures/gui/tank_barrel.png");

    private static final int GAUGE_X = 139, GAUGE_Y = 17, GAUGE_W = 16, GAUGE_H = 52;

    public TankScreen(TankContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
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
                if (idx == 0) key = "gui.thirstmod.water";
                else if (idx == 1) key = "gui.thirstmod.take";
                else if (idx == 2) key = "gui.thirstmod.ingredient";
                else key = menu.mode == 2 ? "gui.thirstmod.sugar" : "gui.thirstmod.sugar_optional";
                renderTooltip(ms, new TranslationTextComponent(key), mx, my);
            }
        }

        if (in(mx, my, GAUGE_X, GAUGE_Y, GAUGE_W, GAUGE_H)) {
            DrinkType d = menu.getDrink();
            ITextComponent t = d == null || menu.getUnits() <= 0
                    ? new TranslationTextComponent("message.thirstmod.tank_empty")
                    : new TranslationTextComponent("message.thirstmod.tank", new TranslationTextComponent(d.translationKey()),
                    menu.getUnits(), menu.getCapacity());
            renderTooltip(ms, t, mx, my);
        } else if (in(mx, my, 58, 37, 60, 16)) {
            renderTooltip(ms, new TranslationTextComponent("gui.thirstmod.progress", menu.getProgress()), mx, my);
        } else if (menu.mode == 1 && in(mx, my, 104, 56, 14, 14)) {
            renderTooltip(ms, new TranslationTextComponent(menu.isHeated() ? "gui.thirstmod.heat_on" : "gui.thirstmod.heat_off"), mx, my);
        }
    }

    @Override
    protected void renderBg(MatrixStack ms, float pt, int mx, int my) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        minecraft.getTextureManager().bind(BG);
        blit(ms, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // жидкость в шкале
        DrinkType d = menu.getDrink();
        int units = menu.getUnits();
        int cap = Math.max(1, menu.getCapacity());
        int x1 = leftPos + GAUGE_X;
        int x2 = x1 + GAUGE_W;
        int y2 = topPos + GAUGE_Y + GAUGE_H;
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
        minecraft.getTextureManager().bind(BG);
        // две стрелки заполняются сверху вниз
        int h = (int) Math.ceil(16 * menu.getProgress() / 100.0D);
        if (h > 0) blit(ms, leftPos + 58, topPos + 37, 176, 0, 60, h);
        // индикатор огня у котла
        if (menu.mode == 1) {
            blit(ms, leftPos + 104, topPos + 56, menu.isHeated() ? 176 : 192, 16, 14, 14);
        }
    }

    @Override
    protected void renderLabels(MatrixStack ms, int mx, int my) {
        font.draw(ms, title, 8.0F, 6.0F, 0x404040);
        font.draw(ms, new TranslationTextComponent("container.inventory"), 8.0F, 72.0F, 0x404040);
    }
}
