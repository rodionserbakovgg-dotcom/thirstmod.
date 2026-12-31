package com.example.vapemod;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Клиент: следит за клавишей бега (Ctrl) во время затяжки и сообщает серверу. */
@Mod.EventBusSubscriber(modid = VapeMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean lastSent = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean down = false;
        if (mc.player != null && mc.player.isUsingItem() && mc.player.getUseItem().getItem() instanceof VapeItem) {
            down = mc.options.keySprint.isDown();
        }
        if (down != lastSent && VapeNetwork.CHANNEL != null && mc.getConnection() != null) {
            lastSent = down;
            VapeNetwork.CHANNEL.sendToServer(new ModePacket(down));
        }
    }
}
