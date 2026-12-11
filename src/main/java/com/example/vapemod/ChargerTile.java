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
import net.minecraft.util.Direction;
import net.minecraft.util.IIntArray;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Зарядная станция. Топливо - редстоун; можно подвести и FE-энергию. Заряжает устройства и аккумуляторы. */
public class ChargerTile extends MachineTile implements ITickableTileEntity, INamedContainerProvider {
    public static final int MAX_ENERGY = 4000;
    private static final int RATE = 8;

    private int energy;

    public final IIntArray data = new IIntArray() {
        @Override
        public int get(int index) {
            return index == 0 ? energy : MAX_ENERGY;
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 2;
        }
    };

    private final LazyOptional<IEnergyStorage> energyCap = LazyOptional.of(() -> new IEnergyStorage() {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int acc = Math.min(Math.min(maxReceive, 200), MAX_ENERGY - energy);
            if (acc > 0 && !simulate) {
                energy += acc;
                setChanged();
            }
            return Math.max(acc, 0);
        }

        @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return energy; }
        @Override public int getMaxEnergyStored() { return MAX_ENERGY; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    });

    public ChargerTile() {
        super(ModTiles.CHARGER.get(), 4);
    }

    @Override
    protected boolean isSlotValid(int slot, ItemStack stack) {
        if (slot == 0) return stack.getItem() == Items.REDSTONE || stack.getItem() == Items.REDSTONE_BLOCK;
        return stack.getItem() instanceof VapeItem || stack.getItem() instanceof BatteryItem;
    }

    @Override
    protected int slotLimit(int slot) {
        return slot == 0 ? 64 : 1;
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        // топливо
        ItemStack fuel = inv.getStackInSlot(0);
        if (!fuel.isEmpty()) {
            int gain = fuel.getItem() == Items.REDSTONE ? 200 : (fuel.getItem() == Items.REDSTONE_BLOCK ? 1800 : 0);
            if (gain > 0 && energy + gain <= MAX_ENERGY) {
                fuel.shrink(1);
                inv.setStackInSlot(0, fuel.isEmpty() ? ItemStack.EMPTY : fuel);
                energy += gain;
                setChanged();
            }
        }
        // зарядка
        if (energy <= 0) return;
        for (int i = 1; i <= 3 && energy > 0; i++) {
            ItemStack t = inv.getStackInSlot(i);
            if (t.isEmpty()) continue;
            int cur = VapeData.energy(t);
            int max = t.getItem() instanceof VapeItem ? VapeData.maxEnergy(t)
                    : (t.getItem() instanceof BatteryItem ? ((BatteryItem) t.getItem()).capacity() : 0);
            if (cur >= max) continue;
            int mv = Math.min(RATE, Math.min(energy, max - cur));
            VapeData.setEnergy(t, cur + mv);
            energy -= mv;
            inv.setStackInSlot(i, t);
        }
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == CapabilityEnergy.ENERGY) return energyCap.cast();
        return super.getCapability(cap, side);
    }

    @Nullable
    @Override
    public Container createMenu(int id, PlayerInventory playerInv, PlayerEntity player) {
        return new ChargerContainer(id, playerInv, this, data);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("Energy", energy);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        energy = tag.getInt("Energy");
    }
}
