package com.example.vapemod;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;

/** Вкусы жижи. Чем ценнее продукт, из которого сделана жижа, тем сильнее лечит затяжка. */
public enum Flavor {
    APPLE("apple", 0xE0382F, 1.0F, Items.APPLE),
    SWEET_BERRIES("sweet_berries", 0xB4254B, 1.0F, Items.SWEET_BERRIES),
    MELON("melon", 0xE8595A, 1.0F, Items.MELON_SLICE),
    CARROT("carrot", 0xEE8A1E, 1.0F, Items.CARROT),
    BEETROOT("beetroot", 0x8E1B3B, 1.0F, Items.BEETROOT),
    COCOA("cocoa", 0x6B3E1F, 1.0F, Items.COCOA_BEANS),
    COOKIE("cookie", 0xB5793A, 1.0F, Items.COOKIE),
    SUGAR("sugar", 0xF4F4F4, 0.5F, Items.SUGAR),
    CHORUS("chorus", 0xA878C8, 1.0F, Items.CHORUS_FRUIT),
    HONEY("honey", 0xE6B84A, 2.0F, Items.HONEY_BOTTLE),
    PUMPKIN_PIE("pumpkin_pie", 0xE08A2E, 2.0F, Items.PUMPKIN_PIE),
    GLISTERING_MELON("glistering_melon", 0xF2C14E, 2.0F, Items.GLISTERING_MELON_SLICE),
    GOLDEN_CARROT("golden_carrot", 0xF5C518, 2.0F, Items.GOLDEN_CARROT),
    GOLDEN_APPLE("golden_apple", 0xFFD83A, 3.0F, Items.GOLDEN_APPLE),
    ENCHANTED_APPLE("enchanted_apple", 0xB26BFF, 6.0F, Items.ENCHANTED_GOLDEN_APPLE);

    public final String id;
    public final int color;
    /** Сколько здоровья (1.0 = полсердечка) лечит одна затяжка базовым устройством. */
    public final float heal;
    private final Item ingredient;

    Flavor(String id, int color, float heal, Item ingredient) {
        this.id = id;
        this.color = color;
        this.heal = heal;
        this.ingredient = ingredient;
    }

    public String translationKey() {
        return "flavor.vapemod." + id;
    }

    public static Flavor byId(String id) {
        for (Flavor f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }

    public static Flavor ofItem(Item item) {
        for (Flavor f : values()) {
            if (f.ingredient == item) return f;
        }
        return null;
    }

    private static void fx(ServerPlayerEntity p, Effect e, int ticks, int amp) {
        p.addEffect(new EffectInstance(e, ticks, amp));
    }

    /** Дополнительные эффекты некоторых вкусов (голод затяжка не утоляет никогда). */
    public void applyExtra(ServerPlayerEntity p) {
        switch (this) {
            case COCOA:
                fx(p, Effects.MOVEMENT_SPEED, 100, 0);
                break;
            case SUGAR:
                fx(p, Effects.MOVEMENT_SPEED, 60, 0);
                break;
            case CHORUS:
                fx(p, Effects.SLOW_FALLING, 100, 0);
                break;
            case GOLDEN_CARROT:
                fx(p, Effects.NIGHT_VISION, 200, 0);
                break;
            case GOLDEN_APPLE:
                fx(p, Effects.REGENERATION, 60, 0);
                break;
            case ENCHANTED_APPLE:
                fx(p, Effects.REGENERATION, 100, 1);
                fx(p, Effects.ABSORPTION, 200, 0);
                break;
            default:
                break;
        }
    }
}
