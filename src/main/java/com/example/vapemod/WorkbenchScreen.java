package com.example.vapemod;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

public class WorkbenchScreen extends MachineScreen<WorkbenchContainer> {
    public WorkbenchScreen(WorkbenchContainer menu, PlayerInventory inv, ITextComponent title) {
        super(menu, inv, title, "workbench");
    }

    @Override
    protected String hintKey(int i) {
        switch (i) {
            case 0: return "gui.vapemod.device";
            case 1: case 5: return "gui.vapemod.part_shell";
            case 2: case 6: return "gui.vapemod.part_battery";
            case 3: case 7: return "gui.vapemod.part_coil";
            case 4: case 8: return "gui.vapemod.part_tank";
            case 9: return "gui.vapemod.result";
            default: return null;
        }
    }
}
