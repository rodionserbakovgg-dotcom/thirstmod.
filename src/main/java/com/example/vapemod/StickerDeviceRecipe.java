package com.example.vapemod;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Нанесение принта: устройство (или корпус) + наклейка. */
public class StickerDeviceRecipe extends SpecialRecipe {
    public StickerDeviceRecipe(ResourceLocation id) {
        super(id);
    }

    private static boolean isTarget(ItemStack s) {
        return s.getItem() instanceof VapeItem || s.getItem() instanceof ShellItem;
    }

    @Override
    public boolean matches(CraftingInventory inv, World world) {
        int targets = 0;
        int stickers = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (isTarget(s)) targets++;
            else if (s.getItem() instanceof StickerItem) stickers++;
            else return false;
        }
        return targets == 1 && stickers == 1;
    }

    @Override
    public ItemStack assemble(CraftingInventory inv) {
        ItemStack target = ItemStack.EMPTY;
        Print print = null;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (isTarget(s)) target = s;
            else if (s.getItem() instanceof StickerItem) print = ((StickerItem) s.getItem()).getPrint();
        }
        if (target.isEmpty() || print == null) return ItemStack.EMPTY;
        ItemStack out = target.copy();
        out.setCount(1);
        VapeData.setPrint(out, print.index());
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return w * h >= 2;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return ModRecipes.STICKER_DEVICE.get();
    }
}
