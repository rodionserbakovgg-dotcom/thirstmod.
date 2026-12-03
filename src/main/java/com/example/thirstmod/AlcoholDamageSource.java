package com.example.thirstmod;

import net.minecraft.util.DamageSource;

public class AlcoholDamageSource extends DamageSource {
    public static final AlcoholDamageSource INSTANCE = new AlcoholDamageSource();

    private AlcoholDamageSource() {
        super("alcohol_poisoning");
        bypassArmor();
        bypassMagic();
    }
}
