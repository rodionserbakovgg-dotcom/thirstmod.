package com.example.vapemod;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Перекраска устройства или корпуса красителями (цвета смешиваются). */
public class DyeDeviceRecipe extends SpecialRecipe {
    public DyeDeviceRecipe(ResourceLocation id) {
        super(id);
    }

    private static boolean isTarget(ItemStack s) {
        return s.getItem() instanceof VapeItem || s.getItem() instanceof ShellItem;
    }

    @Override
    public boolean matches(CraftingInventory inv, World world) {
        int targets = 0;
        int dyes = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (isTarget(s)) targets++;
            else if (s.getItem() instanceof DyeItem) dyes++;
            else return false;
        }
        return targets == 1 && dyes > 0;
    }

    @Override
    public ItemStack assemble(CraftingInventory inv) {
        ItemStack target = ItemStack.EMPTY;
        int r = 0, g = 0, b = 0, n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (isTarget(s)) {
                target = s;
            } else if (s.getItem() instanceof DyeItem) {
                int c = ((DyeItem) s.getItem()).getDyeColor().getFireworkColor();
                r += (c >> 16) & 255;
                g += (c >> 8) & 255;
                b += c & 255;
                n++;
            }
        }
        if (target.isEmpty() || n == 0) return ItemStack.EMPTY;
        ItemStack out = target.copy();
        out.setCount(1);
        VapeData.setColor(out, ((r / n) << 16) | ((g / n) << 8) | (b / n));
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return w * h >= 2;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return ModRecipes.DYE_DEVICE.get();
    }
}
