package com.example.thirstmod;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Шкала жажды: капли с контуром и бликом над полоской голода. */
public class ThirstOverlay implements IGuiOverlay {
    private static final ResourceLocation ICONS = new ResourceLocation(ThirstMod.MODID, "textures/gui/thirst_icons.png");

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null || mc.gameMode == null) return;
        if (player.isCreative() || player.isSpectator() || !mc.gameMode.canHurtPlayer()) return;
        if (player.getVehicle() instanceof LivingEntity) return;

        int thirst = ClientThirstData.thirst;
        int top = height - gui.rightHeight;
        gui.rightHeight += 10; // сдвигаем пузырьки воздуха выше

        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        for (int i = 0; i < 10; i++) {
            int x = width / 2 + 82 - i * 8;
            int y = top;
            if (thirst <= 4 && player.tickCount % (thirst * 3 + 1) == 0) {
                y += mc.level.random.nextInt(3) - 1; // дрожание при сильной жажде
            }
            // i = 0 - самая правая капля. Слева капли пропадают первыми,
            // а внутри капли первой пропадает её левая половина.
            int value = thirst - i * 2;
            int u = value >= 2 ? 9 : (value == 1 ? 18 : 0);
            g.blit(ICONS, x, y, u, 0, 9, 9);
        }
        RenderSystem.disableBlend();
    }
}
