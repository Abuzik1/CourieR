package com.courier.thermobag.item;

import com.courier.thermobag.registry.ModItems;
import net.minecraft.world.item.Item;

public enum BagColor {
    WHITE("white", 0xFFFFFF),
    RED("red", 0xFF5555),
    YELLOW("yellow", 0xFFFF55);

    private final String name;
    private final int tint;

    BagColor(String name, int tint) {
        this.name = name;
        this.tint = tint;
    }

    public String getName() {
        return this.name;
    }

    public int getTint() {
        return this.tint;
    }

    public Item getItem() {
        return switch (this) {
            case WHITE -> ModItems.WHITE_THERMO_BAG.get();
            case RED -> ModItems.RED_THERMO_BAG.get();
            case YELLOW -> ModItems.YELLOW_THERMO_BAG.get();
        };
    }

    public String getTranslationKey() {
        return "gui.thermobag.color." + this.name;
    }
}
