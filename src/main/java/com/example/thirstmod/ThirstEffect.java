package com.example.thirstmod;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Эффект "Жажда": ускоряет жажду (ThirstEvents) и раз в 2 секунды отнимает здоровье. */
public class ThirstEffect extends MobEffect {
    public ThirstEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 40 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity.getHealth() > 2.0F) {
            entity.hurt(ModDamage.thirst(entity.level()), 1.0F + amplifier);
        }
    }
}
