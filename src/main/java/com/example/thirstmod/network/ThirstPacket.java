package com.example.thirstmod.network;

import com.example.thirstmod.ClientThirstData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер -> клиент: текущее значение жажды. */
public class ThirstPacket {
    private final int thirst;

    public ThirstPacket(int thirst) {
        this.thirst = thirst;
    }

    public static void encode(ThirstPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.thirst);
    }

    public static ThirstPacket decode(FriendlyByteBuf buf) {
        return new ThirstPacket(buf.readInt());
    }

    public static void handle(ThirstPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientThirstData.thirst = msg.thirst);
        ctx.get().setPacketHandled(true);
    }
}
