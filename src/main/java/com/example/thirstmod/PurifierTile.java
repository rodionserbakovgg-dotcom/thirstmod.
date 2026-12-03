package com.example.thirstmod;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIntArray;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/** Очиститель: слот 0 - вход (грязная вода), 1 - фильтр, 2 - выход. */
public class PurifierTile extends TileEntity implements ITickableTileEntity, INamedContainerProvider {
    public final ItemStackHandler inv = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == 0) return LiquidUtil.isWaterContainer(stack);
            if (slot == 1) return stack.getItem() instanceof FilterItem;
            return false;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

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

    public PurifierTile() {
        super(ModTiles.PURIFIER.get());
    }

    private DrinkType quality() {
        ItemStack f = inv.getStackInSlot(1);
        return f.getItem() instanceof FilterItem ? ((FilterItem) f.getItem()).result() : null;
    }

    private boolean canWork() {
        ItemStack in = inv.getStackInSlot(0);
        if (in.isEmpty() || !inv.getStackInSlot(2).isEmpty()) return false;
        DrinkType q = quality();
        DrinkType c = LiquidUtil.waterContent(in);
        return q != null && c != null && c.thirst < q.thirst;
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        boolean can = canWork();
        if (can) {
            ItemStack in = inv.getStackInSlot(0);
            if (total == 0) total = Math.max(1, LiquidUtil.waterUnits(in)) * ThirstConfig.PURIFY_SECONDS.get() * 20;
            progress++;
            if (progress % 20 == 0 && level instanceof ServerWorld) {
                ((ServerWorld) level).sendParticles(ParticleTypes.BUBBLE_POP,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 0.7, worldPosition.getZ() + 0.5,
                        3, 0.15, 0.2, 0.15, 0.01);
            }
            if (progress >= total) finish();
        } else if (progress != 0 || total != 0) {
            progress = 0;
            total = 0;
        }
        BlockState s = getBlockState();
        if (s.hasProperty(PurifierBlock.ACTIVE) && s.getValue(PurifierBlock.ACTIVE) != can) {
            level.setBlock(worldPosition, s.setValue(PurifierBlock.ACTIVE, can), 3);
        }
    }

    private void finish() {
        ItemStack in = inv.getStackInSlot(0);
        DrinkType q = quality();
        int units = Math.max(1, LiquidUtil.waterUnits(in));
        inv.setStackInSlot(2, LiquidUtil.withWaterQuality(in, q));
        inv.setStackInSlot(0, ItemStack.EMPTY);

        ItemStack f = inv.getStackInSlot(1);
        int nd = f.getDamageValue() + units;
        if (nd >= f.getMaxDamage()) {
            inv.setStackInSlot(1, ItemStack.EMPTY);
            level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundCategory.BLOCKS, 1.0F, 1.0F);
        } else {
            f.setDamageValue(nd);
            inv.setStackInSlot(1, f);
        }
        progress = 0;
        total = 0;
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

    @Nullable
    @Override
    public Container createMenu(int id, PlayerInventory playerInv, PlayerEntity player) {
        return new PurifierContainer(id, playerInv, this, data);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.put("Inv", inv.serializeNBT());
        tag.putInt("Progress", progress);
        tag.putInt("Total", total);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        inv.deserializeNBT(tag.getCompound("Inv"));
        progress = tag.getInt("Progress");
        total = tag.getInt("Total");
    }
}
