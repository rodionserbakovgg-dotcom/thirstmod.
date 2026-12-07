package com.example.thirstmod;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Регистрация клиентской части: экраны меню, шкала жажды, оттенки жидкостей, варианты моделей. */
@Mod.EventBusSubscriber(modid = ThirstMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.TANK.get(), TankScreen::new);
            MenuScreens.register(ModMenus.PURIFIER.get(), PurifierScreen::new);

            ResourceLocation filled = new ResourceLocation(ThirstMod.MODID, "filled");
            ItemProperties.register(ModItems.MUG.get(), filled,
                    (stack, level, entity, seed) -> LiquidUtil.getDrink(stack) != null ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.FLASK.get(), filled,
                    (stack, level, entity, seed) -> LiquidUtil.getDrink(stack) != null && LiquidUtil.getSips(stack) > 0 ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.LARGE_FLASK.get(), filled,
                    (stack, level, entity, seed) -> LiquidUtil.getDrink(stack) != null && LiquidUtil.getSips(stack) > 0 ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.LARGE_BOTTLE_ITEM.get(), filled,
                    (stack, level, entity, seed) -> stack.getTagElement("BlockEntityTag") != null ? 1.0F : 0.0F);
        });
    }

    @SubscribeEvent
    public static void onOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "thirst", new ThirstOverlay());
    }

    @SubscribeEvent
    public static void onTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(DropsTooltip.class, ClientDropsTooltip::new);
    }

    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        // жидкость в бутыли / котле / соковыжималке красится в цвет напитка
        event.register((state, level, pos, tint) -> {
            if (tint == 0 && level != null && pos != null) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof ITinted tinted) return tinted.getLiquidColor();
            }
            return 0xFFFFFF;
        }, ModBlocks.LARGE_BOTTLE.get(), ModBlocks.KETTLE.get(), ModBlocks.JUICER.get());

        // вода в очистителе - ванильный цвет воды
        event.register((state, level, pos, tint) -> 0x3F76E4, ModBlocks.PURIFIER.get());
    }

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        // слой 1 у кружки и фляг - жидкость
        event.register((stack, tint) -> {
            if (tint == 1) {
                DrinkType d = LiquidUtil.getDrink(stack);
                if (d != null) return d.color;
            }
            return 0xFFFFFF;
        }, ModItems.MUG.get(), ModItems.FLASK.get(), ModItems.LARGE_FLASK.get());

        // ванильная бутылка: слой 0 - жидкость нужного цвета
        event.register((stack, tint) -> tint == 0 ? DrinkType.CLEAN_WATER.color : 0xFFFFFF,
                ModItems.PURIFIED_WATER_BOTTLE.get());
        event.register((stack, tint) -> tint == 0 ? DrinkType.POOR_WATER.color : 0xFFFFFF,
                ModItems.FILTERED_WATER_BOTTLE.get());

        // большая бутыль: цвет из сохранённого содержимого
        event.register((stack, tint) -> {
            if (tint == 0) {
                CompoundTag t = stack.getTagElement("BlockEntityTag");
                if (t != null) {
                    DrinkType d = DrinkType.byId(t.getString("Drink"));
                    if (d != null) return d.color;
                }
            }
            return 0xFFFFFF;
        }, ModItems.LARGE_BOTTLE_ITEM.get());
    }
}
