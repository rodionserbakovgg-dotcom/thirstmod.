package com.example.thirstmod;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ThirstMod.MODID);

    public static final RegistryObject<MenuType<TankMenu>> TANK =
            MENUS.register("tank", () -> IForgeMenuType.create(TankMenu::new));
    public static final RegistryObject<MenuType<PurifierMenu>> PURIFIER =
            MENUS.register("purifier", () -> IForgeMenuType.create(PurifierMenu::new));
}
