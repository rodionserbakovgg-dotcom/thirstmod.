package com.example.thirstmod;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

/** Сколько единиц жажды (2 единицы = 1 капля) восстанавливает предмет за одно питьё. */
public final class ThirstValues {
    private ThirstValues() {}

    public static int of(ItemStack s) {
        Item i = s.getItem();
        if (i == ModItems.MUG.get() || i instanceof FlaskItem) {
            DrinkType d = LiquidUtil.getDrink(s);
            if (d == null) return 0;
            if (i instanceof FlaskItem && LiquidUtil.getSips(s) <= 0) return 0;
            return d.thirst;
        }
        if (i instanceof CleanBottleItem b) return b.getType().thirst;
        if (i instanceof DrinkBottleItem b) return b.getType().thirst;
        if (i == Items.POTION) {
            return PotionUtils.getPotion(s) == Potions.WATER ? ThirstConfig.WATER_BOTTLE_RESTORE.get() : 3;
        }
        if (i == Items.MILK_BUCKET) return 4;
        if (i == Items.HONEY_BOTTLE) return 3;
        if (i == Items.MELON_SLICE) return 2;
        if (i == Items.SWEET_BERRIES || i == Items.APPLE) return 1;
        return 0;
    }
}
