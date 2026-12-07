package com.example.thirstmod;

import com.example.thirstmod.network.DrinkPacket;
import com.example.thirstmod.network.PacketHandler;
import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Клиентские события (шина Forge): клик по воде и капли в подсказках предметов. */
@Mod.EventBusSubscriber(modid = ThirstMod.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {

    /** ПКМ пустой рукой по воздуху (например, по воде без дна рядом) - просим сервер проверить воду. */
    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity().getOffhandItem().isEmpty()) {
            PacketHandler.INSTANCE.sendToServer(new DrinkPacket());
        }
    }

    @SubscribeEvent
    public static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        int thirst = ThirstValues.of(event.getItemStack());
        if (thirst <= 0) return;
        List<Either<FormattedText, TooltipComponent>> list = event.getTooltipElements();
        list.add(Math.min(1, list.size()), Either.right(new DropsTooltip(thirst)));
    }
}
