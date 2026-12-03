package com.example.thirstmod;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextProperties;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/** Под названием предмета рисует капли: сколько жажды он восстанавливает. */
public class TooltipEvents {
    private static final ResourceLocation ICONS = new ResourceLocation(ThirstMod.MODID, "textures/gui/thirst_icons.png");
    private static final int STEP = 8;

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        int thirst = ThirstValues.of(event.getItemStack());
        if (thirst <= 0 || event.getToolTip().isEmpty()) return;
        FontRenderer font = Minecraft.getInstance().font;
        String label = I18n.get("tooltip.thirstmod.thirst");
        int drops = (thirst + 1) / 2;
        int reserved = 3 + drops * STEP + 1;
        int spaces = Math.max(1, reserved / font.width(" ") + 1);
        StringBuilder sb = new StringBuilder(label);
        for (int i = 0; i < spaces; i++) sb.append(' ');
        event.getToolTip().add(1, new StringTextComponent(sb.toString()).withStyle(TextFormatting.GRAY));
    }

    @SubscribeEvent
    public void onPostText(RenderTooltipEvent.PostText event) {
        ItemStack stack = event.getStack();
        int thirst = ThirstValues.of(stack);
        if (thirst <= 0) return;
        String label = I18n.get("tooltip.thirstmod.thirst");
        List<? extends ITextProperties> lines = event.getLines();
        for (int i = 0; i < lines.size(); i++) {
            String str = lines.get(i).getString();
            if (!str.startsWith(label) || !str.substring(label.length()).trim().isEmpty()) continue;

            Minecraft mc = Minecraft.getInstance();
            MatrixStack ms = event.getMatrixStack();
            int x = event.getX() + event.getFontRenderer().width(label) + 3;
            int y = event.getY() + (i == 0 ? 0 : 2 + i * 10);

            ms.pushPose();
            ms.translate(0.0D, 0.0D, 410.0D);
            mc.getTextureManager().bind(ICONS);
            RenderSystem.enableBlend();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int full = thirst / 2;
            for (int d = 0; d < full; d++) {
                mc.gui.blit(ms, x + d * STEP, y, 9, 0, 9, 9);
            }
            if (thirst % 2 == 1) {
                mc.gui.blit(ms, x + full * STEP, y, 27, 0, 9, 9); // половинка: заполнена левая часть
            }
            RenderSystem.disableBlend();
            ms.popPose();
            return;
        }
    }
}
