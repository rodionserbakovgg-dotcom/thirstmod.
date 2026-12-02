package com.example.thirstmod;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

/** Очиститель: грязная вода + угольный фильтр -> чистая вода. */
public class PurifierTile extends TileEntity implements ITickableTileEntity, ITank {
    public static final int CAPACITY = 4;
    public static final int MAX_FILTER = 16;

    private int dirty;
    private int clean;
    private int filter;
    private int progress;

    public PurifierTile() {
        super(ModTiles.PURIFIER.get());
    }

    // --- ITank: наружу отдаётся только ЧИСТАЯ вода, принимается только ГРЯЗНАЯ ---
    @Override public DrinkType getDrink() { return clean > 0 ? DrinkType.CLEAN_WATER : null; }
    @Override public int getUnits() { return clean; }
    @Override public int getCapacity() { return CAPACITY; }
    @Override public int getFree() { return CAPACITY - dirty - clean; }
    @Override public boolean canAccept(DrinkType d) { return d == DrinkType.DIRTY_WATER; }

    @Override
    public int fill(DrinkType d, int amount) {
        if (d != DrinkType.DIRTY_WATER) return 0;
        int acc = Math.min(amount, getFree());
        if (acc <= 0) return 0;
        dirty += acc;
        sync();
        return acc;
    }

    @Override
    public int drain(int amount) {
        int got = Math.min(amount, clean);
        if (got <= 0) return 0;
        clean -= got;
        sync();
        return got;
    }

    public boolean addFilter() {
        if (filter >= MAX_FILTER) return false;
        filter = Math.min(MAX_FILTER, filter + 4);
        sync();
        return true;
    }

    public int getFilter() {
        return filter;
    }

    public ITextComponent statusMessage() {
        return new TranslationTextComponent("message.thirstmod.purifier_status", dirty, clean, filter);
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        if (dirty > 0 && filter > 0) {
            progress++;
            if (progress % 20 == 0 && level instanceof ServerWorld) {
                ((ServerWorld) level).sendParticles(ParticleTypes.BUBBLE_POP,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 0.7, worldPosition.getZ() + 0.5,
                        3, 0.15, 0.2, 0.15, 0.01);
            }
            if (progress >= ThirstConfig.PURIFY_SECONDS.get() * 20) {
                progress = 0;
                dirty--;
                clean++;
                filter--;
                sync();
            }
        } else if (progress != 0) {
            progress = 0;
        }
    }

    private void sync() {
        setChanged();
        if (level == null || level.isClientSide) return;
        BlockState s = getBlockState();
        boolean active = dirty + clean > 0;
        if (s.getValue(PurifierBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, s.setValue(PurifierBlock.ACTIVE, active), 3);
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("Dirty", dirty);
        tag.putInt("Clean", clean);
        tag.putInt("Filter", filter);
        tag.putInt("Progress", progress);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        dirty = tag.getInt("Dirty");
        clean = tag.getInt("Clean");
        filter = tag.getInt("Filter");
        progress = tag.getInt("Progress");
    }
}
