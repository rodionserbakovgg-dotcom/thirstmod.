package com.example.vapemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import java.util.function.Consumer;

/** Общие куски меню: слоты игрока, проверка дистанции, быстрый перенос. */
public final class MachineLayout {
    private MachineLayout() {}

    public static void addPlayerSlots(Consumer<Slot> add, PlayerInventory inv) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                add.accept(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            add.accept(new Slot(inv, c, 8 + c * 18, 142));
        }
    }

    public static boolean valid(TileEntity tile, PlayerEntity player) {
        return !tile.isRemoved() && player.distanceToSqr(
                tile.getBlockPos().getX() + 0.5D, tile.getBlockPos().getY() + 0.5D, tile.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    /** tileSlots - сколько слотов у машины; outputsFrom - индекс первого "только забрать" слота для быстрого переноса (0 = нет). */
    public static ItemStack quickMove(Container menu, PlayerEntity player, int index, int tileSlots, int outputsFrom) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = menu.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            boolean moved;
            if (index < tileSlots) {
                moved = move(menu, stack, tileSlots, menu.slots.size(), true);
            } else {
                moved = move(menu, stack, 0, tileSlots, false);
            }
            if (!moved) return ItemStack.EMPTY;
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }

    private static boolean move(Container menu, ItemStack stack, int from, int to, boolean reverse) {
        if (menu instanceof MixerContainer) return ((MixerContainer) menu).move(stack, from, to, reverse);
        if (menu instanceof WorkbenchContainer) return ((WorkbenchContainer) menu).move(stack, from, to, reverse);
        if (menu instanceof ChargerContainer) return ((ChargerContainer) menu).move(stack, from, to, reverse);
        return false;
    }
}
