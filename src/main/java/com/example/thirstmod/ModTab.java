package com.example.thirstmod;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;

public class ModTab extends ItemGroup {
    public static final ModTab INSTANCE = new ModTab();

    private ModTab() {
        super("thirstmod");
    }

    @Override
    public ItemStack makeIcon() {
        return new ItemStack(ModItems.FLASK.get());
    }
}
