package com.example.thirstmod.network;

import com.example.thirstmod.ThirstMod;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public class PacketHandler {
    private static final String PROTOCOL = "1";
    public static SimpleChannel INSTANCE;

    public static void register() {
        INSTANCE = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(ThirstMod.MODID, "main"),
                () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
        INSTANCE.registerMessage(0, ThirstPacket.class, ThirstPacket::encode, ThirstPacket::decode, ThirstPacket::handle);
        INSTANCE.registerMessage(1, DrinkPacket.class, DrinkPacket::encode, DrinkPacket::decode, DrinkPacket::handle);
    }

    public static void sendToPlayer(ServerPlayerEntity player, Object msg) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }
}
