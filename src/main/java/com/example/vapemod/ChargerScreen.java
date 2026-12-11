package com.example.vapemod;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class ChargerScreen extends MachineScreen<ChargerContainer> {
    private static final int BAR_X = 131, BAR_Y = 18, BAR_W = 10, BAR_H = 50;

    public ChargerScreen(ChargerContainer menu, PlayerInventory inv, ITextComponent title) {
        super(menu, inv, title, "charger");
    }

    @Override
    protected String hintKey(int i) {
        if (i == 0) return "gui.vapemod.fuel";
        if (i >= 1 && i <= 3) return "gui.vapemod.charge_slot";
        return null;
    }

    @Override
    protected void drawExtra(MatrixStack ms, int mx, int my) {
        int h = BAR_H * menu.getEnergy() / menu.getMaxEnergy();
        if (h > 0) {
            int x1 = leftPos + BAR_X;
            int y2 = topPos + BAR_Y + BAR_H;
            fill(ms, x1, y2 - h, x1 + BAR_W, y2, 0xFF3FD0FF);
            fill(ms, x1, y2 - h, x1 + 2, y2, 0x60FFFFFF);
        }
    }

    @Override
    protected void tooltipExtra(MatrixStack ms, int mx, int my) {
        if (in(mx, my, BAR_X, BAR_Y, BAR_W, BAR_H)) {
            renderTooltip(ms, new TranslationTextComponent("gui.vapemod.energy", menu.getEnergy(), menu.getMaxEnergy()), mx, my);
        }
    }
}
