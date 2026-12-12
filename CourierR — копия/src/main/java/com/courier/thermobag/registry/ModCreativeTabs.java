package com.courier.thermobag.registry;

import com.courier.thermobag.ThermoBagMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ThermoBagMod.MODID);

    public static final RegistryObject<CreativeModeTab> THERMO_BAG_TAB = TABS.register("thermobag",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thermobag"))
                    .icon(() -> new ItemStack(ModItems.WHITE_THERMO_BAG.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.WHITE_THERMO_BAG.get());
                        output.accept(ModItems.RED_THERMO_BAG.get());
                        output.accept(ModItems.YELLOW_THERMO_BAG.get());
                        output.accept(ModItems.COURIER_SUIT.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
