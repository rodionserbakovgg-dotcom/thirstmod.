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

/** Испаритель (койл): чем лучше материал, тем сильнее лечит затяжка. */
public class CoilItem extends Item {
    public static final float[] MULT = {1.0F, 1.5F, 2.0F};

    private final int tier;

    public CoilItem(Properties props, int tier) {
        super(props);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.vapemod.coil_power", MULT[tier]).withStyle(TextFormatting.GRAY));
    }
}
