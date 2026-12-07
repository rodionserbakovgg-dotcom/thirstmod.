package com.example.thirstmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

/** Свои типы урона (описаны в data/thirstmod/damage_type). */
public final class ModDamage {
    public static final ResourceKey<DamageType> THIRST =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ThirstMod.MODID, "thirst"));
    public static final ResourceKey<DamageType> ALCOHOL =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ThirstMod.MODID, "alcohol_poisoning"));

    private ModDamage() {}

    public static DamageSource source(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
    }

    public static DamageSource thirst(Level level) {
        return source(level, THIRST);
    }

    public static DamageSource alcohol(Level level) {
        return source(level, ALCOHOL);
    }
}
