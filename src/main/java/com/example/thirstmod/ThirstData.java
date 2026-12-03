package com.example.thirstmod;

import com.example.thirstmod.network.PacketHandler;
import com.example.thirstmod.network.ThirstPacket;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.MathHelper;

/** Хранение жажды в persistent NBT игрока (сохраняется вместе с игроком). */
public final class ThirstData {
    public static final int MAX = 20;

    private static final String K_THIRST = "thirstmod_thirst";
    private static final String K_EXH = "thirstmod_exhaustion";
    private static final String K_DMG = "thirstmod_damage_timer";
    private static final String K_DRINK = "thirstmod_last_drink";

    private ThirstData() {}

    public static int get(PlayerEntity p) {
        CompoundNBT d = p.getPersistentData();
        return d.contains(K_THIRST) ? d.getInt(K_THIRST) : MAX;
    }

    public static void set(ServerPlayerEntity p, int value) {
        int old = get(p);
        int nv = MathHelper.clamp(value, 0, MAX);
        p.getPersistentData().putInt(K_THIRST, nv);
        if (nv != old) sync(p);
    }

    public static void add(ServerPlayerEntity p, int amount) {
        set(p, get(p) + amount);
    }

    public static float getExhaustion(PlayerEntity p) {
        return p.getPersistentData().getFloat(K_EXH);
    }

    public static void setExhaustion(PlayerEntity p, float v) {
        p.getPersistentData().putFloat(K_EXH, v);
    }

    public static void addExhaustion(PlayerEntity p, float v) {
        setExhaustion(p, getExhaustion(p) + v);
    }

    public static int getDamageTimer(PlayerEntity p) {
        return p.getPersistentData().getInt(K_DMG);
    }

    public static void setDamageTimer(PlayerEntity p, int v) {
        p.getPersistentData().putInt(K_DMG, v);
    }

    public static long getLastDrink(PlayerEntity p) {
        return p.getPersistentData().getLong(K_DRINK);
    }

    public static void setLastDrink(PlayerEntity p, long t) {
        p.getPersistentData().putLong(K_DRINK, t);
    }

    public static void reset(ServerPlayerEntity p) {
        setExhaustion(p, 0F);
        setDamageTimer(p, 0);
        Intoxication.set(p, 0);
        p.getPersistentData().putInt(K_THIRST, MAX);
        sync(p);
    }

    public static void sync(ServerPlayerEntity p) {
        PacketHandler.sendToPlayer(p, new ThirstPacket(get(p)));
    }
}
