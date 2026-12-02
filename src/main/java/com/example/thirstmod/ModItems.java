package com.example.thirstmod;

import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ThirstMod.MODID);

    private static Item.Properties props() {
        return new Item.Properties().tab(ModTab.INSTANCE);
    }

    public static final RegistryObject<Item> MUG = ITEMS.register("mug", () -> new MugItem(props()));
    public static final RegistryObject<Item> FLASK = ITEMS.register("flask", () -> new FlaskItem(props().stacksTo(1), 4));
    public static final RegistryObject<Item> LARGE_FLASK = ITEMS.register("large_flask", () -> new FlaskItem(props().stacksTo(1), 8));
    public static final RegistryObject<Item> PURIFIED_WATER_BOTTLE = ITEMS.register("purified_water_bottle",
            () -> new CleanBottleItem(props().stacksTo(16)));

    public static final RegistryObject<Item> PURIFIER_ITEM = ITEMS.register("water_purifier",
            () -> new BlockItem(ModBlocks.PURIFIER.get(), props()));
    public static final RegistryObject<Item> KETTLE_ITEM = ITEMS.register("kettle",
            () -> new BlockItem(ModBlocks.KETTLE.get(), props()));
    public static final RegistryObject<Item> BARREL_ITEM = ITEMS.register("fermentation_barrel",
            () -> new BlockItem(ModBlocks.BARREL.get(), props()));
    public static final RegistryObject<Item> LARGE_BOTTLE_ITEM = ITEMS.register("large_bottle",
            () -> new BlockItem(ModBlocks.LARGE_BOTTLE.get(), props().stacksTo(16)));
}
