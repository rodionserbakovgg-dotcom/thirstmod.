package com.example.vapemod;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;

public class ModTab extends ItemGroup {
    public static final ModTab INSTANCE = new ModTab();

    private ModTab() {
        super("vapemod");
    }

    @Override
    public ItemStack makeIcon() {
        return new ItemStack(ModItems.DEVICES.get(VapeType.ASHKA).get());
    }
}
