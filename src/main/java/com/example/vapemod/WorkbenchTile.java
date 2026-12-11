package com.example.vapemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;

import javax.annotation.Nullable;

/**
 * Вейп-верстак. Слева разборка: устройство (слот 0) -> детали (слоты 1-4).
 * Справа сборка: корпус (5), аккумулятор (6), койл (7), картридж или флакон (8) -> устройство (9).
 */
public class WorkbenchTile extends MachineTile implements ITickableTileEntity, INamedContainerProvider {
    public static final int D_IN = 0;
    public static final int A_SHELL = 5, A_BATT = 6, A_COIL = 7, A_TANK = 8, A_OUT = 9;

    public WorkbenchTile() {
        super(ModTiles.WORKBENCH.get(), 10);
    }

    @Override
    protected boolean isSlotValid(int slot, ItemStack stack) {
        switch (slot) {
            case D_IN: return stack.getItem() instanceof VapeItem;
            case A_SHELL: return stack.getItem() instanceof ShellItem;
            case A_BATT: return stack.getItem() instanceof BatteryItem;
            case A_COIL: return stack.getItem() instanceof CoilItem;
            case A_TANK: return stack.getItem() instanceof CartridgeItem || stack.getItem() instanceof VialItem;
            default: return false;
        }
    }

    @Override
    protected int slotLimit(int slot) {
        return 1;
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide || level.getGameTime() % 5 != 0) return;
        disassemble();
        assemble();
    }

    private void disassemble() {
        ItemStack d = inv.getStackInSlot(D_IN);
        if (d.isEmpty() || !(d.getItem() instanceof VapeItem)) return;
        for (int i = 1; i <= 4; i++) {
            if (!inv.getStackInSlot(i).isEmpty()) return;
        }
        VapeType type = ((VapeItem) d.getItem()).getType();

        ItemStack shell = new ItemStack(ModItems.SHELLS.get(type).get());
        VapeData.copyLook(d, shell);

        ItemStack battery = new ItemStack(ModItems.BATTERIES.get(VapeData.batteryTier(d)).get());
        VapeData.setEnergy(battery, VapeData.energy(d));

        ItemStack coil = new ItemStack(ModItems.COILS.get(VapeData.coilTier(d)).get());

        Flavor f = VapeData.flavor(d);
        int puffs = VapeData.puffs(d);
        ItemStack tank;
        if (type.refillable) {
            tank = new ItemStack(ModItems.CARTRIDGES.get(VapeData.tankTier(d)).get());
            VapeData.setLiquid(tank, f, puffs);
        } else if (f != null && puffs > 0) {
            tank = new ItemStack(ModItems.VIAL.get());
            VapeData.setLiquid(tank, f, puffs);
        } else {
            tank = new ItemStack(Items.GLASS_BOTTLE);
        }

        inv.setStackInSlot(1, shell);
        inv.setStackInSlot(2, battery);
        inv.setStackInSlot(3, coil);
        inv.setStackInSlot(4, tank);
        inv.setStackInSlot(D_IN, ItemStack.EMPTY);
    }

    private void assemble() {
        if (!inv.getStackInSlot(A_OUT).isEmpty()) return;
        ItemStack shell = inv.getStackInSlot(A_SHELL);
        ItemStack batt = inv.getStackInSlot(A_BATT);
        ItemStack coil = inv.getStackInSlot(A_COIL);
        ItemStack tank = inv.getStackInSlot(A_TANK);
        if (shell.isEmpty() || batt.isEmpty() || coil.isEmpty() || tank.isEmpty()) return;
        if (!(shell.getItem() instanceof ShellItem) || !(batt.getItem() instanceof BatteryItem)
                || !(coil.getItem() instanceof CoilItem)) return;

        VapeType type = ((ShellItem) shell.getItem()).getType();
        ItemStack dev = new ItemStack(ModItems.DEVICES.get(type).get());
        CompoundNBT t = dev.getOrCreateTag();

        if (type.refillable) {
            if (!(tank.getItem() instanceof CartridgeItem)) return;
            t.putInt(VapeData.TANK, ((CartridgeItem) tank.getItem()).getTier());
            VapeData.setLiquid(dev, VapeData.flavor(tank), VapeData.puffs(tank));
        } else {
            if (!(tank.getItem() instanceof VialItem) || VapeData.puffs(tank) <= 0 || VapeData.flavor(tank) == null) return;
            VapeData.setLiquid(dev, VapeData.flavor(tank), Math.min(VapeData.puffs(tank), VapeData.VIAL_CAPACITY));
        }
        int bt = ((BatteryItem) batt.getItem()).getTier();
        t.putInt(VapeData.BATTERY, bt);
        t.putInt(VapeData.COIL, ((CoilItem) coil.getItem()).getTier());
        VapeData.setEnergy(dev, Math.min(VapeData.energy(batt), BatteryItem.CAPACITY[bt]));
        VapeData.copyLook(shell, dev);

        inv.setStackInSlot(A_SHELL, ItemStack.EMPTY);
        inv.setStackInSlot(A_BATT, ItemStack.EMPTY);
        inv.setStackInSlot(A_COIL, ItemStack.EMPTY);
        inv.setStackInSlot(A_TANK, ItemStack.EMPTY);
        inv.setStackInSlot(A_OUT, dev);
    }

    @Nullable
    @Override
    public Container createMenu(int id, PlayerInventory playerInv, PlayerEntity player) {
        return new WorkbenchContainer(id, playerInv, this);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        return super.save(tag);
    }
}
