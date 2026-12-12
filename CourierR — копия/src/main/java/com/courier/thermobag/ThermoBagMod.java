package com.courier.thermobag;

import com.courier.thermobag.network.NetworkHandler;
import com.courier.thermobag.registry.ModCreativeTabs;
import com.courier.thermobag.registry.ModItems;
import com.courier.thermobag.registry.ModMenus;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ThermoBagMod.MODID)
public class ThermoBagMod {
    public static final String MODID = "thermobag";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ThermoBagMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(modBus);
        ModMenus.register(modBus);
        ModCreativeTabs.register(modBus);

        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkHandler::register);
    }
}
