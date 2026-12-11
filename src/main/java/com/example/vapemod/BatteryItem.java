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

/** Аккумулятор для устройств. Три уровня ёмкости. */
public class BatteryItem extends Item {
    public static final int[] CAPACITY = {100, 300, 600};

    private final int tier;

    public BatteryItem(Properties props, int tier) {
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
    public boolean showDurabilityBar(ItemStack stack) {
        return VapeData.energy(stack) < capacity();
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1.0D - (double) VapeData.energy(stack) / capacity();
    }

    @Override
    public int getRGBDurabilityForDisplay(ItemStack stack) {
        return 0x3FD0FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.vapemod.charge", VapeData.energy(stack), capacity())
                .withStyle(TextFormatting.AQUA));
    }
}
