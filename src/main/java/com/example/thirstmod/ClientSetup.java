package com.example.thirstmod;

import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Регистрация клиентской части: экраны меню, прозрачность блоков, оттенки жидкостей, варианты моделей. */
@Mod.EventBusSubscriber(modid = ThirstMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ScreenManager.register(ModContainers.TANK.get(), TankScreen::new);
            ScreenManager.register(ModContainers.PURIFIER.get(), PurifierScreen::new);

            RenderTypeLookup.setRenderLayer(ModBlocks.PURIFIER.get(), RenderType.translucent());
            RenderTypeLookup.setRenderLayer(ModBlocks.KETTLE.get(), RenderType.translucent());
            RenderTypeLookup.setRenderLayer(ModBlocks.JUICER.get(), RenderType.translucent());
            RenderTypeLookup.setRenderLayer(ModBlocks.LARGE_BOTTLE.get(), RenderType.translucent());

            ResourceLocation filled = new ResourceLocation(ThirstMod.MODID, "filled");
            ItemModelsProperties.register(ModItems.MUG.get(), filled,
                    (stack, world, entity) -> LiquidUtil.getDrink(stack) != null ? 1.0F : 0.0F);
            ItemModelsProperties.register(ModItems.FLASK.get(), filled,
                    (stack, world, entity) -> LiquidUtil.getDrink(stack) != null && LiquidUtil.getSips(stack) > 0 ? 1.0F : 0.0F);
            ItemModelsProperties.register(ModItems.LARGE_FLASK.get(), filled,
                    (stack, world, entity) -> LiquidUtil.getDrink(stack) != null && LiquidUtil.getSips(stack) > 0 ? 1.0F : 0.0F);
            ItemModelsProperties.register(ModItems.LARGE_BOTTLE_ITEM.get(), filled,
                    (stack, world, entity) -> stack.getTagElement("BlockEntityTag") != null ? 1.0F : 0.0F);
        });
    }

    @SubscribeEvent
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        // жидкость в бутыли / котле / соковыжималке красится в цвет напитка
        event.getBlockColors().register((state, world, pos, tint) -> {
            if (tint == 0 && world != null && pos != null) {
                TileEntity te = world.getBlockEntity(pos);
                if (te instanceof ITinted) return ((ITinted) te).getLiquidColor();
            }
            return 0xFFFFFF;
        }, ModBlocks.LARGE_BOTTLE.get(), ModBlocks.KETTLE.get(), ModBlocks.JUICER.get());

        // вода в очистителе - ванильный цвет воды
        event.getBlockColors().register((state, world, pos, tint) -> 0x3F76E4, ModBlocks.PURIFIER.get());
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        // слой 1 у кружки и фляг - жидкость
        event.getItemColors().register((stack, tint) -> {
            if (tint == 1) {
                DrinkType d = LiquidUtil.getDrink(stack);
                if (d != null) return d.color;
            }
            return 0xFFFFFF;
        }, ModItems.MUG.get(), ModItems.FLASK.get(), ModItems.LARGE_FLASK.get());

        // ванильная бутылка: слой 0 - жидкость нужного цвета
        event.getItemColors().register((stack, tint) -> tint == 0 ? DrinkType.CLEAN_WATER.color : 0xFFFFFF,
                ModItems.PURIFIED_WATER_BOTTLE.get());
        event.getItemColors().register((stack, tint) -> tint == 0 ? DrinkType.POOR_WATER.color : 0xFFFFFF,
                ModItems.FILTERED_WATER_BOTTLE.get());

        // большая бутыль: цвет из сохранённого содержимого
        event.getItemColors().register((stack, tint) -> {
            if (tint == 0) {
                CompoundNBT t = stack.getTagElement("BlockEntityTag");
                if (t != null) {
                    DrinkType d = DrinkType.byId(t.getString("Drink"));
                    if (d != null) return d.color;
                }
            }
            return 0xFFFFFF;
        }, ModItems.LARGE_BOTTLE_ITEM.get());
    }
}
