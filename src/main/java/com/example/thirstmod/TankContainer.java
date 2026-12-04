package com.example.thirstmod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;
import net.minecraftforge.items.SlotItemHandler;

/** Меню бутыли / котла / бочки / соковыжималки. */
public class TankContainer extends Container {
    public static final int DATA_SIZE = 5;

    public final TankTileBase tile;
    public final int mode;
    private final IIntArray data;
    private final int tileSlots;

    public TankContainer(int id, PlayerInventory inv, PacketBuffer buf) {
        this(id, inv, (TankTileBase) inv.player.level.getBlockEntity(buf.readBlockPos()), new IntArray(DATA_SIZE));
    }

    public TankContainer(int id, PlayerInventory playerInv, TankTileBase tile, IIntArray data) {
        super(ModContainers.TANK.get(), id);
        this.tile = tile;
        this.data = data;
        this.mode = tile.getMode();
        this.tileSlots = mode == 0 ? 2 : 4;

        if (mode != 0) {
            // котёл, бочка и соковыжималка: сверху сахар, вода, ингредиент; снизу слот, откуда набирают напиток
            addSlot(new SlotItemHandler(tile.inv, 0, 80, 18));   // вода
            addSlot(new SlotItemHandler(tile.inv, 1, 80, 54));   // забрать напиток
            addSlot(new SlotItemHandler(tile.inv, 2, 106, 18));  // ингредиент
            addSlot(new SlotItemHandler(tile.inv, 3, 54, 18));   // сахар
        } else {
            addSlot(new SlotItemHandler(tile.inv, 0, 36, 20));
            addSlot(new SlotItemHandler(tile.inv, 1, 124, 20));
            if (mode != 0) addSlot(new SlotItemHandler(tile.inv, 2, 36, 48));
        }

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(playerInv, c, 8 + c * 18, 142));
        }
        addDataSlots(data);
    }

    public int getTileSlots() { return tileSlots; }

    public DrinkType getDrink() {
        int i = data.get(0);
        DrinkType[] all = DrinkType.values();
        return i < 0 || i >= all.length ? null : all[i];
    }

    public int getUnits() { return data.get(1); }
    public int getCapacity() { return data.get(2); }
    public int getProgress() { return data.get(3); }
    public boolean isHeated() { return data.get(4) != 0; }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return !tile.isRemoved() && player.distanceToSqr(
                tile.getBlockPos().getX() + 0.5D, tile.getBlockPos().getY() + 0.5D, tile.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < tileSlots) {
                if (!moveItemStackTo(stack, tileSlots, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, tileSlots, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }
}
