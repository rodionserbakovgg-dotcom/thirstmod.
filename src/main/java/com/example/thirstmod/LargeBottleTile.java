package com.example.thirstmod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

public class LargeBottleTile extends TankTileBase {
    public static final int CAPACITY = 8;

    private DrinkType drink;
    private int units;

    public LargeBottleTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LARGE_BOTTLE.get(), pos, state, 2);
    }

    @Override public int getMode() { return 0; }
    @Override public DrinkType displayDrink() { return units > 0 ? drink : null; }
    @Override public int displayUnits() { return units; }

    @Override public DrinkType getDrink() { return units > 0 ? drink : null; }
    @Override public int getUnits() { return units; }
    @Override public int getCapacity() { return CAPACITY; }
    @Override public int getFree() { return CAPACITY - units; }

    @Override
    public boolean canAccept(DrinkType d) {
        if (units == 0 || drink == null || drink == d) return true;
        return drink.isWater() && d.isWater();
    }

    @Override
    public int fill(DrinkType d, int amount) {
        int acc = Math.min(getFree(), amount);
        if (acc <= 0 || !canAccept(d)) return 0;
        if (units == 0 || drink == null) drink = d;
        else if (drink != d) drink = DrinkType.mixWater(drink, d);
        units += acc;
        changed();
        return acc;
    }

    @Override
    public int drain(int amount) {
        int got = Math.min(amount, units);
        if (got <= 0) return 0;
        units -= got;
        if (units == 0) drink = null;
        changed();
        return got;
    }

    @Override
    public int getLiquidColor() {
        return drink == null ? 0xFFFFFF : drink.color;
    }

    public Component statusMessage() {
        if (units <= 0 || drink == null) return Component.translatable("message.thirstmod.tank_empty");
        return Component.translatable("message.thirstmod.tank", Component.translatable(drink.translationKey()), units, CAPACITY);
    }

    /** Синхронизировать состояние блока (уровень жидкости) и клиента. */
    public void changed() {
        setChanged();
        if (level == null || level.isClientSide) return;
        BlockState s = getBlockState();
        int fill = units == 0 ? 0 : (units <= 4 ? 1 : 2);
        if (s.getValue(LargeBottleBlock.FILL) != fill) {
            level.setBlock(worldPosition, s.setValue(LargeBottleBlock.FILL, fill), 3);
        } else {
            level.sendBlockUpdated(worldPosition, s, s, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (units > 0 && drink != null) {
            tag.putString("Drink", drink.id);
            tag.putInt("Units", units);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        drink = tag.contains("Drink") ? DrinkType.byId(tag.getString("Drink")) : null;
        units = drink == null ? 0 : tag.getInt("Units");
    }
}
