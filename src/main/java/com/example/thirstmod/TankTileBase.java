package com.example.thirstmod;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.IIntArray;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Общая основа блоков-ёмкостей (бутыль, котёл, бочка, соковыжималка).
 * Слот 0 - "налить" (контейнер опустошается в ёмкость), слот 1 - "набрать" (пустой контейнер наполняется),
 * слот 2 (у станций) - ингредиент.
 */
public abstract class TankTileBase extends TileEntity implements ITickableTileEntity, ITank, ITinted, INamedContainerProvider {
    public final ItemStackHandler inv;

    protected TankTileBase(TileEntityType<?> type, int slots) {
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
                return slot < 2 ? 1 : 64;
            }
        };
    }

    protected boolean isSlotValid(int slot, ItemStack stack) {
        return slot < 2 && LiquidUtil.isContainerItem(stack);
    }

    /** 0 - бутыль, 1 - котёл, 2 - бочка, 3 - соковыжималка. */
    public abstract int getMode();

    public abstract DrinkType displayDrink();

    public abstract int displayUnits();

    public int getProgressPercent() {
        return 0;
    }

    public boolean isHeated() {
        return false;
    }

    public final IIntArray data = new IIntArray() {
        @Override
        public int get(int index) {
            switch (index) {
                case 0: {
                    DrinkType d = displayDrink();
                    return d == null ? -1 : d.ordinal();
                }
                case 1:
                    return displayUnits();
                case 2:
                    return getCapacity();
                case 3:
                    return getProgressPercent();
                case 4:
                    return isHeated() ? 1 : 0;
                default:
                    return 0;
            }
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 5;
        }
    };

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        if (level.getGameTime() % 4 == 0) processSlots();
        tickMachine();
    }

    protected void processSlots() {
        ItemStack in = inv.getStackInSlot(0);
        if (!in.isEmpty()) {
            ItemStack r = LiquidUtil.pourStack(this, in);
            if (r != null) inv.setStackInSlot(0, r);
        }
        ItemStack out = inv.getStackInSlot(1);
        if (!out.isEmpty()) {
            ItemStack r = LiquidUtil.fillStack(this, out);
            if (r != null) inv.setStackInSlot(1, r);
        }
    }

    protected void tickMachine() {}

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
        return new TankContainer(id, playerInv, this, data);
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

    @Nullable
    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(worldPosition, 1, getUpdateTag());
    }
}
