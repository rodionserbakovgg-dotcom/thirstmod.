package com.example.thirstmod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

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
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(good ? "tooltip.thirstmod.filter_good" : "tooltip.thirstmod.filter_poor")
                .withStyle(ChatFormatting.GRAY));
    }
}
