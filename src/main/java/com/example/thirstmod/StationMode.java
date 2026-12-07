package com.example.thirstmod;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Типы станций приготовления напитков. */
public enum StationMode {
    KETTLE(1, true),
    BARREL(2, false),
    JUICER(3, false);

    public final int id;
    public final boolean needsHeat;

    StationMode(int id, boolean needsHeat) {
        this.id = id;
        this.needsHeat = needsHeat;
    }

    public int seconds(DrinkType r) {
        switch (this) {
            case KETTLE:
                return ThirstConfig.KETTLE_SECONDS.get();
            case BARREL: {
                int s = ThirstConfig.FERMENT_SECONDS.get();
                return (r == DrinkType.VODKA || r == DrinkType.RUM || r == DrinkType.MOONSHINE) ? s * 3 / 2 : s;
            }
            default:
                return ThirstConfig.JUICER_SECONDS.get();
        }
    }

    public DrinkType recipeFor(ItemStack s) {
        Item i = s.getItem();
        switch (this) {
            case KETTLE:
                if (i == Items.APPLE) return DrinkType.APPLE_COMPOTE;
                if (i == Items.SWEET_BERRIES) return DrinkType.BERRY_MORS;
                if (i == Items.COCOA_BEANS) return DrinkType.COCOA;
                if (i == Items.FERN || s.is(ItemTags.SMALL_FLOWERS)) return DrinkType.HERBAL_TEA;
                return null;
            case BARREL:
                if (i == Items.WHEAT) return DrinkType.BEER;
                if (i == Items.APPLE) return DrinkType.CIDER;
                if (i == Items.SWEET_BERRIES) return DrinkType.WINE;
                if (i == Items.HONEY_BOTTLE) return DrinkType.MEAD;
                if (i == Items.POTATO) return DrinkType.VODKA;
                if (i == Items.SUGAR_CANE) return DrinkType.RUM;
                if (i == Items.BEETROOT) return DrinkType.MOONSHINE;
                if (i == Items.BREAD) return DrinkType.KVASS;
                return null;
            default:
                if (i == Items.APPLE) return DrinkType.APPLE_JUICE;
                if (i == Items.CARROT) return DrinkType.CARROT_JUICE;
                if (i == Items.MELON_SLICE) return DrinkType.MELON_JUICE;
                if (i == Items.BEETROOT) return DrinkType.BEETROOT_JUICE;
                if (i == Items.SWEET_BERRIES) return DrinkType.BERRY_JUICE;
                return null;
        }
    }
}
