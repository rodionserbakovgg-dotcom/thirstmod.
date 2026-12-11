package com.example.vapemod;

import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipeSerializer;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModRecipes {
    public static final DeferredRegister<IRecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, VapeMod.MODID);

    public static final RegistryObject<SpecialRecipeSerializer<DyeDeviceRecipe>> DYE_DEVICE =
            SERIALIZERS.register("dye_device", () -> new SpecialRecipeSerializer<>(DyeDeviceRecipe::new));
    public static final RegistryObject<SpecialRecipeSerializer<StickerDeviceRecipe>> STICKER_DEVICE =
            SERIALIZERS.register("sticker_device", () -> new SpecialRecipeSerializer<>(StickerDeviceRecipe::new));
}
