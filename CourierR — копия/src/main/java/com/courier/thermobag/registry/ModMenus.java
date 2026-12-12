package com.courier.thermobag.registry;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.menu.ThermoBagMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ThermoBagMod.MODID);

    public static final RegistryObject<MenuType<ThermoBagMenu>> THERMO_BAG = MENUS.register("thermo_bag",
            () -> IForgeMenuType.create(ThermoBagMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
