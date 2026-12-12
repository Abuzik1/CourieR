package com.courier.thermobag.registry;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.item.BagColor;
import com.courier.thermobag.item.CourierSuitItem;
import com.courier.thermobag.item.ThermoBagItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ThermoBagMod.MODID);

    public static final RegistryObject<Item> WHITE_THERMO_BAG = ITEMS.register("white_thermo_bag",
            () -> new ThermoBagItem(new Item.Properties().stacksTo(1), BagColor.WHITE));
    public static final RegistryObject<Item> RED_THERMO_BAG = ITEMS.register("red_thermo_bag",
            () -> new ThermoBagItem(new Item.Properties().stacksTo(1), BagColor.RED));
    public static final RegistryObject<Item> YELLOW_THERMO_BAG = ITEMS.register("yellow_thermo_bag",
            () -> new ThermoBagItem(new Item.Properties().stacksTo(1), BagColor.YELLOW));
    public static final RegistryObject<Item> COURIER_SUIT = ITEMS.register("courier_suit",
            () -> new CourierSuitItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
