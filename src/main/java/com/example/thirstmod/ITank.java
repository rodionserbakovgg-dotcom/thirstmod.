package com.example.thirstmod;

/** Общий интерфейс ёмкости (бутыль, очиститель, котёл/бочка). */
public interface ITank {
    /** Что можно ЗАБРАТЬ из ёмкости (null, если нечего). */
    DrinkType getDrink();

    /** Сколько единиц можно забрать. */
    int getUnits();

    int getCapacity();

    /** Сколько ещё можно налить. */
    int getFree();

    boolean canAccept(DrinkType d);

    /** Налить, возвращает принятое количество. */
    int fill(DrinkType d, int amount);

    /** Забрать, возвращает забранное количество. */
    int drain(int amount);
}
