package com.example.vapemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;
import net.minecraftforge.items.SlotItemHandler;

public class ChargerContainer extends Container {
    public final ChargerTile tile;
    private final IIntArray data;

    public ChargerContainer(int id, PlayerInventory inv, PacketBuffer buf) {
        this(id, inv, findTile(inv, buf.readBlockPos()), new IntArray(2));
    }

    public ChargerContainer(int id, PlayerInventory playerInv, ChargerTile tile, IIntArray data) {
        super(ModContainers.CHARGER.get(), id);
        this.tile = tile;
        this.data = data;
        addSlot(new SlotItemHandler(tile.inv, 0, 26, 35));
        addSlot(new SlotItemHandler(tile.inv, 1, 62, 35));
        addSlot(new SlotItemHandler(tile.inv, 2, 80, 35));
        addSlot(new SlotItemHandler(tile.inv, 3, 98, 35));
        MachineLayout.addPlayerSlots(this::addSlot, playerInv);
        addDataSlots(data);
    }

    private static ChargerTile findTile(PlayerInventory inv, BlockPos pos) {
        TileEntity te = inv.player.level.getBlockEntity(pos);
        return te instanceof ChargerTile ? (ChargerTile) te : new ChargerTile();
    }

    public int getEnergy() { return data.get(0); }
    public int getMaxEnergy() { return Math.max(1, data.get(1)); }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return MachineLayout.valid(tile, player);
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        return MachineLayout.quickMove(this, player, index, 4, 0);
    }

    public boolean move(ItemStack stack, int from, int to, boolean reverse) {
        return moveItemStackTo(stack, from, to, reverse);
    }
}
