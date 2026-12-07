package com.example.thirstmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/** Очиститель: слот 0 - вход (грязная вода), 1 - фильтр, 2 - выход. */
public class PurifierTile extends BlockEntity implements MenuProvider {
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

    public final ContainerData data = new ContainerData() {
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

    public PurifierTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PURIFIER.get(), pos, state);
    }

    private DrinkType quality() {
        ItemStack f = inv.getStackInSlot(1);
        return f.getItem() instanceof FilterItem fi ? fi.result() : null;
    }

    private boolean canWork() {
        ItemStack in = inv.getStackInSlot(0);
        if (in.isEmpty() || !inv.getStackInSlot(2).isEmpty()) return false;
        DrinkType q = quality();
        DrinkType c = LiquidUtil.waterContent(in);
        return q != null && c != null && c.thirst < q.thirst;
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        boolean can = canWork();
        if (can) {
            ItemStack in = inv.getStackInSlot(0);
            if (total == 0) total = Math.max(1, LiquidUtil.waterUnits(in)) * ThirstConfig.PURIFY_SECONDS.get() * 20;
            progress++;
            if (progress % 20 == 0 && level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.BUBBLE_POP,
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
            level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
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
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new PurifierMenu(id, playerInv, this, data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inv", inv.serializeNBT());
        tag.putInt("Progress", progress);
        tag.putInt("Total", total);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inv.deserializeNBT(tag.getCompound("Inv"));
        progress = tag.getInt("Progress");
        total = tag.getInt("Total");
    }
}
