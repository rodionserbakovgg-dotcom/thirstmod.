package com.example.vapemod;

import net.minecraft.item.Item;

/** Наклейка с принтом. Наносится на устройство в верстаке. */
public class StickerItem extends Item {
    private final Print print;

    public StickerItem(Properties props, Print print) {
        super(props);
        this.print = print;
    }

    public Print getPrint() {
        return print;
    }
}
