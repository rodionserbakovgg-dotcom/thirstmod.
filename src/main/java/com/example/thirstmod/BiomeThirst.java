package com.example.thirstmod;

import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/** Во что обходится жизнь в разных биомах: множитель скорости жажды. */
public final class BiomeThirst {
    private BiomeThirst() {}

    public static float multiplier(Player p) {
        Level level = p.level();
        float m;
        if (level.dimension() == Level.NETHER) {
            m = 2.5F;
        } else {
            Holder<Biome> biome = level.getBiome(p.blockPosition());
            if (biome.is(Biomes.DESERT)) m = 2.4F;
            else if (biome.is(BiomeTags.IS_BADLANDS)) m = 2.2F;
            else if (biome.is(BiomeTags.IS_SAVANNA)) m = 1.8F;
            else if (biome.is(BiomeTags.IS_JUNGLE)) m = 1.4F;
            else if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) m = 1.25F;
            else if (biome.is(BiomeTags.IS_MOUNTAIN)) m = 1.1F;
            else if (biome.is(BiomeTags.IS_TAIGA)) m = 0.85F;
            else {
                float temp = biome.value().getBaseTemperature();
                m = temp <= 0.15F ? 0.7F : (temp >= 1.0F ? 1.5F : 1.0F);
            }
        }
        if (p.isInWater()) m = Math.min(m, 1.0F);
        return m;
    }
}
