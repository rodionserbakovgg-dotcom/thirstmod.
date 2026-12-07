package com.example.thirstmod;

import com.example.thirstmod.network.PacketHandler;
import com.example.thirstmod.network.ThirstPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Хранение жажды в persistent NBT игрока (сохраняется вместе с игроком). */
public final class ThirstData {
    public static final int MAX = 20;

    private static final String K_THIRST = "thirstmod_thirst";
    private static final String K_EXH = "thirstmod_exhaustion";
    private static final String K_DMG = "thirstmod_damage_timer";
    private static final String K_DRINK = "thirstmod_last_drink";

    private ThirstData() {}

    public static int get(Player p) {
        CompoundTag d = p.getPersistentData();
        return d.contains(K_THIRST) ? d.getInt(K_THIRST) : MAX;
    }

    public static void set(ServerPlayer p, int value) {
        int old = get(p);
        int nv = Mth.clamp(value, 0, MAX);
        p.getPersistentData().putInt(K_THIRST, nv);
        if (nv != old) sync(p);
    }

    public static void add(ServerPlayer p, int amount) {
        set(p, get(p) + amount);
    }

    public static float getExhaustion(Player p) {
        return p.getPersistentData().getFloat(K_EXH);
    }

    public static void setExhaustion(Player p, float v) {
        p.getPersistentData().putFloat(K_EXH, v);
    }

    public static void addExhaustion(Player p, float v) {
        setExhaustion(p, getExhaustion(p) + v);
    }

    public static int getDamageTimer(Player p) {
        return p.getPersistentData().getInt(K_DMG);
    }

    public static void setDamageTimer(Player p, int v) {
        p.getPersistentData().putInt(K_DMG, v);
    }

    public static long getLastDrink(Player p) {
        return p.getPersistentData().getLong(K_DRINK);
    }

    public static void setLastDrink(Player p, long t) {
        p.getPersistentData().putLong(K_DRINK, t);
    }

    public static void reset(ServerPlayer p) {
        setExhaustion(p, 0F);
        setDamageTimer(p, 0);
        Intoxication.set(p, 0);
        p.getPersistentData().putInt(K_THIRST, MAX);
        sync(p);
    }

    public static void sync(ServerPlayer p) {
        PacketHandler.sendToPlayer(p, new ThirstPacket(get(p)));
    }
}
