package com.example.thirstmod;

import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;

/** Эффект "Жажда": ускоряет рост жажды (логика в ThirstEvents). */
public class ThirstEffect extends Effect {
    public ThirstEffect(EffectType type, int color) {
        super(type, color);
    }
}
