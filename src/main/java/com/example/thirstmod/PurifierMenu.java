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

/** Меню очистителя воды: вход, фильтр, выход. */
public class PurifierMenu extends AbstractContainerMenu {
    public final PurifierTile tile;
    private final ContainerData data;

    public PurifierMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (PurifierTile) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(1));
    }

    public PurifierMenu(int id, Inventory playerInv, PurifierTile tile, ContainerData data) {
        super(ModMenus.PURIFIER.get(), id);
        this.tile = tile;
        this.data = data;

        addSlot(new SlotItemHandler(tile.inv, 0, 46, 28));
        addSlot(new SlotItemHandler(tile.inv, 1, 46, 56));
        addSlot(new SlotItemHandler(tile.inv, 2, 116, 42));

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

    public int getProgress() {
        return data.get(0);
    }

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
            if (index < 3) {
                if (!moveItemStackTo(stack, 3, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 2, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }
}
