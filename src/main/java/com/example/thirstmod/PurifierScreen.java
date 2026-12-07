package com.example.thirstmod;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Экран меню очистителя воды. */
public class PurifierScreen extends AbstractContainerScreen<PurifierMenu> {
    private static final ResourceLocation BG = new ResourceLocation(ThirstMod.MODID, "textures/gui/purifier.png");

    public PurifierScreen(PurifierMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        if ((mx >= leftPos + 74 && mx < leftPos + 96 && my >= topPos + 43 && my < topPos + 58)
                || (mx >= leftPos + 49 && mx < leftPos + 58 && my >= topPos + 46 && my < topPos + 55)) {
            g.renderTooltip(font, Component.translatable("gui.thirstmod.progress", menu.getProgress()), mx, my);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        g.blit(BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int w = 22 * menu.getProgress() / 100;
        if (w > 0) g.blit(BG, leftPos + 74, topPos + 43, 176, 0, w, 15);
        // капля между входом и фильтром заполняется синим снизу вверх
        int h = (int) Math.ceil(9 * menu.getProgress() / 100.0D);
        if (h > 0) g.blit(BG, leftPos + 49, topPos + 46 + 9 - h, 176, 30 + 9 - h, 9, h);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 8, 6, 0x404040, false);
        g.drawString(font, Component.translatable("container.inventory"), 8, 72, 0x404040, false);
    }
}
