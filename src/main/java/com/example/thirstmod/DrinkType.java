package com.example.thirstmod;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.TranslationTextComponent;

/** Все напитки мода. */
public enum DrinkType {
    // вода: чем выше thirst, тем лучше очищена
    DIRTY_WATER("dirty_water", 0x7B8A52, 4, 0, false),
    POOR_WATER("poor_water", 0x5FA8A0, 7, 0, false),
    CLEAN_WATER("clean_water", 0x66E0FF, 10, 0, false),
    // котёл
    HERBAL_TEA("herbal_tea", 0xB59A3C, 8, 1, false),
    APPLE_COMPOTE("apple_compote", 0xD98E32, 8, 2, false),
    BERRY_MORS("berry_mors", 0xB4254B, 8, 2, false),
    COCOA("cocoa", 0x6B3E1F, 6, 3, false),
    // соковыжималка
    APPLE_JUICE("apple_juice", 0xE3C84A, 8, 1, false),
    CARROT_JUICE("carrot_juice", 0xE8821E, 7, 2, false),
    MELON_JUICE("melon_juice", 0xE0524B, 8, 1, false),
    BEETROOT_JUICE("beetroot_juice", 0x8E1B3B, 7, 2, false),
    BERRY_JUICE("berry_juice", 0xC0304E, 8, 1, false),
    // бочка
    KVASS("kvass", 0xA3641B, 9, 1, false),
    BEER("beer", 0xE8A81C, 4, 1, true),
    CIDER("cider", 0xD9B33F, 5, 1, true),
    WINE("wine", 0x7A1F3D, 3, 1, true),
    MEAD("mead", 0xE6B84A, 4, 2, true),
    VODKA("vodka", 0xE8F4F8, 1, 0, true),
    RUM("rum", 0x8A4B1F, 2, 0, true),
    MOONSHINE("moonshine", 0xDDE8E0, 1, 0, true);

    public final String id;
    public final int color;
    public final int thirst;
    public final int food;
    public final boolean alcohol;

    DrinkType(String id, int color, int thirst, int food, boolean alcohol) {
        this.id = id;
        this.color = color;
        this.thirst = thirst;
        this.food = food;
        this.alcohol = alcohol;
    }

    public String translationKey() {
        return "drink.thirstmod." + id;
    }

    public boolean isWater() {
        return this == DIRTY_WATER || this == POOR_WATER || this == CLEAN_WATER;
    }

    /** Смешивание вод разного качества даёт худшую. */
    public static DrinkType mixWater(DrinkType a, DrinkType b) {
        return a.thirst <= b.thirst ? a : b;
    }

    public static DrinkType byId(String id) {
        for (DrinkType d : values()) {
            if (d.id.equals(id)) return d;
        }
        return null;
    }

    private static void fx(ServerPlayerEntity p, Effect e, int ticks, int amp) {
        p.addEffect(new EffectInstance(e, ticks, amp));
    }

    /** Отравление: сильный яд + эффект "Жажда", который сам снимает здоровье. */
    public static void rollPoison(ServerPlayerEntity p, double chance) {
        if (chance > 0.0D && p.getRandom().nextDouble() < chance) {
            fx(p, Effects.POISON, 200, 1);
            fx(p, ModEffects.THIRST.get(), 900, 0);
            p.displayClientMessage(new TranslationTextComponent("message.thirstmod.poisoned"), true);
        }
    }

    /** Для обычной воды (бутылка, водоём). */
    public static void rollDirtyWater(ServerPlayerEntity p) {
        rollPoison(p, ThirstConfig.DIRTY_WATER_POISON_CHANCE.get());
    }

    /** Сколько единиц опьянения даёт порция. */
    public int alcoholPower() {
        switch (this) {
            case BEER:
            case CIDER:
                return 2;
            case WINE:
            case MEAD:
                return 3;
            case RUM:
                return 4;
            case VODKA:
                return 5;
            case MOONSHINE:
                return 6;
            default:
                return 0;
        }
    }

    public void applyTo(ServerPlayerEntity p) {
        ThirstData.add(p, thirst);
        if (food > 0) p.getFoodData().eat(food, 0.3F);
        if (alcohol) Intoxication.add(p, alcoholPower());
        switch (this) {
            case DIRTY_WATER:
                rollPoison(p, ThirstConfig.DIRTY_WATER_POISON_CHANCE.get());
                break;
            case POOR_WATER:
                rollPoison(p, ThirstConfig.POOR_WATER_POISON_CHANCE.get());
                break;
            case HERBAL_TEA:
                fx(p, Effects.REGENERATION, 100, 0);
                break;
            case COCOA:
                fx(p, Effects.MOVEMENT_SPEED, 300, 0);
                break;
            case CARROT_JUICE:
                fx(p, Effects.NIGHT_VISION, 600, 0);
                break;
            case BEETROOT_JUICE:
                fx(p, Effects.ABSORPTION, 600, 0);
                break;
            case BEER:
            case CIDER:
                fx(p, Effects.CONFUSION, 160, 0);
                break;
            case WINE:
                fx(p, Effects.CONFUSION, 240, 0);
                fx(p, Effects.DAMAGE_RESISTANCE, 400, 0);
                fx(p, ModEffects.THIRST.get(), 400, 0);
                break;
            case MEAD:
                fx(p, Effects.CONFUSION, 200, 0);
                fx(p, Effects.REGENERATION, 100, 0);
                break;
            case VODKA:
                fx(p, Effects.CONFUSION, 300, 0);
                fx(p, Effects.DAMAGE_RESISTANCE, 600, 0);
                fx(p, Effects.MOVEMENT_SLOWDOWN, 100, 0);
                fx(p, ModEffects.THIRST.get(), 600, 0);
                break;
            case RUM:
                fx(p, Effects.CONFUSION, 200, 0);
                fx(p, Effects.DAMAGE_BOOST, 300, 0);
                fx(p, ModEffects.THIRST.get(), 300, 0);
                break;
            case MOONSHINE:
                fx(p, Effects.CONFUSION, 360, 0);
                fx(p, Effects.DAMAGE_RESISTANCE, 600, 1);
                fx(p, Effects.MOVEMENT_SLOWDOWN, 200, 0);
                fx(p, ModEffects.THIRST.get(), 800, 0);
                break;
            default:
                break;
        }
    }
}
