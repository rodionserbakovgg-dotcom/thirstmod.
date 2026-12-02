package com.example.thirstmod;

import com.example.thirstmod.network.DrinkPacket;
import com.example.thirstmod.network.PacketHandler;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Только клиент: шкала жажды (капли с контуром и бликом) и клик по воде. */
public class ClientEvents {
    private static final ResourceLocation ICONS = new ResourceLocation(ThirstMod.MODID, "textures/gui/thirst_icons.png");

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.FOOD) return;

        Minecraft mc = Minecraft.getInstance();
        PlayerEntity player = mc.player;
        if (player == null || mc.level == null || player.isCreative() || player.isSpectator()) return;

        int thirst = ClientThirstData.thirst;
        MatrixStack ms = event.getMatrixStack();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();

        int top = height - ForgeIngameGui.right_height;
        ForgeIngameGui.right_height += 10; // сдвигаем пузырьки воздуха выше

        mc.getTextureManager().bind(ICONS);
        RenderSystem.enableBlend();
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
            mc.gui.blit(ms, x, y, u, 0, 9, 9);
        }
        RenderSystem.disableBlend();
        mc.getTextureManager().bind(AbstractGui.GUI_ICONS_LOCATION);
    }

    /** ПКМ пустой рукой по воздуху (например, по воде без дна рядом) - просим сервер проверить воду. */
    @SubscribeEvent
    public void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        if (event.getHand() == Hand.MAIN_HAND && event.getPlayer().getOffhandItem().isEmpty()) {
            PacketHandler.INSTANCE.sendToServer(new DrinkPacket());
        }
    }
}
