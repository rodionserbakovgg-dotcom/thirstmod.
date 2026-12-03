package com.example.thirstmod;

import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModTiles {
    public static final DeferredRegister<TileEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, ThirstMod.MODID);

    public static final RegistryObject<TileEntityType<PurifierTile>> PURIFIER = TILES.register("water_purifier",
            () -> TileEntityType.Builder.of(PurifierTile::new, ModBlocks.PURIFIER.get()).build(null));
    public static final RegistryObject<TileEntityType<StationTile>> STATION = TILES.register("station",
            () -> TileEntityType.Builder.of(StationTile::new, ModBlocks.KETTLE.get(), ModBlocks.BARREL.get(), ModBlocks.JUICER.get()).build(null));
    public static final RegistryObject<TileEntityType<LargeBottleTile>> LARGE_BOTTLE = TILES.register("large_bottle",
            () -> TileEntityType.Builder.of(LargeBottleTile::new, ModBlocks.LARGE_BOTTLE.get()).build(null));
}
