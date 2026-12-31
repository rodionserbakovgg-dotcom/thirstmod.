package com.example.vapemod;

import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Виды объёмного пара. Сами частицы рисуются на клиенте (VaporParticle). */
public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, VapeMod.MODID);

    public static final RegistryObject<BasicParticleType> VAPOR = PARTICLES.register("vapor", () -> new BasicParticleType(true));
    public static final RegistryObject<BasicParticleType> VAPOR_RING = PARTICLES.register("vapor_ring", () -> new BasicParticleType(true));
    public static final RegistryObject<BasicParticleType> VAPOR_DOWN = PARTICLES.register("vapor_down", () -> new BasicParticleType(true));
}
