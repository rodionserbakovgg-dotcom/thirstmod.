package com.example.thirstmod;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ThirstMod.MODID);

    public static final RegistryObject<BlockEntityType<PurifierTile>> PURIFIER = TILES.register("water_purifier",
            () -> BlockEntityType.Builder.of(PurifierTile::new, ModBlocks.PURIFIER.get()).build(null));
    public static final RegistryObject<BlockEntityType<StationTile>> STATION = TILES.register("station",
            () -> BlockEntityType.Builder.of(StationTile::new, ModBlocks.KETTLE.get(), ModBlocks.BARREL.get(), ModBlocks.JUICER.get()).build(null));
    public static final RegistryObject<BlockEntityType<LargeBottleTile>> LARGE_BOTTLE = TILES.register("large_bottle",
            () -> BlockEntityType.Builder.of(LargeBottleTile::new, ModBlocks.LARGE_BOTTLE.get()).build(null));
}
