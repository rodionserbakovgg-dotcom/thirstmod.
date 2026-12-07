package com.example.thirstmod;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ThirstMod.MODID);

    public static final RegistryObject<MobEffect> THIRST =
            EFFECTS.register("thirst", () -> new ThirstEffect(MobEffectCategory.HARMFUL, 0xCB8C3C));
}
