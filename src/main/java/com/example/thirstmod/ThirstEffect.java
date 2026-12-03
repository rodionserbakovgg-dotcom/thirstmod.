package com.example.thirstmod;

import net.minecraft.entity.LivingEntity;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;

/** Эффект "Жажда": ускоряет жажду (ThirstEvents) и раз в 2 секунды отнимает здоровье. */
public class ThirstEffect extends Effect {
    public ThirstEffect(EffectType type, int color) {
        super(type, color);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 40 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level.isClientSide && entity.getHealth() > 2.0F) {
            entity.hurt(ThirstDamageSource.INSTANCE, 1.0F + amplifier);
        }
    }
}
