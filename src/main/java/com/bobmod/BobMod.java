package com.bobmod;

import com.bobmod.registry.ModEntities;
import com.bobmod.registry.ModMenus;
import com.bobmod.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BobMod.MODID)
public class BobMod {
    public static final String MODID = "bobmod";

    public BobMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
        ModMenus.MENUS.register(bus);
    }
}
