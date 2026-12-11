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

/** Корпус устройства. Запоминает цвет и принт. */
public class ShellItem extends Item {
    private final VapeType type;

    public ShellItem(Properties props, VapeType type) {
        super(props);
        this.type = type;
    }

    public VapeType getType() {
        return type;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent(type.refillable ? "tooltip.vapemod.shell_refillable" : "tooltip.vapemod.shell_disposable")
                .withStyle(TextFormatting.GRAY));
        Print p = Print.byIndex(VapeData.print(stack));
        if (p != null) {
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.print", new TranslationTextComponent(p.translationKey()))
                    .withStyle(TextFormatting.GRAY));
        }
    }
}
