package com.example.vapemod;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(VapeMod.MODID)
public class VapeMod {
    public static final String MODID = "vapemod";

    public VapeMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, VapeConfig.SPEC);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModTiles.TILES.register(bus);
        ModContainers.CONTAINERS.register(bus);
        ModRecipes.SERIALIZERS.register(bus);
        ModParticles.PARTICLES.register(bus);
        VapeNetwork.register();
    }
}
