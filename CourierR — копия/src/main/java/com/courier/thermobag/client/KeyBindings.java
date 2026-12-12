package com.courier.thermobag.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {
    public static final KeyMapping OPEN_BAG = new KeyMapping(
            "key.thermobag.open",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.thermobag"
    );

    public static final KeyMapping UNEQUIP_BAG = new KeyMapping(
            "key.thermobag.unequip",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.thermobag"
    );

    private KeyBindings() {
    }
}
