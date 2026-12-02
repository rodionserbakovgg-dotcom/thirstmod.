package com.example.thirstmod;

import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModEffects {
    public static final DeferredRegister<Effect> EFFECTS = DeferredRegister.create(ForgeRegistries.POTIONS, ThirstMod.MODID);

    public static final RegistryObject<Effect> THIRST =
            EFFECTS.register("thirst", () -> new ThirstEffect(EffectType.HARMFUL, 0xCB8C3C));
}
