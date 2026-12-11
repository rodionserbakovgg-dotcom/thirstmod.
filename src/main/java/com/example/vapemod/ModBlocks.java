package com.example.vapemod;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, VapeMod.MODID);

    public static final RegistryObject<Block> MIXER = BLOCKS.register("liquid_mixer",
            () -> new MachineBlock(AbstractBlock.Properties.of(Material.METAL).strength(2.5F).sound(SoundType.METAL).noOcclusion(),
                    MachineBlock.Kind.MIXER));
    public static final RegistryObject<Block> WORKBENCH = BLOCKS.register("vape_workbench",
            () -> new MachineBlock(AbstractBlock.Properties.of(Material.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(),
                    MachineBlock.Kind.WORKBENCH));
    public static final RegistryObject<Block> CHARGER = BLOCKS.register("vape_charger",
            () -> new MachineBlock(AbstractBlock.Properties.of(Material.METAL).strength(2.5F).sound(SoundType.METAL).noOcclusion(),
                    MachineBlock.Kind.CHARGER));
}
