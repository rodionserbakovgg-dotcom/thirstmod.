package com.example.thirstmod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Фильтр для очистителя: хороший даёт чистую воду, плохой - слабо очищенную. */
public class FilterItem extends Item {
    private final boolean good;

    public FilterItem(Properties props, boolean good) {
        super(props);
        this.good = good;
    }

    public boolean isGood() {
        return good;
    }

    public DrinkType result() {
        return good ? DrinkType.CLEAN_WATER : DrinkType.POOR_WATER;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent(good ? "tooltip.thirstmod.filter_good" : "tooltip.thirstmod.filter_poor")
                .withStyle(TextFormatting.GRAY));
    }
}
