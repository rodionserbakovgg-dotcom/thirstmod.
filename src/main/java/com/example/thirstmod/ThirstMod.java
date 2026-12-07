package com.example.thirstmod;

import com.example.thirstmod.network.PacketHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ThirstMod.MODID)
public class ThirstMod {
    public static final String MODID = "thirstmod";

    public ThirstMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ThirstConfig.SPEC);
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.TILES.register(bus);
        ModEffects.EFFECTS.register(bus);
        ModMenus.MENUS.register(bus);
        ModTab.TABS.register(bus);
        PacketHandler.register();
        MinecraftForge.EVENT_BUS.register(new ThirstEvents());
    }
}
