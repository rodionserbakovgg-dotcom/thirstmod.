package com.example.vapemod;

import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModContainers {
    public static final DeferredRegister<ContainerType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.CONTAINERS, VapeMod.MODID);

    public static final RegistryObject<ContainerType<MixerContainer>> MIXER =
            CONTAINERS.register("liquid_mixer", () -> IForgeContainerType.create(MixerContainer::new));
    public static final RegistryObject<ContainerType<WorkbenchContainer>> WORKBENCH =
            CONTAINERS.register("vape_workbench", () -> IForgeContainerType.create(WorkbenchContainer::new));
    public static final RegistryObject<ContainerType<ChargerContainer>> CHARGER =
            CONTAINERS.register("vape_charger", () -> IForgeContainerType.create(ChargerContainer::new));
}
