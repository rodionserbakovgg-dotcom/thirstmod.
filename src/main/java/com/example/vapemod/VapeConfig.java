package com.example.vapemod;

import net.minecraftforge.common.ForgeConfigSpec;

public class VapeConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue PUFF_COOLDOWN;
    public static final ForgeConfigSpec.IntValue ENERGY_PER_PUFF;
    public static final ForgeConfigSpec.DoubleValue MAX_HEAL;
    public static final ForgeConfigSpec.BooleanValue COUGH;
    public static final ForgeConfigSpec.IntValue MIXER_TICKS_PER_PUFF;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("vape");
        PUFF_COOLDOWN = b.comment("Пауза между затяжками, тики")
                .defineInRange("puffCooldown", 30, 0, 1200);
        ENERGY_PER_PUFF = b.comment("Сколько заряда тратит одна затяжка")
                .defineInRange("energyPerPuff", 5, 1, 1000);
        MAX_HEAL = b.comment("Максимум здоровья за одну затяжку (после всех множителей)")
                .defineInRange("maxHeal", 8.0D, 0.5D, 40.0D);
        COUGH = b.comment("Кашель (тошнота), если затягиваться слишком часто")
                .define("cough", true);
        MIXER_TICKS_PER_PUFF = b.comment("Сколько тиков станция тратит на одну затяжку жижи")
                .defineInRange("mixerTicksPerPuff", 10, 1, 400);
        b.pop();
        SPEC = b.build();
    }
}
