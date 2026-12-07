package com.example.thirstmod.network;

import com.example.thirstmod.ThirstEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: игрок кликнул пустой рукой по воздуху (возможно, по воде). */
public class DrinkPacket {
    public static void encode(DrinkPacket msg, FriendlyByteBuf buf) {}

    public static DrinkPacket decode(FriendlyByteBuf buf) {
        return new DrinkPacket();
    }

    public static void handle(DrinkPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (sender != null && sender.getMainHandItem().isEmpty() && sender.getOffhandItem().isEmpty()) {
                ThirstEvents.tryDrinkFromWater(sender);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
