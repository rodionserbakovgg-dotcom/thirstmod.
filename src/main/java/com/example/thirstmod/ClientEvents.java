package com.example.thirstmod;

import com.example.thirstmod.network.DrinkPacket;
import com.example.thirstmod.network.PacketHandler;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Только клиент: отрисовка шкалы жажды и отправка клика по воздуху. */
public class ClientEvents {

    // Пиксельная капля 7x9: {смещение по X, ширина} для каждой строки
    private static final int[][] DROP = {
            {3, 1}, {3, 1}, {2, 3}, {2, 3}, {1, 5}, {0, 7}, {0, 7}, {1, 5}, {2, 3}
    };
    private static final int COLOR_EMPTY = 0xFF1E2B3A;
    private static final int COLOR_FULL = 0xFF3FA7FF;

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

        for (int i = 0; i < 10; i++) {
            int x = width / 2 + 83 - i * 8;
            int y = top;
            if (thirst <= 4 && player.tickCount % (thirst * 3 + 1) == 0) {
                y += mc.level.random.nextInt(3) - 1; // дрожание при сильной жажде
            }
            drawDrop(ms, x, y, COLOR_EMPTY, 7);
            int value = thirst - i * 2;
            if (value >= 2) {
                drawDrop(ms, x, y, COLOR_FULL, 7);
            } else if (value == 1) {
                drawDrop(ms, x, y, COLOR_FULL, 4);
            }
        }
    }

    private static void drawDrop(MatrixStack ms, int x, int y, int color, int clipX) {
        for (int row = 0; row < DROP.length; row++) {
            int start = DROP[row][0];
            int end = Math.min(start + DROP[row][1], clipX);
            if (end > start) {
                AbstractGui.fill(ms, x + start, y + row, x + end, y + row + 1, color);
            }
        }
    }

    /** ПКМ пустой рукой по воздуху (например, по воде без дна рядом) — просим сервер проверить воду. */
    @SubscribeEvent
    public void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        if (event.getHand() == Hand.MAIN_HAND && event.getPlayer().getOffhandItem().isEmpty()) {
            PacketHandler.INSTANCE.sendToServer(new DrinkPacket());
        }
    }
}
