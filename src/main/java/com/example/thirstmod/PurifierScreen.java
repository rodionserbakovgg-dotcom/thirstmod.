package com.example.thirstmod;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/** Экран меню очистителя воды. */
public class PurifierScreen extends ContainerScreen<PurifierContainer> {
    private static final ResourceLocation BG = new ResourceLocation(ThirstMod.MODID, "textures/gui/purifier.png");

    public PurifierScreen(PurifierContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float pt) {
        renderBackground(ms);
        super.render(ms, mx, my, pt);
        renderTooltip(ms, mx, my);
        if ((mx >= leftPos + 74 && mx < leftPos + 96 && my >= topPos + 43 && my < topPos + 58)
                || (mx >= leftPos + 49 && mx < leftPos + 58 && my >= topPos + 46 && my < topPos + 55)) {
            renderTooltip(ms, new TranslationTextComponent("gui.thirstmod.progress", menu.getProgress()), mx, my);
        }
    }

    @Override
    protected void renderBg(MatrixStack ms, float pt, int mx, int my) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        minecraft.getTextureManager().bind(BG);
        blit(ms, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int w = 22 * menu.getProgress() / 100;
        if (w > 0) blit(ms, leftPos + 74, topPos + 43, 176, 0, w, 15);
        // капля между входом и фильтром заполняется синим снизу вверх
        int h = (int) Math.ceil(9 * menu.getProgress() / 100.0D);
        if (h > 0) blit(ms, leftPos + 49, topPos + 46 + 9 - h, 176, 30 + 9 - h, 9, h);
    }

    private void label(MatrixStack ms, String key, int slotX, int y) {
        ITextComponent t = new TranslationTextComponent(key);
        font.draw(ms, t, slotX + 8.0F - font.width(t) / 2.0F, (float) y, 0x404040);
    }

    @Override
    protected void renderLabels(MatrixStack ms, int mx, int my) {
        font.draw(ms, title, 8.0F, 6.0F, 0x404040);
        font.draw(ms, new TranslationTextComponent("container.inventory"), 8.0F, 72.0F, 0x404040);
    }
}
