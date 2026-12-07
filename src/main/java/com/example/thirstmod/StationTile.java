package com.example.thirstmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Котёл (на огне), бочка (брожение) и соковыжималка. Режим зависит от блока. */
public class StationTile extends TankTileBase {
    public static final int CAPACITY = 4;
    private static final int BOIL_TICKS = 100;

    private int units;
    private DrinkType water;
    private DrinkType recipe;
    private int progress;
    private int total;
    private boolean ready;
    private boolean heated;

    public StationTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STATION.get(), pos, state, 4);
    }

    public StationMode getStationMode() {
        Block b = getBlockState().getBlock();
        return b instanceof StationBlock sb ? sb.getMode() : StationMode.KETTLE;
    }

    @Override public int getMode() { return getStationMode().id; }

    @Override
    protected boolean isSlotValid(int slot, ItemStack stack) {
        if (slot < 2) return LiquidUtil.isContainerItem(stack);
        if (slot == 3) return stack.getItem() == Items.SUGAR;
        return getStationMode().recipeFor(stack) != null;
    }

    private static boolean isHeatSource(BlockState s) {
        Block b = s.getBlock();
        if (b == Blocks.MAGMA_BLOCK || b == Blocks.LAVA || b == Blocks.FIRE || b == Blocks.SOUL_FIRE) return true;
        if (b instanceof CampfireBlock) return s.getValue(CampfireBlock.LIT);
        if (b instanceof AbstractFurnaceBlock) return s.getValue(AbstractFurnaceBlock.LIT);
        return false;
    }

    public DrinkType currentDrink() {
        if (units <= 0) return null;
        if (recipe != null) return ready ? recipe : null;
        return water;
    }

    // ---------- отображение ----------
    @Override
    public DrinkType displayDrink() {
        if (units <= 0) return null;
        return recipe != null ? recipe : water;
    }

    @Override public int displayUnits() { return units; }

    @Override
    public int getProgressPercent() {
        if (recipe != null) return ready ? 100 : (total > 0 ? progress * 100 / total : 0);
        if (getStationMode() == StationMode.KETTLE && water == DrinkType.DIRTY_WATER && progress > 0) {
            return progress * 100 / BOIL_TICKS;
        }
        return 0;
    }

    @Override public boolean isHeated() { return heated; }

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
        water = (units == 0 || water == null) ? d : DrinkType.mixWater(water, d);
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
            water = null;
            progress = 0;
            total = 0;
        }
        sync();
        return got;
    }

    @Override
    public int getLiquidColor() {
        DrinkType d = displayDrink();
        return d == null ? 0xFFFFFF : d.color;
    }

    // ---------- работа ----------
    @Override
    protected void tickMachine() {
        StationMode mode = getStationMode();
        if (mode.needsHeat && level.getGameTime() % 10 == 0) {
            boolean h = isHeatSource(level.getBlockState(worldPosition.below()));
            if (h != heated) heated = h;
        }
        if (units <= 0) return;

        // ингредиент из слота 2 запускает рецепт
        if (recipe == null) {
            ItemStack ing = inv.getStackInSlot(2);
            if (!ing.isEmpty()) {
                DrinkType r = mode.recipeFor(ing);
                ItemStack sugar = inv.getStackInSlot(3);
                boolean hasSugar = !sugar.isEmpty() && sugar.getItem() == Items.SUGAR;
                boolean sugarOk = mode != StationMode.BARREL || hasSugar;
                if (r != null && sugarOk) {
                    if (hasSugar) {
                        sugar.shrink(1);
                        inv.setStackInSlot(3, sugar.isEmpty() ? ItemStack.EMPTY : sugar);
                        // в котле и соковыжималке сахар необязателен и даёт лишнюю порцию
                        if (mode != StationMode.BARREL && units < CAPACITY) units++;
                    }
                    boolean honey = ing.getItem() == Items.HONEY_BOTTLE;
                    ing.shrink(1);
                    inv.setStackInSlot(2, ing.isEmpty() ? ItemStack.EMPTY : ing);
                    if (honey) Block.popResource(level, worldPosition.above(), new ItemStack(Items.GLASS_BOTTLE));
                    recipe = r;
                    ready = false;
                    progress = 0;
                    total = mode.seconds(r) * 20;
                    sync();
                }
            }
        }

        boolean canRun = !mode.needsHeat || heated;
        if (recipe != null && !ready) {
            if (canRun) {
                progress++;
                if (progress >= total) {
                    ready = true;
                    sync();
                }
            }
        } else if (recipe == null && mode == StationMode.KETTLE && water == DrinkType.DIRTY_WATER && canRun) {
            progress++;
            if (progress >= BOIL_TICKS) {
                progress = 0;
                water = DrinkType.POOR_WATER; // кипячение убирает микробы, но не примеси
                sync();
            }
        }

        if (mode == StationMode.KETTLE && canRun && level.getGameTime() % 15 == 0 && level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CLOUD,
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
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Units", units);
        if (water != null) tag.putString("Water", water.id);
        if (recipe != null) tag.putString("Recipe", recipe.id);
        tag.putInt("Progress", progress);
        tag.putInt("Total", total);
        tag.putBoolean("Ready", ready);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        units = tag.getInt("Units");
        water = tag.contains("Water") ? DrinkType.byId(tag.getString("Water")) : null;
        recipe = tag.contains("Recipe") ? DrinkType.byId(tag.getString("Recipe")) : null;
        progress = tag.getInt("Progress");
        total = tag.getInt("Total");
        ready = tag.getBoolean("Ready");
    }
}
