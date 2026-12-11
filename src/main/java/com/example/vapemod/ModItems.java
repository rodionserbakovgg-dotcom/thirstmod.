package com.example.vapemod;

import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VapeMod.MODID);

    private static Item.Properties props() {
        return new Item.Properties().tab(ModTab.INSTANCE);
    }

    public static final Map<VapeType, RegistryObject<Item>> DEVICES = new EnumMap<>(VapeType.class);
    public static final Map<VapeType, RegistryObject<Item>> SHELLS = new EnumMap<>(VapeType.class);
    public static final Map<Print, RegistryObject<Item>> STICKERS = new EnumMap<>(Print.class);
    public static final List<RegistryObject<Item>> BATTERIES = new ArrayList<>();
    public static final List<RegistryObject<Item>> COILS = new ArrayList<>();
    public static final List<RegistryObject<Item>> CARTRIDGES = new ArrayList<>();

    public static final RegistryObject<Item> VIAL = ITEMS.register("eliquid_vial", () -> new VialItem(props().stacksTo(16)));

    static {
        for (VapeType t : VapeType.values()) {
            final VapeType type = t;
            DEVICES.put(t, ITEMS.register(t.itemId(), () -> new VapeItem(props().stacksTo(1), type)));
            SHELLS.put(t, ITEMS.register(t.shellId(), () -> new ShellItem(props().stacksTo(1), type)));
        }
        String[] batt = {"battery_small", "battery_medium", "battery_large"};
        String[] coil = {"coil_iron", "coil_gold", "coil_diamond"};
        String[] cart = {"cartridge_small", "cartridge_medium", "cartridge_large"};
        for (int i = 0; i < 3; i++) {
            final int tier = i;
            BATTERIES.add(ITEMS.register(batt[i], () -> new BatteryItem(props().stacksTo(16), tier)));
            COILS.add(ITEMS.register(coil[i], () -> new CoilItem(props().stacksTo(16), tier)));
            CARTRIDGES.add(ITEMS.register(cart[i], () -> new CartridgeItem(props().stacksTo(16), tier)));
        }
        for (Print p : Print.values()) {
            final Print print = p;
            STICKERS.put(p, ITEMS.register("sticker_" + p.id, () -> new StickerItem(props(), print)));
        }
    }

    public static final RegistryObject<Item> MIXER_ITEM = ITEMS.register("liquid_mixer",
            () -> new BlockItem(ModBlocks.MIXER.get(), props()));
    public static final RegistryObject<Item> WORKBENCH_ITEM = ITEMS.register("vape_workbench",
            () -> new BlockItem(ModBlocks.WORKBENCH.get(), props()));
    public static final RegistryObject<Item> CHARGER_ITEM = ITEMS.register("vape_charger",
            () -> new BlockItem(ModBlocks.CHARGER.get(), props()));
}
