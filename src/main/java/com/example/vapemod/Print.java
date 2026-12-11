package com.example.vapemod;

/** Принты (наклейки), которые можно нанести на устройство. Индекс 0 - без принта. */
public enum Print {
    FLAMES("flames"),
    STARS("stars"),
    HEARTS("hearts"),
    STRIPES("stripes"),
    CHECKER("checker"),
    LEAVES("leaves");

    public final String id;

    Print(String id) {
        this.id = id;
    }

    /** Значение для предиката модели: 1..N. */
    public int index() {
        return ordinal() + 1;
    }

    public String translationKey() {
        return "print.vapemod." + id;
    }

    public static Print byIndex(int index) {
        Print[] all = values();
        return index >= 1 && index <= all.length ? all[index - 1] : null;
    }
}
