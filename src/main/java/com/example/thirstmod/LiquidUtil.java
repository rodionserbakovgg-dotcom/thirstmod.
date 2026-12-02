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
        if (s.getItem() == ModItems.PURIFIED_WATER_BOTTLE.get()) return DrinkType.CLEAN_WATER;
        if (s.getItem() == Items.POTION && PotionUtils.getPotion(s) == Potions.WATER) return DrinkType.DIRTY_WATER;
        return null;
    }

    public static ItemStack waterBottle(DrinkType d) {
        if (d == DrinkType.CLEAN_WATER) return new ItemStack(ModItems.PURIFIED_WATER_BOTTLE.get());
        return PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
    }

    public static boolean isContainerItem(ItemStack s) {
        Item i = s.getItem();
        return i == ModItems.MUG.get() || i instanceof FlaskItem || i == Items.GLASS_BOTTLE
                || i == Items.WATER_BUCKET || waterOf(s) != null;
    }

    // ---- Обмен предметов в руке ----
    /** Забирает 1 предмет из руки и возвращает то, что нужно положить в руку. */
    public static ItemStack exchange(ItemStack held, PlayerEntity p, ItemStack result) {
        held.shrink(1);
        if (held.isEmpty()) return result;
        if (!p.inventory.add(result)) p.drop(result, false);
        return held;
    }

    /** Для finishUsingItem: вернуть пустую тару. */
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

    // ---- Универсальное взаимодействие предмета в руке с ёмкостью ----
    public static boolean interactTank(ITank tank, PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);
        Item item = held.getItem();
        boolean done = false;

        if (item == ModItems.MUG.get()) {
            DrinkType md = getDrink(held);
            if (md != null) {
                if (tank.canAccept(md) && tank.fill(md, 1) == 1) {
                    player.setItemInHand(hand, exchange(held, player, new ItemStack(ModItems.MUG.get())));
                    done = true;
                }
            } else if (tank.getUnits() > 0) {
                DrinkType td = tank.getDrink();
                if (td != null && tank.drain(1) == 1) {
                    player.setItemInHand(hand, exchange(held, player, filledMug(td)));
                    done = true;
                }
            }
        } else if (item instanceof FlaskItem) {
            done = interactFlask(tank, player, held, ((FlaskItem) item).getCapacity());
        } else if (item == Items.GLASS_BOTTLE) {
            DrinkType td = tank.getDrink();
            if (td != null && td.isWater() && tank.getUnits() > 0 && tank.drain(1) == 1) {
                player.setItemInHand(hand, exchange(held, player, waterBottle(td)));
                done = true;
            }
        } else if (item == Items.WATER_BUCKET) {
            if (tank.getFree() >= tank.getCapacity() && tank.canAccept(DrinkType.DIRTY_WATER)
                    && tank.fill(DrinkType.DIRTY_WATER, tank.getCapacity()) > 0) {
                if (!player.isCreative()) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                done = true;
            }
        } else {
            DrinkType wb = waterOf(held);
            if (wb != null && tank.canAccept(wb) && tank.fill(wb, 1) == 1) {
                player.setItemInHand(hand, exchange(held, player, new ItemStack(Items.GLASS_BOTTLE)));
                done = true;
            }
        }

        if (done) {
            player.level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        return done;
    }

    /** Фляга: обычный клик - набрать из ёмкости, Shift+клик - перелить во флягу обратно. */
    private static boolean interactFlask(ITank tank, PlayerEntity player, ItemStack held, int cap) {
        DrinkType fd = getDrink(held);
        int sips = fd == null ? 0 : getSips(held);
        if (player.isShiftKeyDown()) {
            if (fd == null || sips <= 0 || !tank.canAccept(fd)) return false;
            int amt = Math.min(sips, tank.getFree());
            if (amt <= 0) return false;
            int acc = tank.fill(fd, amt);
            if (acc <= 0) return false;
            setSips(held, sips - acc);
            return true;
        }
        DrinkType td = tank.getDrink();
        if (td == null || tank.getUnits() <= 0) return false;
        if (sips > 0 && fd != td) return false;
        int amt = Math.min(tank.getUnits(), cap - sips);
        if (amt <= 0) return false;
        int got = tank.drain(amt);
        if (got <= 0) return false;
        setContent(held, td, sips + got);
        return true;
    }
}
