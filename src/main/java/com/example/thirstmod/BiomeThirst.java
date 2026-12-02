package com.example.thirstmod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/** Во что обходится жизнь в разных биомах: множитель скорости жажды. */
public final class BiomeThirst {
    private BiomeThirst() {}

    public static float multiplier(PlayerEntity p) {
        float m;
        if (p.level.dimension() == World.NETHER) {
            m = 2.5F;
        } else {
            BlockPos pos = p.blockPosition();
            Biome biome = p.level.getBiome(pos);
            switch (biome.getBiomeCategory()) {
                case DESERT: m = 2.4F; break;
                case MESA: m = 2.2F; break;
                case SAVANNA: m = 1.8F; break;
                case JUNGLE: m = 1.4F; break;
                case SWAMP: m = 1.25F; break;
                case EXTREME_HILLS: m = 1.1F; break;
                case TAIGA: m = 0.85F; break;
                case ICY: m = 0.7F; break;
                default: m = biome.getTemperature(pos) >= 1.0F ? 1.5F : 1.0F; break;
            }
        }
        if (p.isInWater()) m = Math.min(m, 1.0F);
        return m;
    }
}
