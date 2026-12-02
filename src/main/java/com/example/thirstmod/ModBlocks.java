package com.example.thirstmod;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ThirstMod.MODID);

    public static final RegistryObject<Block> PURIFIER = BLOCKS.register("water_purifier",
            () -> new PurifierBlock(AbstractBlock.Properties.of(Material.METAL).strength(3.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> KETTLE = BLOCKS.register("kettle",
            () -> new StationBlock(AbstractBlock.Properties.of(Material.METAL).strength(2.0F).sound(SoundType.METAL).noOcclusion(), false));
    public static final RegistryObject<Block> BARREL = BLOCKS.register("fermentation_barrel",
            () -> new StationBlock(AbstractBlock.Properties.of(Material.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(), true));
    public static final RegistryObject<Block> LARGE_BOTTLE = BLOCKS.register("large_bottle",
            () -> new LargeBottleBlock(AbstractBlock.Properties.of(Material.GLASS).strength(0.5F).sound(SoundType.GLASS).noOcclusion()));
}
