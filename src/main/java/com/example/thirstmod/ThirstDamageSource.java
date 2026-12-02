package com.example.thirstmod;

import net.minecraft.util.DamageSource;

public class ThirstDamageSource extends DamageSource {
    public static final ThirstDamageSource INSTANCE = new ThirstDamageSource();

    private ThirstDamageSource() {
        super("thirst");
        bypassArmor();
    }
}
