package com.example.vapemod;

import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.BlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.ItemStackHandler;

/** Общая основа машин: инвентарь, сохранение, выпадение предметов. */
public abstract class MachineTile extends TileEntity implements INamedContainerProvider {
    public final ItemStackHandler inv;

    protected MachineTile(TileEntityType<?> type, int slots) {
        super(type);
        inv = new ItemStackHandler(slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isSlotValid(slot, stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return slotLimit(slot);
            }
        };
    }

    protected abstract boolean isSlotValid(int slot, ItemStack stack);

    protected int slotLimit(int slot) {
        return 64;
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (!s.isEmpty()) {
                InventoryHelper.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
            }
        }
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TranslationTextComponent(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.put("Inv", inv.serializeNBT());
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        inv.deserializeNBT(tag.getCompound("Inv"));
    }
}
