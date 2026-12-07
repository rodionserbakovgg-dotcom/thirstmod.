package com.example.thirstmod;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ThirstMod.MODID);

    private static BlockBehaviour.Properties metal(float hardness) {
        return BlockBehaviour.Properties.of().strength(hardness).sound(SoundType.METAL).noOcclusion();
    }

    public static final RegistryObject<Block> PURIFIER = BLOCKS.register("water_purifier",
            () -> new PurifierBlock(metal(3.0F)));
    public static final RegistryObject<Block> KETTLE = BLOCKS.register("kettle",
            () -> new StationBlock(metal(2.0F), StationMode.KETTLE));
    public static final RegistryObject<Block> JUICER = BLOCKS.register("juicer",
            () -> new StationBlock(metal(2.0F), StationMode.JUICER));
    public static final RegistryObject<Block> BARREL = BLOCKS.register("fermentation_barrel",
            () -> new StationBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion(), StationMode.BARREL));
    public static final RegistryObject<Block> LARGE_BOTTLE = BLOCKS.register("large_bottle",
            () -> new LargeBottleBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.GLASS).noOcclusion()));
}
