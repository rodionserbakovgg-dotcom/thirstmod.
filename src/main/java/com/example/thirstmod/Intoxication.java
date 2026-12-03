package com.example.thirstmod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.TranslationTextComponent;

/** Уровень опьянения. Слишком много алкоголя за короткое время - отравление и смерть. */
public final class Intoxication {
    public static final int WARN = 8;
    public static final int DANGER = 12;
    public static final int FATAL = 16;

    private static final String KEY = "thirstmod_alcohol";
    private static final String KEY_TICK = "thirstmod_alcohol_tick";

    private Intoxication() {}

    public static int get(PlayerEntity p) {
        return p.getPersistentData().getInt(KEY);
    }

    public static void set(PlayerEntity p, int v) {
        CompoundNBT d = p.getPersistentData();
        d.putInt(KEY, Math.max(0, v));
        if (v <= 0) d.putInt(KEY_TICK, 0);
    }

    public static void add(ServerPlayerEntity p, int amount) {
        set(p, get(p) + amount);
    }

    public static void tick(ServerPlayerEntity p) {
        int lvl = get(p);
        if (lvl <= 0) return;

        // организм постепенно выводит алкоголь: -1 раз в 30 секунд
        CompoundNBT d = p.getPersistentData();
        int t = d.getInt(KEY_TICK) + 1;
        if (t >= 600) {
            t = 0;
            lvl--;
            d.putInt(KEY, lvl);
        }
        d.putInt(KEY_TICK, t);

        if (lvl <= 0 || !ThirstConfig.ALCOHOL_DEATH.get()) return;

        if (lvl >= FATAL) {
            p.hurt(AlcoholDamageSource.INSTANCE, 1000.0F);
            set(p, 0);
        } else if (lvl >= DANGER) {
            if (p.tickCount % 40 == 0) {
                p.hurt(AlcoholDamageSource.INSTANCE, 2.0F);
                p.addEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
                p.addEffect(new EffectInstance(Effects.CONFUSION, 200, 0));
                p.displayClientMessage(new TranslationTextComponent("message.thirstmod.drunk_danger"), true);
            }
        } else if (lvl >= WARN && p.tickCount % 200 == 0) {
            p.displayClientMessage(new TranslationTextComponent("message.thirstmod.drunk"), true);
        }
    }
}
