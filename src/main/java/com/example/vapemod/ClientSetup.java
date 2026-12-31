package com.example.vapemod;

import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraft.client.Minecraft;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.List;

/** Клиентская часть: экраны, цвет корпуса и жидкости, выбор модели по принту. */
@Mod.EventBusSubscriber(modid = VapeMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ScreenManager.register(ModContainers.MIXER.get(), MixerScreen::new);
            ScreenManager.register(ModContainers.WORKBENCH.get(), WorkbenchScreen::new);
            ScreenManager.register(ModContainers.CHARGER.get(), ChargerScreen::new);
            RenderTypeLookup.setRenderLayer(ModBlocks.MIXER.get(), RenderType.translucent());

            ResourceLocation print = new ResourceLocation(VapeMod.MODID, "print");
            for (VapeType t : VapeType.values()) {
                ItemModelsProperties.register(ModItems.DEVICES.get(t).get(), print,
                        (stack, world, entity) -> (float) VapeData.print(stack));
                ItemModelsProperties.register(ModItems.SHELLS.get(t).get(), print,
                        (stack, world, entity) -> (float) VapeData.print(stack));
            }
        });
    }

    @SubscribeEvent
    public static void onParticleFactories(ParticleFactoryRegisterEvent event) {
        Minecraft.getInstance().particleEngine.register(ModParticles.VAPOR.get(), new VaporParticle.Factory(VaporParticle.Kind.NORMAL));
        Minecraft.getInstance().particleEngine.register(ModParticles.VAPOR_RING.get(), new VaporParticle.Factory(VaporParticle.Kind.RING));
        Minecraft.getInstance().particleEngine.register(ModParticles.VAPOR_DOWN.get(), new VaporParticle.Factory(VaporParticle.Kind.DOWN));
    }

    private static Item[] toArray(List<net.minecraftforge.fml.RegistryObject<Item>> list) {
        List<Item> items = new ArrayList<>();
        for (net.minecraftforge.fml.RegistryObject<Item> o : list) items.add(o.get());
        return items.toArray(new Item[0]);
    }

    private static int bodyColor(ItemStack stack) {
        VapeType type = stack.getItem() instanceof VapeItem ? ((VapeItem) stack.getItem()).getType()
                : (stack.getItem() instanceof ShellItem ? ((ShellItem) stack.getItem()).getType() : VapeType.MINI);
        return VapeData.color(stack, type.defaultColor);
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        List<Item> bodies = new ArrayList<>();
        List<Item> devices = new ArrayList<>();
        for (VapeType t : VapeType.values()) {
            bodies.add(ModItems.DEVICES.get(t).get());
            bodies.add(ModItems.SHELLS.get(t).get());
            devices.add(ModItems.DEVICES.get(t).get());
        }
        // слой 0 - корпус
        event.getItemColors().register((stack, tint) -> tint == 0 ? bodyColor(stack) : 0xFFFFFF, bodies.toArray(new Item[0]));
        // слой 2 у устройств - окошко с жидкостью
        event.getItemColors().register((stack, tint) -> {
            if (tint == 2) {
                Flavor f = VapeData.flavor(stack);
                return f != null && VapeData.puffs(stack) > 0 ? f.color : 0x4A4A4A;
            }
            return 0xFFFFFF;
        }, devices.toArray(new Item[0]));
        // картриджи: слой 1 - жидкость
        event.getItemColors().register((stack, tint) -> {
            if (tint == 1) {
                Flavor f = VapeData.flavor(stack);
                return f != null ? f.color : 0xBFD9E6;
            }
            return 0xFFFFFF;
        }, toArray(ModItems.CARTRIDGES));
        // флакон с жижей: слой 1 - жидкость
        event.getItemColors().register((stack, tint) -> {
            if (tint == 1) {
                Flavor f = VapeData.flavor(stack);
                return f != null ? f.color : 0xFFFFFF;
            }
            return 0xFFFFFF;
        }, ModItems.VIAL.get());
    }
}
