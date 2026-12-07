package com.example.thirstmod;

import net.minecraftforge.common.ForgeConfigSpec;

public class ThirstConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue DRAIN_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue WATER_BOTTLE_RESTORE;
    public static final ForgeConfigSpec.IntValue WATER_SOURCE_RESTORE;
    public static final ForgeConfigSpec.BooleanValue DAMAGE_ENABLED;
    public static final ForgeConfigSpec.DoubleValue DIRTY_WATER_POISON_CHANCE;
    public static final ForgeConfigSpec.DoubleValue POOR_WATER_POISON_CHANCE;
    public static final ForgeConfigSpec.DoubleValue THIRST_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue ALCOHOL_DEATH;
    public static final ForgeConfigSpec.IntValue JUICER_SECONDS;
    public static final ForgeConfigSpec.IntValue PURIFY_SECONDS;
    public static final ForgeConfigSpec.IntValue KETTLE_SECONDS;
    public static final ForgeConfigSpec.IntValue FERMENT_SECONDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("thirst");
        DRAIN_MULTIPLIER = b.comment("Множитель скорости жажды (1.0 = стандарт, 0 = жажда не растёт)")
                .defineInRange("drainMultiplier", 1.0D, 0.0D, 20.0D);
        WATER_BOTTLE_RESTORE = b.comment("Сколько единиц жажды (из 20) восстанавливает обычная бутылка воды")
                .defineInRange("waterBottleRestore", 6, 0, 20);
        WATER_SOURCE_RESTORE = b.comment("Сколько единиц восстанавливает один глоток из водоёма (ПКМ пустой рукой)")
                .defineInRange("waterSourceRestore", 2, 0, 20);
        DAMAGE_ENABLED = b.comment("Наносить урон при нулевой жажде")
                .define("damageEnabled", true);
        DIRTY_WATER_POISON_CHANCE = b.comment("Шанс отравления и эффекта жажды при питье необработанной воды (0.15 = 15%)")
                .defineInRange("dirtyWaterPoisonChance", 0.15D, 0.0D, 1.0D);
        POOR_WATER_POISON_CHANCE = b.comment("Шанс отравления от слабо очищенной воды (плохой фильтр)")
                .defineInRange("poorWaterPoisonChance", 0.05D, 0.0D, 1.0D);
        THIRST_DAMAGE = b.comment("Сколько здоровья отнимает полное обезвоживание за один удар (раз в 3 секунды)")
                .defineInRange("thirstDamage", 2.0D, 0.0D, 20.0D);
        ALCOHOL_DEATH = b.comment("Можно ли умереть от передозировки алкоголя")
                .define("alcoholDeath", true);
        b.pop();
        b.push("crafting");
        PURIFY_SECONDS = b.comment("Сколько секунд очиститель чистит одну порцию воды")
                .defineInRange("purifySeconds", 5, 1, 600);
        JUICER_SECONDS = b.comment("Сколько секунд делается сок в соковыжималке")
                .defineInRange("juicerSeconds", 5, 1, 3600);
        KETTLE_SECONDS = b.comment("Сколько секунд варится напиток в котле")
                .defineInRange("kettleSeconds", 15, 1, 3600);
        FERMENT_SECONDS = b.comment("Сколько секунд бродит алкоголь в бочке (водка, ром и самогон в 1.5 раза дольше)")
                .defineInRange("fermentSeconds", 60, 1, 7200);
        b.pop();
        SPEC = b.build();
    }
}
