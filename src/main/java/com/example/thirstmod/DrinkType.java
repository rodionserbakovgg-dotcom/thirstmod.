package com.example.thirstmod;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.TranslationTextComponent;

/** Все напитки мода. */
public enum DrinkType {
    DIRTY_WATER("dirty_water", 0x7B8A52, 4, 0, false),
    CLEAN_WATER("clean_water", 0x6FB6FF, 10, 0, false),
    HERBAL_TEA("herbal_tea", 0xB59A3C, 8, 1, false),
    APPLE_COMPOTE("apple_compote", 0xD98E32, 8, 2, false),
    BERRY_MORS("berry_mors", 0xB4254B, 8, 2, false),
    BEER("beer", 0xE8A81C, 4, 1, true),
    CIDER("cider", 0xD9B33F, 5, 1, true),
    WINE("wine", 0x7A1F3D, 3, 1, true),
    MEAD("mead", 0xE6B84A, 4, 2, true),
    VODKA("vodka", 0xE8F4F8, 1, 0, true);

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
        return this == DIRTY_WATER || this == CLEAN_WATER;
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

    /** С шансом (по умолчанию 15%) отравление + эффект жажды. */
    public static void rollDirtyWater(ServerPlayerEntity p) {
        if (p.getRandom().nextDouble() < ThirstConfig.DIRTY_WATER_POISON_CHANCE.get()) {
            fx(p, Effects.POISON, 120, 0);
            fx(p, ModEffects.THIRST.get(), 600, 0);
            p.displayClientMessage(new TranslationTextComponent("message.thirstmod.poisoned"), true);
        }
    }

    public void applyTo(ServerPlayerEntity p) {
        ThirstData.add(p, thirst);
        if (food > 0) p.getFoodData().eat(food, 0.3F);
        switch (this) {
            case DIRTY_WATER:
                rollDirtyWater(p);
                break;
            case HERBAL_TEA:
                fx(p, Effects.REGENERATION, 100, 0);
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
            default:
                break;
        }
    }
}
