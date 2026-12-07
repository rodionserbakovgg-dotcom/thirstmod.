package com.example.thirstmod;

/** Общий интерфейс ёмкости (бутыль, котёл, бочка, соковыжималка). */
public interface ITank {
    DrinkType getDrink();

    int getUnits();

    int getCapacity();

    int getFree();

    boolean canAccept(DrinkType d);

    int fill(DrinkType d, int amount);

    int drain(int amount);
}
