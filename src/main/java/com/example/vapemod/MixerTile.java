package com.example.vapemod;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.util.IIntArray;

import javax.annotation.Nullable;

/** Станция жижи: продукт + пустой флакон = флакон с жижей. 1 продукт = 1 затяжка. */
public class MixerTile extends MachineTile implements ITickableTileEntity, INamedContainerProvider {
    private int progress;
    private int total;

    public final IIntArray data = new IIntArray() {
        @Override
        public int get(int index) {
            return index == 0 && total > 0 ? progress * 100 / total : 0;
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 1;
        }
    };

    public MixerTile() {
        super(ModTiles.MIXER.get(), 3);
    }

    @Override
    protected boolean isSlotValid(int slot, ItemStack stack) {
        if (slot == 0) return Flavor.ofItem(stack.getItem()) != null;
        if (slot == 1) return stack.getItem() == Items.GLASS_BOTTLE;
        return false;
    }

    @Override
    protected int slotLimit(int slot) {
        return slot == 2 ? 1 : 64;
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        ItemStack ing = inv.getStackInSlot(0);
        ItemStack bottle = inv.getStackInSlot(1);
        boolean can = !ing.isEmpty() && !bottle.isEmpty() && inv.getStackInSlot(2).isEmpty()
                && Flavor.ofItem(ing.getItem()) != null;
        if (can) {
            int n = Math.min(ing.getCount(), VapeData.VIAL_CAPACITY);
            if (total == 0) total = n * VapeConfig.MIXER_TICKS_PER_PUFF.get();
            progress++;
            if (progress >= total) {
                Flavor f = Flavor.ofItem(ing.getItem());
                int amount = Math.min(ing.getCount(), VapeData.VIAL_CAPACITY);
                ing.shrink(amount);
                bottle.shrink(1);
                inv.setStackInSlot(0, ing.isEmpty() ? ItemStack.EMPTY : ing);
                inv.setStackInSlot(1, bottle.isEmpty() ? ItemStack.EMPTY : bottle);
                ItemStack vial = new ItemStack(ModItems.VIAL.get());
                VapeData.setLiquid(vial, f, amount);
                inv.setStackInSlot(2, vial);
                progress = 0;
                total = 0;
            }
        } else if (progress != 0 || total != 0) {
            progress = 0;
            total = 0;
        }
    }

    @Nullable
    @Override
    public Container createMenu(int id, PlayerInventory playerInv, PlayerEntity player) {
        return new MixerContainer(id, playerInv, this, data);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("Progress", progress);
        tag.putInt("Total", total);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        progress = tag.getInt("Progress");
        total = tag.getInt("Total");
    }
}
