package com.example.thirstmod;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

/** Данные подсказки: сколько единиц жажды восстанавливает предмет. */
public record DropsTooltip(int thirst) implements TooltipComponent {
}
