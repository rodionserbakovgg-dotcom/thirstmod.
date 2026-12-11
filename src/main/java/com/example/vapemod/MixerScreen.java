package com.example.vapemod;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class MixerScreen extends MachineScreen<MixerContainer> {
    public MixerScreen(MixerContainer menu, PlayerInventory inv, ITextComponent title) {
        super(menu, inv, title, "mixer");
    }

    @Override
    protected String hintKey(int i) {
        if (i == 0) return "gui.vapemod.ingredient";
        if (i == 1) return "gui.vapemod.empty_vial";
        if (i == 2) return "gui.vapemod.liquid_result";
        return null;
    }

    @Override
    protected void drawExtra(MatrixStack ms, int mx, int my) {
        bindBg();
        int w = 22 * menu.getProgress() / 100;
        if (w > 0) blit(ms, leftPos + 72, topPos + 38, 176, 0, w, 15);
    }

    @Override
    protected void tooltipExtra(MatrixStack ms, int mx, int my) {
        if (in(mx, my, 72, 38, 22, 15)) {
            renderTooltip(ms, new TranslationTextComponent("gui.vapemod.progress", menu.getProgress()), mx, my);
        }
    }
}
