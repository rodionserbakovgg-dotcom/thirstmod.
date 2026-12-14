package com.example.vapemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;
import net.minecraftforge.items.SlotItemHandler;

public class MixerContainer extends Container {
    public final MixerTile tile;
    private final IIntArray data;

    public MixerContainer(int id, PlayerInventory inv, PacketBuffer buf) {
        this(id, inv, findTile(inv, buf.readBlockPos()), new IntArray(1));
    }

    public MixerContainer(int id, PlayerInventory playerInv, MixerTile tile, IIntArray data) {
        super(ModContainers.MIXER.get(), id);
        this.tile = tile;
        this.data = data;
        addSlot(new SlotItemHandler(tile.inv, 0, 44, 24));
        addSlot(new SlotItemHandler(tile.inv, 1, 44, 50));
        addSlot(new SlotItemHandler(tile.inv, 2, 118, 37));
        MachineLayout.addPlayerSlots(this::addSlot, playerInv);
        addDataSlots(data);
    }

    private static MixerTile findTile(PlayerInventory inv, BlockPos pos) {
        TileEntity te = inv.player.level.getBlockEntity(pos);
        return te instanceof MixerTile ? (MixerTile) te : new MixerTile();
    }

    public int getProgress() {
        return data.get(0);
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return MachineLayout.valid(tile, player);
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        return MachineLayout.quickMove(this, player, index, 3, 2);
    }

    // доступ к защищённому moveItemStackTo для MachineLayout
    public boolean move(ItemStack stack, int from, int to, boolean reverse) {
        return moveItemStackTo(stack, from, to, reverse);
    }
}
