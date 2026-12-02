package com.example.thirstmod.network;

import com.example.thirstmod.ThirstEvents;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: игрок кликнул пустой рукой по воздуху (возможно, по воде). */
public class DrinkPacket {
    public static void encode(DrinkPacket msg, PacketBuffer buf) {}

    public static DrinkPacket decode(PacketBuffer buf) {
        return new DrinkPacket();
    }

    public static void handle(DrinkPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayerEntity sender = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (sender != null && sender.getMainHandItem().isEmpty() && sender.getOffhandItem().isEmpty()) {
                ThirstEvents.tryDrinkFromWater(sender);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
