package com.example.vapemod;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;

/** Хранение состояния устройств и деталей в NBT предмета. */
public final class VapeData {
    public static final String ENERGY = "Energy";
    public static final String FLAVOR = "Flavor";
    public static final String PUFFS = "Puffs";
    public static final String COLOR = "Color";
    public static final String PRINT = "Print";
    public static final String BATTERY = "BatteryTier";
    public static final String COIL = "CoilTier";
    public static final String TANK = "TankTier";

    /** Вместимость одноразок и флакона с жижей (в затяжках). */
    public static final int VIAL_CAPACITY = 10;

    private VapeData() {}

    private static int getInt(ItemStack s, String key, int def) {
        CompoundNBT t = s.getTag();
        return t != null && t.contains(key) ? t.getInt(key) : def;
    }

    public static int energy(ItemStack s) {
        return getInt(s, ENERGY, 0);
    }

    public static void setEnergy(ItemStack s, int v) {
        s.getOrCreateTag().putInt(ENERGY, Math.max(0, v));
    }

    public static int batteryTier(ItemStack s) {
        return Math.max(0, Math.min(BatteryItem.CAPACITY.length - 1, getInt(s, BATTERY, 0)));
    }

    public static int coilTier(ItemStack s) {
        return Math.max(0, Math.min(CoilItem.MULT.length - 1, getInt(s, COIL, 0)));
    }

    public static int tankTier(ItemStack s) {
        return Math.max(0, Math.min(CartridgeItem.CAPACITY.length - 1, getInt(s, TANK, 0)));
    }

    public static int maxEnergy(ItemStack s) {
        return BatteryItem.CAPACITY[batteryTier(s)];
    }

    public static Flavor flavor(ItemStack s) {
        CompoundNBT t = s.getTag();
        if (t == null || !t.contains(FLAVOR)) return null;
        return Flavor.byId(t.getString(FLAVOR));
    }

    public static int puffs(ItemStack s) {
        return getInt(s, PUFFS, 0);
    }

    /** Записывает жижу; при нуле затяжек вкус стирается. */
    public static void setLiquid(ItemStack s, Flavor f, int puffs) {
        CompoundNBT t = s.getOrCreateTag();
        if (f == null || puffs <= 0) {
            t.remove(FLAVOR);
            t.remove(PUFFS);
        } else {
            t.putString(FLAVOR, f.id);
            t.putInt(PUFFS, puffs);
        }
    }

    public static int color(ItemStack s, int def) {
        return getInt(s, COLOR, def);
    }

    public static void setColor(ItemStack s, int rgb) {
        s.getOrCreateTag().putInt(COLOR, rgb);
    }

    public static boolean hasColor(ItemStack s) {
        CompoundNBT t = s.getTag();
        return t != null && t.contains(COLOR);
    }

    public static int print(ItemStack s) {
        return getInt(s, PRINT, 0);
    }

    public static void setPrint(ItemStack s, int idx) {
        CompoundNBT t = s.getOrCreateTag();
        if (idx <= 0) t.remove(PRINT);
        else t.putInt(PRINT, idx);
    }

    /** Копирует внешний вид (цвет и принт). */
    public static void copyLook(ItemStack from, ItemStack to) {
        if (hasColor(from)) setColor(to, color(from, 0xFFFFFF));
        setPrint(to, print(from));
    }

    public static int capacity(ItemStack s) {
        if (s.getItem() instanceof VapeItem) {
            VapeType t = ((VapeItem) s.getItem()).getType();
            return t.refillable ? CartridgeItem.CAPACITY[tankTier(s)] : t.capacity;
        }
        return VIAL_CAPACITY;
    }
}
