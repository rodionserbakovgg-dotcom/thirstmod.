package com.example.thirstmod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Общая основа блоков-ёмкостей (бутыль, котёл, бочка, соковыжималка).
 * Слот 0 - вода ("налить"), слот 1 - "набрать" напиток, слот 2 - ингредиент, слот 3 - сахар.
 */
public abstract class TankTileBase extends BlockEntity implements ITank, ITinted, MenuProvider {
    public final ItemStackHandler inv;

    protected TankTileBase(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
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

    public final ContainerData data = new ContainerData() {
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
        return new TankMenu(id, playerInv, this, data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inv", inv.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inv.deserializeNBT(tag.getCompound("Inv"));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
