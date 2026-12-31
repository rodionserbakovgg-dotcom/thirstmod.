package com.example.vapemod;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: зажата ли клавиша бега, пока игрок делает затяжку. */
public class ModePacket {
    private final boolean down;

    public ModePacket(boolean down) {
        this.down = down;
    }

    public static void encode(ModePacket msg, PacketBuffer buf) {
        buf.writeBoolean(msg.down);
    }

    public static ModePacket decode(PacketBuffer buf) {
        return new ModePacket(buf.readBoolean());
    }

    public static void handle(ModePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayerEntity sender = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (sender != null) ModeState.set(sender.getUUID(), msg.down);
        });
        ctx.get().setPacketHandled(true);
    }
}
