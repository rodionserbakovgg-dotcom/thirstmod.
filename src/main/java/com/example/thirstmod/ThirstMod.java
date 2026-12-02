package com.example.thirstmod;

import com.example.thirstmod.network.PacketHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.api.distmarker.Dist;

@Mod(ThirstMod.MODID)
public class ThirstMod {
    public static final String MODID = "thirstmod";

    public ThirstMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ThirstConfig.SPEC);
        PacketHandler.register();
        MinecraftForge.EVENT_BUS.register(new ThirstEvents());
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(new ClientEvents()));
    }
}
