package com.example.vapemod;

/** Виды устройств. Одноразки продаются с жижей внутри и не заправляются, поды и моды заправляются. */
public enum VapeType {
    MINI("mini", false, 1.0F, 0xF28CB6),
    ASHKA("ashka", false, 1.25F, 0x3FB5C9),
    ASHKA_MAX("ashka_max", false, 1.5F, 0x8E5BD6),
    POD("pod", true, 1.25F, 0xE8E8E8),
    BOX("box", true, 1.5F, 0x3A3A42);

    public final String id;
    public final boolean refillable;
    /** Множитель лечения устройства. */
    public final float healMult;
    public final int defaultColor;

    VapeType(String id, boolean refillable, float healMult, int defaultColor) {
        this.id = id;
        this.refillable = refillable;
        this.healMult = healMult;
        this.defaultColor = defaultColor;
    }

    public String itemId() {
        return "vape_" + id;
    }

    public String shellId() {
        return "shell_" + id;
    }
}
