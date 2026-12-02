package com.example.thirstmod;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

import javax.annotation.Nullable;

public class LargeBottleTile extends TileEntity implements ITank, ITinted {
    public static final int CAPACITY = 8;

    private DrinkType drink;
    private int units;

    public LargeBottleTile() {
        super(ModTiles.LARGE_BOTTLE.get());
    }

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
        else if (drink != d) drink = DrinkType.DIRTY_WATER;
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

    public ITextComponent statusMessage() {
        if (units <= 0 || drink == null) return new TranslationTextComponent("message.thirstmod.tank_empty");
        return new TranslationTextComponent("message.thirstmod.tank",
                new TranslationTextComponent(drink.translationKey()), units, CAPACITY);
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
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        if (units > 0 && drink != null) {
            tag.putString("Drink", drink.id);
            tag.putInt("Units", units);
        }
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        drink = tag.contains("Drink") ? DrinkType.byId(tag.getString("Drink")) : null;
        units = drink == null ? 0 : tag.getInt("Units");
    }

    @Nullable
    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(worldPosition, 1, getUpdateTag());
    }
}
