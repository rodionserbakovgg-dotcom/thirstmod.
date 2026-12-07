package com.example.thirstmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ThirstMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("thirstmod", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.thirstmod"))
            .icon(() -> new ItemStack(ModItems.FLASK.get()))
            .displayItems((params, output) -> ModItems.ITEMS.getEntries().forEach(o -> output.accept(o.get())))
            .build());
}
