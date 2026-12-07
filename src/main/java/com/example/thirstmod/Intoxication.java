package com.example.thirstmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/** Уровень опьянения. Слишком много алкоголя за короткое время - отравление и смерть. */
public final class Intoxication {
    public static final int WARN = 8;
    public static final int DANGER = 12;
    public static final int FATAL = 16;

    private static final String KEY = "thirstmod_alcohol";
    private static final String KEY_TICK = "thirstmod_alcohol_tick";

    private Intoxication() {}

    public static int get(Player p) {
        return p.getPersistentData().getInt(KEY);
    }

    public static void set(Player p, int v) {
        CompoundTag d = p.getPersistentData();
        d.putInt(KEY, Math.max(0, v));
        if (v <= 0) d.putInt(KEY_TICK, 0);
    }

    public static void add(ServerPlayer p, int amount) {
        set(p, get(p) + amount);
    }

    public static void tick(ServerPlayer p) {
        int lvl = get(p);
        if (lvl <= 0) return;

        // организм постепенно выводит алкоголь: -1 раз в 30 секунд
        CompoundTag d = p.getPersistentData();
        int t = d.getInt(KEY_TICK) + 1;
        if (t >= 600) {
            t = 0;
            lvl--;
            d.putInt(KEY, lvl);
        }
        d.putInt(KEY_TICK, t);

        if (lvl <= 0 || !ThirstConfig.ALCOHOL_DEATH.get()) return;

        if (lvl >= FATAL) {
            p.hurt(ModDamage.alcohol(p.level()), 1000.0F);
            set(p, 0);
        } else if (lvl >= DANGER) {
            if (p.tickCount % 40 == 0) {
                p.hurt(ModDamage.alcohol(p.level()), 2.0F);
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
                p.displayClientMessage(Component.translatable("message.thirstmod.drunk_danger"), true);
            }
        } else if (lvl >= WARN && p.tickCount % 200 == 0) {
            p.displayClientMessage(Component.translatable("message.thirstmod.drunk"), true);
        }
    }
}
