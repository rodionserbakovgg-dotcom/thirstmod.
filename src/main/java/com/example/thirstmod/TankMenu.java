package com.example.thirstmod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/** Меню котла / бочки / соковыжималки: сверху сахар, вода, ингредиент; снизу слот напитка. */
public class TankMenu extends AbstractContainerMenu {
    public static final int DATA_SIZE = 5;

    public final TankTileBase tile;
    public final int mode;
    private final ContainerData data;
    private final int tileSlots;

    public TankMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (TankTileBase) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(DATA_SIZE));
    }

    public TankMenu(int id, Inventory playerInv, TankTileBase tile, ContainerData data) {
        super(ModMenus.TANK.get(), id);
        this.tile = tile;
        this.data = data;
        this.mode = tile.getMode();
        this.tileSlots = mode == 0 ? 2 : 4;

        if (mode != 0) {
            addSlot(new SlotItemHandler(tile.inv, 0, 80, 18));   // вода
            addSlot(new SlotItemHandler(tile.inv, 1, 80, 54));   // забрать напиток
            addSlot(new SlotItemHandler(tile.inv, 2, 106, 18));  // ингредиент
            addSlot(new SlotItemHandler(tile.inv, 3, 54, 18));   // сахар
        } else {
            addSlot(new SlotItemHandler(tile.inv, 0, 36, 20));
            addSlot(new SlotItemHandler(tile.inv, 1, 124, 20));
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
    public boolean stillValid(Player player) {
        return !tile.isRemoved() && player.distanceToSqr(
                tile.getBlockPos().getX() + 0.5D, tile.getBlockPos().getY() + 0.5D, tile.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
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
