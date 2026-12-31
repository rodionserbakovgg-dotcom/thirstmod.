package com.example.vapemod;

/** Виды устройств. Поды и моды заправляются через картридж, у одноразок ёмкость зашита в корпус. Заправлять можно все. */
public enum VapeType {
    MINI("mini", false, 1.0F, 0xF28CB6, 10),
    ASHKA("ashka", false, 1.25F, 0x3FB5C9, 15),
    ASHKA_MAX("ashka_max", false, 1.5F, 0x8E5BD6, 20),
    POD("pod", true, 1.25F, 0xE8E8E8, 0),
    BOX("box", true, 1.5F, 0x3A3A42, 0);

    public final String id;
    /** true - у устройства сменный картридж (ёмкость зависит от него). */
    public final boolean refillable;
    /** Множитель лечения устройства. */
    public final float healMult;
    public final int defaultColor;
    /** Ёмкость одноразок в затяжках (у подов и модов берётся из картриджа). */
    public final int capacity;

    VapeType(String id, boolean refillable, float healMult, int defaultColor, int capacity) {
        this.id = id;
        this.refillable = refillable;
        this.healMult = healMult;
        this.defaultColor = defaultColor;
        this.capacity = capacity;
    }

    public String itemId() {
        return "vape_" + id;
    }

    public String shellId() {
        return "shell_" + id;
    }
}
