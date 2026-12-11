package com.example.vapemod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Картридж (бак) для заправляемых устройств. Хранит жижу. */
public class CartridgeItem extends Item {
    public static final int[] CAPACITY = {10, 20, 40};

    private final int tier;

    public CartridgeItem(Properties props, int tier) {
        super(props);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    public int capacity() {
        return CAPACITY[tier];
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        Flavor f = VapeData.flavor(stack);
        if (f != null) {
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.flavor", new TranslationTextComponent(f.translationKey()))
                    .withStyle(TextFormatting.GRAY));
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.puffs", VapeData.puffs(stack), capacity())
                    .withStyle(TextFormatting.GRAY));
        } else {
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.tank_empty", capacity()).withStyle(TextFormatting.GRAY));
        }
    }
}
