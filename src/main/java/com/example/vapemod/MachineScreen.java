package com.example.vapemod;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/** Основа экранов машин: фон в ванильном стиле, подсказки пустых слотов. */
public abstract class MachineScreen<T extends Container> extends ContainerScreen<T> {
    private final ResourceLocation bg;

    protected MachineScreen(T menu, PlayerInventory inv, ITextComponent title, String bgName) {
        super(menu, inv, title);
        this.bg = new ResourceLocation(VapeMod.MODID, "textures/gui/" + bgName + ".png");
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    /** Ключ перевода подсказки для слота машины или null. */
    protected abstract String hintKey(int slotIndex);

    protected boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= leftPos + x && mx < leftPos + x + w && my >= topPos + y && my < topPos + y + h;
    }

    protected void drawExtra(MatrixStack ms, int mx, int my) {}

    protected void tooltipExtra(MatrixStack ms, int mx, int my) {}

    protected void bindBg() {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        minecraft.getTextureManager().bind(bg);
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float pt) {
        renderBackground(ms);
        super.render(ms, mx, my, pt);
        renderTooltip(ms, mx, my);
        if (hoveredSlot != null && !hoveredSlot.hasItem()) {
            int idx = menu.slots.indexOf(hoveredSlot);
            String key = idx >= 0 ? hintKey(idx) : null;
            if (key != null) renderTooltip(ms, new TranslationTextComponent(key), mx, my);
        }
        tooltipExtra(ms, mx, my);
    }

    @Override
    protected void renderBg(MatrixStack ms, float pt, int mx, int my) {
        bindBg();
        blit(ms, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        drawExtra(ms, mx, my);
    }

    @Override
    protected void renderLabels(MatrixStack ms, int mx, int my) {
        font.draw(ms, title, 8.0F, 6.0F, 0x404040);
        font.draw(ms, new TranslationTextComponent("container.inventory"), 8.0F, 72.0F, 0x404040);
    }
}
