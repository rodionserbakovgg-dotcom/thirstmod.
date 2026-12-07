package com.example.thirstmod;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Под названием предмета рисует подпись "Жажда:" и капли. */
public class ClientDropsTooltip implements ClientTooltipComponent {
    private static final ResourceLocation ICONS = new ResourceLocation(ThirstMod.MODID, "textures/gui/thirst_icons.png");
    private static final int STEP = 8;

    private final int thirst;

    public ClientDropsTooltip(DropsTooltip data) {
        this.thirst = data.thirst();
    }

    private static Component label() {
        return Component.translatable("tooltip.thirstmod.thirst");
    }

    @Override
    public int getHeight() {
        return 11;
    }

    @Override
    public int getWidth(Font font) {
        return font.width(label()) + 3 + ((thirst + 1) / 2) * STEP + 1;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics g) {
        g.drawString(font, label(), x, y + 1, 0xAAAAAA, true);
        int dx = x + font.width(label()) + 3;
        int full = thirst / 2;
        for (int i = 0; i < full; i++) {
            g.blit(ICONS, dx + i * STEP, y, 9, 0, 9, 9);
        }
        if (thirst % 2 == 1) {
            g.blit(ICONS, dx + full * STEP, y, 27, 0, 9, 9); // половинка: заполнена левая часть
        }
    }
}
