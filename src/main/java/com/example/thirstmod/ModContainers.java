package com.example.thirstmod;

import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModContainers {
    public static final DeferredRegister<ContainerType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.CONTAINERS, ThirstMod.MODID);

    public static final RegistryObject<ContainerType<TankContainer>> TANK =
            CONTAINERS.register("tank", () -> IForgeContainerType.create(TankContainer::new));
    public static final RegistryObject<ContainerType<PurifierContainer>> PURIFIER =
            CONTAINERS.register("purifier", () -> IForgeContainerType.create(PurifierContainer::new));
}
