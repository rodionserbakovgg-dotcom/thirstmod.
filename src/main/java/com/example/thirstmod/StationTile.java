package com.example.thirstmod;

import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tags.ItemTags;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

/** Котёл (варка на огне) и бочка (брожение). Одна логика, режим зависит от блока. */
public class StationTile extends TileEntity implements ITickableTileEntity, ITank, ITinted {
    public static final int CAPACITY = 4;
    private static final int BOIL_TICKS = 100;

    private int units;
    private boolean dirty;
    private DrinkType recipe;
    private int progress;
    private int total;
    private boolean ready;
    private boolean heated;

    public StationTile() {
        super(ModTiles.STATION.get());
    }

    public boolean isBarrel() {
        Block b = getBlockState().getBlock();
        return b instanceof StationBlock && ((StationBlock) b).isBarrel();
    }

    // ---------- рецепты ----------
    public static DrinkType recipeFor(ItemStack s, boolean barrel) {
        Item i = s.getItem();
        if (barrel) {
            if (i == Items.WHEAT) return DrinkType.BEER;
            if (i == Items.APPLE) return DrinkType.CIDER;
            if (i == Items.SWEET_BERRIES) return DrinkType.WINE;
            if (i == Items.HONEY_BOTTLE) return DrinkType.MEAD;
            if (i == Items.POTATO) return DrinkType.VODKA;
        } else {
            if (i == Items.APPLE) return DrinkType.APPLE_COMPOTE;
            if (i == Items.SWEET_BERRIES) return DrinkType.BERRY_MORS;
            if (i == Items.FERN || ItemTags.SMALL_FLOWERS.contains(i)) return DrinkType.HERBAL_TEA;
        }
        return null;
    }

    private static boolean isHeatSource(BlockState s) {
        Block b = s.getBlock();
        if (b == Blocks.MAGMA_BLOCK || b == Blocks.LAVA || b == Blocks.FIRE || b == Blocks.SOUL_FIRE) return true;
        if (b instanceof CampfireBlock) return s.getValue(CampfireBlock.LIT);
        if (b instanceof AbstractFurnaceBlock) return s.getValue(AbstractFurnaceBlock.LIT);
        return false;
    }

    /** Кладёт ингредиент. Возвращает напиток, если рецепт запущен. */
    public DrinkType startRecipe(ItemStack held) {
        if (units <= 0 || recipe != null) return null;
        boolean barrel = isBarrel();
        DrinkType r = recipeFor(held, barrel);
        if (r == null) return null;
        int sec = barrel ? ThirstConfig.FERMENT_SECONDS.get() : ThirstConfig.KETTLE_SECONDS.get();
        if (r == DrinkType.VODKA) sec = sec * 3 / 2;
        recipe = r;
        ready = false;
        progress = 0;
        total = sec * 20;
        sync();
        return r;
    }

    public DrinkType currentDrink() {
        if (units <= 0) return null;
        if (recipe != null) return ready ? recipe : null;
        return dirty ? DrinkType.DIRTY_WATER : DrinkType.CLEAN_WATER;
    }

    // ---------- ITank ----------
    @Override public DrinkType getDrink() { return currentDrink(); }
    @Override public int getUnits() { return currentDrink() != null ? units : 0; }
    @Override public int getCapacity() { return CAPACITY; }
    @Override public int getFree() { return recipe != null ? 0 : CAPACITY - units; }
    @Override public boolean canAccept(DrinkType d) { return recipe == null && d.isWater(); }

    @Override
    public int fill(DrinkType d, int amount) {
        if (!canAccept(d)) return 0;
        int acc = Math.min(amount, getFree());
        if (acc <= 0) return 0;
        if (units == 0) dirty = d == DrinkType.DIRTY_WATER;
        else if (d == DrinkType.DIRTY_WATER) dirty = true;
        units += acc;
        progress = 0;
        sync();
        return acc;
    }

    @Override
    public int drain(int amount) {
        if (currentDrink() == null) return 0;
        int got = Math.min(amount, units);
        if (got <= 0) return 0;
        units -= got;
        if (units == 0) {
            recipe = null;
            ready = false;
            dirty = false;
            progress = 0;
            total = 0;
        }
        sync();
        return got;
    }

    @Override
    public int getLiquidColor() {
        if (recipe != null) return recipe.color;
        return (dirty ? DrinkType.DIRTY_WATER : DrinkType.CLEAN_WATER).color;
    }

    public ITextComponent statusMessage() {
        if (units <= 0) return new TranslationTextComponent("message.thirstmod.station_empty");
        boolean barrel = isBarrel();
        if (recipe != null && !ready) {
            int pct = total > 0 ? progress * 100 / total : 0;
            IFormattableTextComponent c = new TranslationTextComponent("message.thirstmod.station_brewing",
                    new TranslationTextComponent(recipe.translationKey()), pct);
            if (!barrel && !heated) c.append(new TranslationTextComponent("message.thirstmod.needs_heat"));
            return c;
        }
        DrinkType d = currentDrink();
        IFormattableTextComponent c = new TranslationTextComponent("message.thirstmod.tank",
                new TranslationTextComponent(d.translationKey()), units, CAPACITY);
        if (!barrel && d == DrinkType.DIRTY_WATER && !heated) {
            c.append(new TranslationTextComponent("message.thirstmod.needs_heat"));
        }
        return c;
    }

    // ---------- тик ----------
    @Override
    public void tick() {
        if (level == null || level.isClientSide || units <= 0) return;
        boolean barrel = isBarrel();
        if (!barrel && level.getGameTime() % 10 == 0) {
            heated = isHeatSource(level.getBlockState(worldPosition.below()));
        }
        boolean canRun = barrel || heated;

        if (recipe != null && !ready) {
            if (canRun) {
                progress++;
                if (progress >= total) {
                    ready = true;
                    dirty = false;
                    sync();
                }
            }
        } else if (recipe == null && !barrel && dirty && canRun) {
            progress++;
            if (progress >= BOIL_TICKS) {
                progress = 0;
                dirty = false;
                sync();
            }
        }

        if (!barrel && canRun && level.getGameTime() % 15 == 0 && level instanceof ServerWorld) {
            ((ServerWorld) level).sendParticles(ParticleTypes.CLOUD,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.9, worldPosition.getZ() + 0.5,
                    1, 0.1, 0.05, 0.1, 0.01);
        }
    }

    private void sync() {
        setChanged();
        if (level == null || level.isClientSide) return;
        BlockState s = getBlockState();
        boolean active = units > 0;
        if (s.hasProperty(StationBlock.ACTIVE) && s.getValue(StationBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, s.setValue(StationBlock.ACTIVE, active), 3);
        } else {
            level.sendBlockUpdated(worldPosition, s, s, 3);
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("Units", units);
        tag.putBoolean("Dirty", dirty);
        if (recipe != null) tag.putString("Recipe", recipe.id);
        tag.putInt("Progress", progress);
        tag.putInt("Total", total);
        tag.putBoolean("Ready", ready);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        units = tag.getInt("Units");
        dirty = tag.getBoolean("Dirty");
        recipe = tag.contains("Recipe") ? DrinkType.byId(tag.getString("Recipe")) : null;
        progress = tag.getInt("Progress");
        total = tag.getInt("Total");
        ready = tag.getBoolean("Ready");
    }

    @Nullable
    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(worldPosition, 1, getUpdateTag());
    }
}
