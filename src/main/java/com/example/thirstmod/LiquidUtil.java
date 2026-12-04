package com.example.thirstmod;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;

public final class LiquidUtil {
    private LiquidUtil() {}

    // ---- NBT предметов ----
    public static DrinkType getDrink(ItemStack s) {
        CompoundNBT t = s.getTag();
        if (t == null || !t.contains("Drink")) return null;
        return DrinkType.byId(t.getString("Drink"));
    }

    public static int getSips(ItemStack s) {
        CompoundNBT t = s.getTag();
        return t == null ? 0 : t.getInt("Sips");
    }

    public static void setDrink(ItemStack s, DrinkType d) {
        s.getOrCreateTag().putString("Drink", d.id);
    }

    public static void setContent(ItemStack s, DrinkType d, int sips) {
        CompoundNBT t = s.getOrCreateTag();
        t.putString("Drink", d.id);
        t.putInt("Sips", sips);
    }

    public static void setSips(ItemStack s, int sips) {
        if (sips <= 0) {
            s.removeTagKey("Drink");
            s.removeTagKey("Sips");
        } else {
            s.getOrCreateTag().putInt("Sips", sips);
        }
    }

    public static ItemStack filledMug(DrinkType d) {
        ItemStack s = new ItemStack(ModItems.MUG.get());
        setDrink(s, d);
        return s;
    }

    // ---- Бутылки воды ----
    public static DrinkType waterOf(ItemStack s) {
        Item i = s.getItem();
        if (i == ModItems.PURIFIED_WATER_BOTTLE.get()) return DrinkType.CLEAN_WATER;
        if (i == ModItems.FILTERED_WATER_BOTTLE.get()) return DrinkType.POOR_WATER;
        if (i == Items.POTION && PotionUtils.getPotion(s) == Potions.WATER) return DrinkType.DIRTY_WATER;
        return null;
    }

    public static ItemStack waterBottle(DrinkType d) {
        if (d == DrinkType.CLEAN_WATER) return new ItemStack(ModItems.PURIFIED_WATER_BOTTLE.get());
        if (d == DrinkType.POOR_WATER) return new ItemStack(ModItems.FILTERED_WATER_BOTTLE.get());
        return PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
    }

    public static boolean isContainerItem(ItemStack s) {
        Item i = s.getItem();
        return i == ModItems.MUG.get() || i instanceof FlaskItem || i == Items.GLASS_BOTTLE
                || i == Items.WATER_BUCKET || i instanceof DrinkBottleItem || waterOf(s) != null;
    }

    /** Какая вода лежит в контейнере (бутылка/кружка/фляга), либо null. */
    public static DrinkType waterContent(ItemStack s) {
        DrinkType w = waterOf(s);
        if (w != null) return w;
        Item i = s.getItem();
        if (i == ModItems.MUG.get()) {
            DrinkType d = getDrink(s);
            return d != null && d.isWater() ? d : null;
        }
        if (i instanceof FlaskItem) {
            DrinkType d = getDrink(s);
            return d != null && getSips(s) > 0 && d.isWater() ? d : null;
        }
        return null;
    }

    public static boolean isWaterContainer(ItemStack s) {
        return waterContent(s) != null;
    }

    public static int waterUnits(ItemStack s) {
        if (s.getItem() instanceof FlaskItem) return getSips(s);
        return waterContent(s) != null ? 1 : 0;
    }

    /** Тот же контейнер, но с водой другого качества. */
    public static ItemStack withWaterQuality(ItemStack s, DrinkType q) {
        if (waterOf(s) != null) return waterBottle(q);
        if (s.getItem() == ModItems.MUG.get()) return filledMug(q);
        if (s.getItem() instanceof FlaskItem) {
            ItemStack c = s.copy();
            setContent(c, q, getSips(s));
            return c;
        }
        return s;
    }

    // ---- Обмен предметов в руке ----
    public static ItemStack exchange(ItemStack held, PlayerEntity p, ItemStack result) {
        held.shrink(1);
        if (held.isEmpty()) return result;
        if (!p.inventory.add(result)) p.drop(result, false);
        return held;
    }

    public static ItemStack returnEmpty(ItemStack stack, LivingEntity e, ItemStack empty) {
        if (e instanceof PlayerEntity && ((PlayerEntity) e).isCreative()) return stack;
        stack.shrink(1);
        if (stack.isEmpty()) return empty;
        if (e instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity) e;
            if (!p.inventory.add(empty)) p.drop(empty, false);
        }
        return stack;
    }

    // ---- Слоты ёмкостей ----
    /**
     * Переливает содержимое контейнера в ёмкость.
     * Возвращает стек, который нужно положить в слот (может быть тот же изменённый), либо null если ничего не произошло.
     */
    public static ItemStack pourStack(ITank tank, ItemStack s) {
        Item item = s.getItem();
        if (item == ModItems.MUG.get()) {
            DrinkType md = getDrink(s);
            if (md != null && tank.canAccept(md) && tank.fill(md, 1) == 1) return new ItemStack(ModItems.MUG.get());
            return null;
        }
        if (item instanceof FlaskItem) {
            DrinkType fd = getDrink(s);
            int sips = getSips(s);
            if (fd == null || sips <= 0 || !tank.canAccept(fd)) return null;
            int amt = Math.min(sips, tank.getFree());
            if (amt <= 0) return null;
            int acc = tank.fill(fd, amt);
            if (acc <= 0) return null;
            setSips(s, sips - acc);
            return s;
        }
        if (item == Items.WATER_BUCKET) {
            if (tank.getFree() >= tank.getCapacity() && tank.canAccept(DrinkType.DIRTY_WATER)
                    && tank.fill(DrinkType.DIRTY_WATER, tank.getCapacity()) > 0) {
                return new ItemStack(Items.BUCKET);
            }
            return null;
        }
        if (item instanceof DrinkBottleItem) {
            DrinkType bd = ((DrinkBottleItem) item).getType();
            if (tank.canAccept(bd) && tank.fill(bd, 1) == 1) return new ItemStack(Items.GLASS_BOTTLE);
            return null;
        }
        DrinkType wb = waterOf(s);
        if (wb != null && tank.canAccept(wb) && tank.fill(wb, 1) == 1) return new ItemStack(Items.GLASS_BOTTLE);
        return null;
    }

    /** Набирает напиток из ёмкости в пустой контейнер. Возвращает стек для слота или null. */
    public static ItemStack fillStack(ITank tank, ItemStack s) {
        DrinkType td = tank.getDrink();
        if (td == null || tank.getUnits() <= 0) return null;
        Item item = s.getItem();
        if (item == ModItems.MUG.get()) {
            if (getDrink(s) == null && tank.drain(1) == 1) return filledMug(td);
            return null;
        }
        if (item instanceof FlaskItem) {
            int cap = ((FlaskItem) item).getCapacity();
            DrinkType fd = getDrink(s);
            int sips = fd == null ? 0 : getSips(s);
            if (sips > 0 && fd != td) return null;
            int amt = Math.min(tank.getUnits(), cap - sips);
            if (amt <= 0) return null;
            int got = tank.drain(amt);
            if (got <= 0) return null;
            setContent(s, td, sips + got);
            return s;
        }
        if (item == Items.GLASS_BOTTLE) {
            if (tank.drain(1) == 1) return td.isWater() ? waterBottle(td) : new ItemStack(ModItems.bottleOf(td));
        }
        return null;
    }

    /**
     * Взаимодействие предмета в руке с ёмкостью (большая бутыль, без меню).
     * Налитая кружка/бутылка/ведро - наливает в ёмкость, пустая - набирает.
     * Фляга: обычный клик - набрать, Shift+клик - перелить обратно.
     */
    public static boolean interactHand(ITank tank, PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || !isContainerItem(held)) return false;
        ItemStack one = held.copy();
        one.setCount(1);
        ItemStack r;
        if (held.getItem() instanceof FlaskItem) {
            r = player.isShiftKeyDown() ? pourStack(tank, one) : fillStack(tank, one);
        } else {
            r = pourStack(tank, one);
            if (r == null) r = fillStack(tank, one);
        }
        if (r == null) return false;
        if (held.getCount() == 1) {
            player.setItemInHand(hand, r);
        } else {
            held.shrink(1);
            if (!player.inventory.add(r)) player.drop(r, false);
        }
        player.level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundCategory.PLAYERS, 1.0F, 1.0F);
        return true;
    }
}
