package com.example.vapemod;

import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModTiles {
    public static final DeferredRegister<TileEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, VapeMod.MODID);

    public static final RegistryObject<TileEntityType<MixerTile>> MIXER = TILES.register("liquid_mixer",
            () -> TileEntityType.Builder.of(MixerTile::new, ModBlocks.MIXER.get()).build(null));
    public static final RegistryObject<TileEntityType<WorkbenchTile>> WORKBENCH = TILES.register("vape_workbench",
            () -> TileEntityType.Builder.of(WorkbenchTile::new, ModBlocks.WORKBENCH.get()).build(null));
    public static final RegistryObject<TileEntityType<ChargerTile>> CHARGER = TILES.register("vape_charger",
            () -> TileEntityType.Builder.of(ChargerTile::new, ModBlocks.CHARGER.get()).build(null));
}
