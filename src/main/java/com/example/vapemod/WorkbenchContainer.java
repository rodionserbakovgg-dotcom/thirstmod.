package com.example.vapemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.SlotItemHandler;

public class WorkbenchContainer extends Container {
    public final WorkbenchTile tile;

    public WorkbenchContainer(int id, PlayerInventory inv, PacketBuffer buf) {
        this(id, inv, findTile(inv, buf.readBlockPos()));
    }

    public WorkbenchContainer(int id, PlayerInventory playerInv, WorkbenchTile tile) {
        super(ModContainers.WORKBENCH.get(), id);
        this.tile = tile;
        // разборка
        addSlot(new SlotItemHandler(tile.inv, 0, 8, 28));
        addSlot(new SlotItemHandler(tile.inv, 1, 50, 18));
        addSlot(new SlotItemHandler(tile.inv, 2, 68, 18));
        addSlot(new SlotItemHandler(tile.inv, 3, 50, 36));
        addSlot(new SlotItemHandler(tile.inv, 4, 68, 36));
        // сборка
        addSlot(new SlotItemHandler(tile.inv, 5, 100, 18));
        addSlot(new SlotItemHandler(tile.inv, 6, 118, 18));
        addSlot(new SlotItemHandler(tile.inv, 7, 100, 36));
        addSlot(new SlotItemHandler(tile.inv, 8, 118, 36));
        addSlot(new SlotItemHandler(tile.inv, 9, 150, 28));
        MachineLayout.addPlayerSlots(this::addSlot, playerInv);
    }

    private static WorkbenchTile findTile(PlayerInventory inv, BlockPos pos) {
        TileEntity te = inv.player.level.getBlockEntity(pos);
        return te instanceof WorkbenchTile ? (WorkbenchTile) te : new WorkbenchTile();
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return MachineLayout.valid(tile, player);
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        return MachineLayout.quickMove(this, player, index, 10, 9);
    }

    public boolean move(ItemStack stack, int from, int to, boolean reverse) {
        return moveItemStackTo(stack, from, to, reverse);
    }
}
